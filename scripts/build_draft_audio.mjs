import fs from "node:fs/promises";
import path from "node:path";

const envLines = (await fs.readFile(path.resolve(".env"), "utf8")).split(/\r?\n/);
const elKeys = envLines
  .filter((l) => l.trim().startsWith("ELEVENLABS_API_KEY="))
  .map((l) => l.split("=").slice(1).join("=").trim().replace(/^['"]|['"]$/g, ""));
const API_KEY = elKeys[1] || elKeys[0];

const getEnv = (name, fallback) => {
  const line = envLines.find((l) => l.trim().startsWith(`${name}=`));
  return line ? line.split("=").slice(1).join("=").trim().replace(/^['"]|['"]$/g, "") : fallback;
};

const VOICE_MAP = {
  dustin_VTH9Sp7AUGMbIjnf1g7N: "VTH9Sp7AUGMbIjnf1g7N",
  ELEVENLABS_VOICE_MESA: getEnv("ELEVENLABS_VOICE_MESA", "21m00Tcm4TlvDq8ikWAM"),
  ELEVENLABS_VOICE_REED: getEnv("ELEVENLABS_VOICE_REED", "21m00Tcm4TlvDq8ikWAM"),
};

const draft = JSON.parse(await fs.readFile(path.resolve("assets_spec/c4_bridge_scripts_draft.json"), "utf8"));

async function exists(p) {
  try {
    await fs.access(p);
    return true;
  } catch {
    return false;
  }
}

async function synth(voiceId, text) {
  const res = await fetch(`https://api.elevenlabs.io/v1/text-to-speech/${voiceId}?output_format=mp3_44100_128`, {
    method: "POST",
    headers: { "xi-api-key": API_KEY, "Content-Type": "application/json" },
    body: JSON.stringify({
      text,
      model_id: "eleven_turbo_v2_5",
      voice_settings: { stability: 0.55, similarity_boost: 0.85, style: 0.05, use_speaker_boost: true },
    }),
  });
  if (!res.ok) throw new Error(`ElevenLabs ${res.status}: ${await res.text()}`);
  return Buffer.from(await res.arrayBuffer());
}

let generated = 0;
for (const cat of draft.categories) {
  const voiceId = VOICE_MAP[cat.voice] || VOICE_MAP.ELEVENLABS_VOICE_MESA;
  for (const clip of cat.clips) {
    const slug = String(clip.id).padStart(2, "0");
    const outRel = `app/src/main/assets/narration/${cat.category}/clip_${slug}.mp3`;
    const outFull = path.resolve(outRel);
    if (await exists(outFull)) {
      console.log(`SKIP: ${outRel}`);
      continue;
    }
    await fs.mkdir(path.dirname(outFull), { recursive: true });
    console.log(`TTS [${cat.category}] -> ${outRel}`);
    const buf = await synth(voiceId, clip.text);
    await fs.writeFile(outFull, buf);
    generated++;
  }
}

const sub = await (await fetch("https://api.elevenlabs.io/v1/user/subscription", { headers: { "xi-api-key": API_KEY } })).json();
console.log(JSON.stringify({ generated, used: sub.character_count, remaining: sub.character_limit - sub.character_count }));
