import fs from "node:fs/promises";
import path from "node:path";

const args = new Set(process.argv.slice(2));
const IMAGES_ONLY = args.has("--images-only");
const AUDIO_ONLY = args.has("--audio-only");
const FORCE = args.has("--force");
const DRY_RUN = args.has("--dry-run");
const categoryArg = [...args].find((a) => a.startsWith("--category="));
const ONLY_CATEGORY = categoryArg ? categoryArg.split("=")[1] : null;

const MANIFEST_PATH = path.resolve("assets_spec/c4_bridge_manifest.json");
const manifest = JSON.parse(await fs.readFile(MANIFEST_PATH, "utf8"));

const CF_ACCOUNT_ID = process.env.CLOUDFLARE_ACCOUNT_ID;
const CF_API_TOKEN = process.env.CLOUDFLARE_API_TOKEN;
const EL_API_KEY = process.env.ELEVENLABS_API_KEY;
const EL_VOICE_ID = process.env.ELEVENLABS_VOICE_ID || "21m00Tcm4TlvDq8ikWAM";

async function exists(filePath) {
  try {
    await fs.access(filePath);
    return true;
  } catch {
    return false;
  }
}

async function generateFluxImage(prompt, steps = 6) {
  if (!CF_ACCOUNT_ID || !CF_API_TOKEN) {
    throw new Error("Missing CLOUDFLARE_ACCOUNT_ID or CLOUDFLARE_API_TOKEN.");
  }
  const endpoint = `https://api.cloudflare.com/client/v4/accounts/${CF_ACCOUNT_ID}/ai/run/${manifest.imageModel}`;
  const res = await fetch(endpoint, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${CF_API_TOKEN}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ prompt, steps }),
  });

  if (!res.ok) {
    throw new Error(`Cloudflare Flux error (${res.status}): ${await res.text()}`);
  }
  const data = await res.json();
  const b64 = data?.result?.image ?? data?.image;
  if (!b64) {
    throw new Error(`Unexpected Cloudflare payload: ${JSON.stringify(data).slice(0, 300)}`);
  }
  return Buffer.from(b64, "base64");
}

async function generateElevenLabsAudio(text) {
  if (!EL_API_KEY) {
    throw new Error("Missing ELEVENLABS_API_KEY.");
  }
  const el = manifest.elevenLabsDefaults;
  const endpoint = `https://api.elevenlabs.io/v1/text-to-speech/${EL_VOICE_ID}?output_format=${el.outputFormat}`;
  const res = await fetch(endpoint, {
    method: "POST",
    headers: {
      "xi-api-key": EL_API_KEY,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      text,
      model_id: el.modelId,
      voice_settings: {
        stability: el.stability,
        similarity_boost: el.similarityBoost,
      },
    }),
  });

  if (!res.ok) {
    throw new Error(`ElevenLabs error (${res.status}): ${await res.text()}`);
  }
  return Buffer.from(await res.arrayBuffer());
}

function collectJobs() {
  const imageJobs = [];
  const audioJobs = [];

  const include = (cat) => !ONLY_CATEGORY || ONLY_CATEGORY === cat;

  if (include("mosaicPacks")) {
    for (const pack of manifest.mosaicPacks) {
      imageJobs.push({ out: pack.baseGridOut, prompt: pack.baseGridPrompt });
      imageJobs.push({ out: pack.completedMosaicOut, prompt: pack.completedMosaicPrompt });
      for (const stone of pack.stones) {
        imageJobs.push({ out: stone.imageOut, prompt: stone.imagePrompt });
        if (stone.audioOut && stone.narrationText) {
          audioJobs.push({ out: stone.audioOut, text: stone.narrationText });
        }
      }
    }
  }

  for (const cat of [
    "stickyNotesAndFx",
    "caregiverAndSanctuaryKit",
    "shepherdAndEraProps",
    "disciplesVariedAvatars",
  ]) {
    if (!include(cat)) continue;
    for (const item of manifest[cat] || []) {
      if (item.imageOut && item.imagePrompt) {
        imageJobs.push({ out: item.imageOut, prompt: item.imagePrompt });
      }
      if (item.audioOut && item.narrationText) {
        audioJobs.push({ out: item.audioOut, text: item.narrationText });
      }
    }
  }

  return { imageJobs, audioJobs };
}

const { imageJobs, audioJobs } = collectJobs();
console.log(
  `Planned jobs -> images: ${AUDIO_ONLY ? 0 : imageJobs.length}, audio: ${IMAGES_ONLY ? 0 : audioJobs.length}`
);

if (DRY_RUN) {
  console.log("Dry run complete. No files written.");
  process.exit(0);
}

if (!AUDIO_ONLY) {
  for (const job of imageJobs) {
    const fullPath = path.resolve(job.out);
    if (!FORCE && (await exists(fullPath))) {
      console.log(`SKIP (exists): ${job.out}`);
      continue;
    }
    await fs.mkdir(path.dirname(fullPath), { recursive: true });
    console.log(`FLUX -> ${job.out}`);
    const buf = await generateFluxImage(job.prompt);
    await fs.writeFile(fullPath, buf);
  }
}

if (!IMAGES_ONLY) {
  for (const job of audioJobs) {
    const fullPath = path.resolve(job.out);
    if (!FORCE && (await exists(fullPath))) {
      console.log(`SKIP (exists): ${job.out}`);
      continue;
    }
    await fs.mkdir(path.dirname(fullPath), { recursive: true });
    console.log(`TTS  -> ${job.out}`);
    const buf = await generateElevenLabsAudio(job.text);
    await fs.writeFile(fullPath, buf);
  }
}

console.log("Bridge media build complete.");
