#!/usr/bin/env python3
"""Generate The Bridge's narration audio with ElevenLabs, once per line.

Reads tools/narration/voices.json and lines.json, checks the lines still match
the locked copy in the Kotlin source, proofreads them, then writes one MP3 per
line to app/src/main/assets/narration/. A file that already exists is skipped,
so re-running never spends credits on a line twice.

The API key comes only from the ELEVENLABS_API_KEY environment variable (a
GitHub Actions secret). It is never printed or written anywhere.

Usage:
  python3 tools/narration/generate.py --check   # proofread only, no API calls
  python3 tools/narration/generate.py           # generate missing files
"""
import json
import os
import re
import sys
import urllib.error
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
HERE = os.path.join(ROOT, "tools", "narration")
OUT = os.path.join(ROOT, "app", "src", "main", "assets", "narration")
PORCH_KT = os.path.join(ROOT, "app/src/main/java/com/thebridge/app/ui/onboarding/HomePorchIntro.kt")
WALK_KT = os.path.join(ROOT, "app/src/main/java/com/thebridge/app/ui/onboarding/AvatarWalkthrough.kt")
EXPECTED_LINES = 28
EXPECTED_CHARS = 1301
STR = r'"((?:[^"\\]|\\.)*)"'


def from_source():
    porch_src = open(PORCH_KT, encoding="utf-8").read()
    walk_src = open(WALK_KT, encoding="utf-8").read()
    porch = re.findall(STR, re.search(r"NARRATION_LINES = listOf\((.*?)\n\)", porch_src, re.S).group(1))
    block = re.search(r"private val NARRATION.*?= mapOf\((.*)\n\)\n", walk_src, re.S).group(1)
    out = [("porch", f"porch_{i}.mp3", t) for i, t in enumerate(porch, 1)]
    for avatar, body in re.findall(r"BiblicalAvatar\.(\w+) to mapOf\((.*?)\n    \),", block, re.S):
        for stop, text in re.findall(r"WalkthroughStop\.(\w+) to " + STR, body):
            out.append((avatar.lower(), f"{avatar.lower()}_{stop.lower()}.mp3", text))
    return out


def proofread(lines, voices):
    problems = []
    if len(lines) != EXPECTED_LINES:
        problems.append(f"expected {EXPECTED_LINES} lines, found {len(lines)}")
    total = sum(len(l["text"]) for l in lines)
    if total != EXPECTED_CHARS:
        problems.append(f"expected {EXPECTED_CHARS} characters, found {total}")
    for l in lines:
        t = l["text"]
        if l["speaker"] not in voices:
            problems.append(f'{l["file"]}: no voice for speaker {l["speaker"]}')
        if re.search(r"\b(\w+)\s+\1\b", t, re.I):
            problems.append(f'{l["file"]}: doubled word')
        if "  " in t or t != t.strip():
            problems.append(f'{l["file"]}: stray spacing')
        odd = [c for c in t if ord(c) > 127 and c != "—"]
        if odd:
            problems.append(f'{l["file"]}: unexpected characters {odd!r}')
    ids = [v["voice_id"] for v in voices.values()]
    if len(ids) != len(set(ids)):
        problems.append("two speakers share a voice")
    return problems


def main():
    cfg = json.load(open(os.path.join(HERE, "voices.json"), encoding="utf-8"))
    voices = cfg["voices"]
    lines = json.load(open(os.path.join(HERE, "lines.json"), encoding="utf-8"))["lines"]

    source = from_source()
    data = [(l["speaker"], l["file"], l["text"]) for l in lines]
    if source != data:
        sys.exit("lines.json no longer matches the locked copy in the Kotlin source. Nothing generated.")
    problems = proofread(lines, voices)
    if problems:
        sys.exit("Proofread failed, nothing generated:\n" + "\n".join(problems))
    print(f"Proofread passed: {len(lines)} lines, {sum(len(l['text']) for l in lines)} characters.")
    if "--check" in sys.argv:
        return

    key = os.environ.get("ELEVENLABS_API_KEY")
    if not key:
        sys.exit("ELEVENLABS_API_KEY is not set. Add it as a repository secret.")
    os.makedirs(OUT, exist_ok=True)
    made = skipped = 0
    for i, l in enumerate(lines):
        path = os.path.join(OUT, l["file"])
        if os.path.exists(path):
            skipped += 1
            continue
        voice = voices[l["speaker"]]
        url = (f"https://api.elevenlabs.io/v1/text-to-speech/{voice['voice_id']}"
               f"?output_format={cfg['output_format']}")
        body = json.dumps({"text": l["text"], "model_id": cfg["model_id"], "seed": 1000 + i}).encode()
        req = urllib.request.Request(url, data=body, method="POST", headers={
            "xi-api-key": key, "Content-Type": "application/json", "Accept": "audio/mpeg"})
        try:
            with urllib.request.urlopen(req, timeout=120) as resp:
                audio = resp.read()
                kind = resp.headers.get("Content-Type", "")
        except urllib.error.HTTPError as e:
            detail = e.read()[:300].decode("utf-8", "replace")
            sys.exit(f"{l['file']}: ElevenLabs returned {e.code}: {detail}. Stopped; files made so far are kept.")
        if not kind.startswith("audio/") or len(audio) < 1000:
            sys.exit(f"{l['file']}: response was not audio ({kind}). Stopped.")
        with open(path + ".part", "wb") as f:
            f.write(audio)
        os.replace(path + ".part", path)
        made += 1
        print(f"made {l['file']} ({voice['name']}, {len(l['text'])} chars)")
    print(f"Done: {made} made, {skipped} already there.")


if __name__ == "__main__":
    main()
