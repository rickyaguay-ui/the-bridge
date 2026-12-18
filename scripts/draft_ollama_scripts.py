"""
draft_ollama_scripts.py — Uses local Ollama (0% cloud quota) to draft the ~39,500-character
C4 Ministries + The Bridge narration script manifest for Ricky's review before ElevenLabs TTS.
"""
import json
import urllib.request
from pathlib import Path

OLLAMA_URL = "http://127.0.0.1:11434/api/chat"
MODEL = "qwen2.5-coder:7b"
OUT_PATH = Path(r"C:\Users\ricky\code\the-bridge\assets_spec\c4_bridge_scripts_draft.json")

BATCHES = [
    {
        "category": "c4_ministries_core",
        "voice": "dustin_VTH9Sp7AUGMbIjnf1g7N",
        "targetChars": 4500,
        "count": 8,
        "instruction": (
            "Write 8 warm, casual, non-preachy welcome & caregiver home-sanctuary narration clips "
            "for C4 Ministries (Community, Congregation, Communion, Christ) in Mustang OK. "
            "Each clip ~500-600 characters. Return a JSON array of objects with keys: id, title, text."
        ),
    },
    {
        "category": "follower_14_day_walk",
        "voice": "dustin_VTH9Sp7AUGMbIjnf1g7N",
        "targetChars": 9800,
        "count": 14,
        "instruction": (
            "Write 14 daily devotional narration clips (Day 1 to Day 14) for Follower Mode in "
            "C4 Ministries — The Bridge. Gentle, encouraging, conversational tone with 1 short Scripture "
            "anchor per clip. Each clip ~650-750 characters. Return a JSON array of objects: id, title, text."
        ),
    },
    {
        "category": "abide_and_psalms_proverbs",
        "voice": "ELEVENLABS_VOICE_REED",
        "targetChars": 12000,
        "count": 15,
        "instruction": (
            "Write 15 reflective Abide Mode & Psalm/Proverb meditation clips focusing on stronghold "
            "victories, patience, and answered prayers carrying new meaning over time. "
            "Each clip ~750-850 characters. Return a JSON array of objects: id, title, text."
        ),
    },
    {
        "category": "biblical_avatars_and_disciples",
        "voice": "ELEVENLABS_VOICE_MESA",
        "targetChars": 12000,
        "count": 20,
        "instruction": (
            "Write 20 first-person biblical character intro clips: 8 main Bridge avatars "
            "(David, Mary mother of Jesus, Mary Magdalene, Moses, Paul, Peter, Rahab, Ruth) "
            "plus 12 Apostles (Peter, Andrew, James son of Zebedee, John, Philip, Bartholomew, "
            "Matthew, Thomas, James son of Alphaeus, Thaddeus, Simon the Zealot, Judas Iscariot). "
            "Each clip ~550-650 characters, ending with a brief prayer prompt. "
            "Return a JSON array of objects: id, title, text."
        ),
    },
]


def ask_ollama(prompt: str) -> str:
    opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
    payload = json.dumps({
        "model": MODEL,
        "messages": [
            {
                "role": "system",
                "content": "You output ONLY valid JSON arrays with no markdown fences or commentary.",
            },
            {"role": "user", "content": prompt},
        ],
        "options": {"num_ctx": 8192, "temperature": 0.4},
        "stream": False,
    }).encode("utf-8")
    req = urllib.request.Request(OLLAMA_URL, data=payload, headers={"Content-Type": "application/json"})
    with opener.open(req, timeout=180) as resp:
        data = json.loads(resp.read().decode("utf-8"))
    return data["message"]["content"].strip()


def parse_json_array(raw: str) -> list[dict]:
    cleaned = raw.strip()
    if cleaned.startswith("```"):
        cleaned = cleaned.split("\n", 1)[-1]
        if cleaned.endswith("```"):
            cleaned = cleaned[:-3]
    start = cleaned.find("[")
    end = cleaned.rfind("]")
    if start != -1 and end != -1:
        cleaned = cleaned[start : end + 1]
    return json.loads(cleaned)


def main() -> None:
    manifest = {"model": MODEL, "totalChars": 0, "totalClips": 0, "categories": []}
    for batch in BATCHES:
        print(f"Drafting {batch['category']} ({batch['count']} clips) via {MODEL}...")
        raw = ask_ollama(batch["instruction"])
        items = parse_json_array(raw)
        chars = sum(len(x.get("text", "")) for x in items)
        manifest["categories"].append({
            "category": batch["category"],
            "voice": batch["voice"],
            "clipCount": len(items),
            "charCount": chars,
            "clips": items,
        })
        manifest["totalClips"] += len(items)
        manifest["totalChars"] += chars
        print(f"  -> {len(items)} clips, {chars} chars")

    OUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    OUT_PATH.write_text(json.dumps(manifest, indent=2, ensure_ascii=False), encoding="utf-8")
    print(f"Saved {manifest['totalClips']} clips ({manifest['totalChars']} chars) -> {OUT_PATH}")


if __name__ == "__main__":
    main()
