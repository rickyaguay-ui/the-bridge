import fs from "node:fs/promises";
import path from "node:path";

const ACCOUNT_ID = process.env.CLOUDFLARE_ACCOUNT_ID;
const API_TOKEN = process.env.CLOUDFLARE_API_TOKEN;
const MODEL = "@cf/black-forest-labs/flux-1-schnell";

if (!ACCOUNT_ID || !API_TOKEN) {
  console.error("Missing CLOUDFLARE_ACCOUNT_ID or CLOUDFLARE_API_TOKEN in environment.");
  console.error("Set them in PowerShell or pass --env-file=.env when running node.");
  process.exit(1);
}

const STYLE_LOCK =
  "luminous jewel-toned stained glass mosaic artwork, dark charcoal lead came lines, subtle kiln glass texture, backlit warm radiance, symmetrical composition, no text, no watermarks, no frames or borders";

const AVATAR_STYLE_LOCK =
  "collectible action figure avatar portrait inside a clean studio-lit character showcase, first-century Judean historical realism, warm cinematic lighting, rich fabric textures, no text, no watermarks";

const ASSETS = [
  // Garden of Eden mosaic stones
  {
    out: "app/src/main/assets/remembrance/eden/base_outline.png",
    prompt: `Unlit dimmed stained glass mosaic layout of the Garden of Eden with Tree of Life, four rivers, and lush garden foliage, dark lead came outlines, muted translucent frosted glass slots, ${STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/remembrance/eden/stone_01_tree_of_life.png",
    prompt: `Glowing emerald and gold stained glass mosaic stone piece featuring the Tree of Life and radiant light rays, ${STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/remembrance/eden/stone_02_rivers.png",
    prompt: `Glowing sapphire and turquoise stained glass mosaic stone piece featuring flowing garden rivers and botanical leaves, ${STYLE_LOCK}`
  },

  // Noah's Ark & Rainbow mosaic stones
  {
    out: "app/src/main/assets/remembrance/ark_rainbow/base_outline.png",
    prompt: `Unlit dimmed stained glass mosaic layout of Noah's wooden ark on turbulent waters beneath a wide rainbow arc and dove, dark lead came outlines, muted frosted glass slots, ${STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/remembrance/ark_rainbow/stone_01_ark_waters.png",
    prompt: `Glowing amber wood and deep ocean blue stained glass mosaic stone piece featuring Noah's ark riding calm waves, ${STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/remembrance/ark_rainbow/stone_02_rainbow_dove.png",
    prompt: `Glowing multi-band prism rainbow and white dove with olive branch stained glass mosaic stone piece, ${STYLE_LOCK}`
  },

  // Nativity & Last Supper mosaic stones
  {
    out: "app/src/main/assets/remembrance/nativity/stone_01_star_manger.png",
    prompt: `Glowing gold star of Bethlehem, warm lantern light, and manger stained glass mosaic stone piece, ${STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/remembrance/last_supper/stone_01_bread_cup.png",
    prompt: `Glowing warm amber bread loaf, ruby chalice, and table light stained glass mosaic stone piece, ${STYLE_LOCK}`
  },

  // Era icons & props (Tabernacle, Cross, Staff, Breads)
  {
    out: "app/src/main/assets/era_icons/tabernacle_menorah.png",
    prompt: `Illuminated gold seven-branch lampstand and tabernacle sanctuary stained glass emblem on deep midnight blue glass, ${STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/era_icons/wooden_cross.png",
    prompt: `Ancient rough-hewn wooden cross glowing with warm golden dawn rays in stained glass mosaic style, ${STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/era_icons/shepherd_staff.png",
    prompt: `Ancient curved shepherd wooden staff and desert stone motif in stained glass mosaic style, ${STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/era_icons/ancient_breads.png",
    prompt: `Ancient Middle Eastern unleavened flatbreads and crusty loaves in warm golden stained glass mosaic style, ${STYLE_LOCK}`
  },

  // Varied-beard & hairstyle 12 Disciples avatars
  {
    out: "app/src/main/assets/avatars/disciples/01_peter.png",
    prompt: `First-century Galilean fisherman Apostle Peter, older man with short curly rounded white-gray beard and short curly gray hair, weathered kind eyes, coarse woven tunic and fishing net prop, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/02_andrew.png",
    prompt: `First-century Galilean Apostle Andrew, long somewhat unkempt wild dark brown beard turning gray and shoulder-length wavy hair, rugged desert cloak, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/03_james_zebedee.png",
    prompt: `First-century Galilean Apostle James son of Zebedee, medium-length full chestnut brown beard and thick wavy brown hair, traveler cloak and walking staff, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/04_john.png",
    prompt: `First-century Galilean Apostle John as a young man, clean-shaven youthful face with dark brown wavy hair, warm earnest expression, linen tunic and scroll, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/05_philip.png",
    prompt: `First-century Apostle Philip, young adult with very light trimmed short neat light-brown beard and short straight brown hair, simple woven robe and loaves, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/06_bartholomew.png",
    prompt: `First-century Judean Apostle Bartholomew Nathanael, middle-aged man with short neat trimmed dark brown beard and neatly parted dark hair, scholar mantle and fig-leaf motif, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/07_matthew.png",
    prompt: `First-century Judean Apostle Matthew, older former tax collector with long wavy silver-white beard and shorter white hair, inkhorn and parchment scroll, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/08_thomas.png",
    prompt: `First-century Apostle Thomas, young-to-middle-aged man with short close-cropped dark brown beard and dark wavy hair, carpenter tunic and measuring plumb line, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/09_james_alphaeus.png",
    prompt: `First-century Judean Apostle James son of Alphaeus, pointed medium brown beard and curly brown hair, humble earth-toned tunic, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/10_thaddeus.png",
    prompt: `First-century Apostle Thaddeus Jude, medium curly brown beard streaked with gray and thick curly hair, olive-toned cloak, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/11_simon_zealot.png",
    prompt: `First-century Judean Apostle Simon the Zealot, older man with short curly gray-white beard and receding hairline, intense resolute expression, desert cloak, ${AVATAR_STYLE_LOCK}`
  },
  {
    out: "app/src/main/assets/avatars/disciples/12_judas_iscariot.png",
    prompt: `First-century Judean Apostle Judas Iscariot, scruffy pointed dark black-brown beard and dark hair, guarded expression, leather coin pouch at belt, ${AVATAR_STYLE_LOCK}`
  }
];

async function generateImage(prompt, steps = 6) {
  const endpoint = `https://api.cloudflare.com/client/v4/accounts/${ACCOUNT_ID}/ai/run/${MODEL}`;
  const res = await fetch(endpoint, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${API_TOKEN}`,
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ prompt, steps })
  });

  if (!res.ok) {
    const errText = await res.text();
    throw new Error(`Cloudflare API error (${res.status}): ${errText}`);
  }

  const data = await res.json();
  const b64 = data?.result?.image ?? data?.image;
  if (!b64) {
    throw new Error(`Unexpected response payload: ${JSON.stringify(data).slice(0, 300)}`);
  }
  return Buffer.from(b64, "base64");
}

for (const item of ASSETS) {
  const fullPath = path.resolve(item.out);
  await fs.mkdir(path.dirname(fullPath), { recursive: true });
  console.log(`Generating ${item.out}...`);
  const buf = await generateImage(item.prompt);
  await fs.writeFile(fullPath, buf);
  console.log(`Saved ${item.out} (${buf.length} bytes)`);
}

console.log(`Done! Generated ${ASSETS.length} assets.`);
