import wave, numpy as np, glob, os, sys, gc
from faster_whisper import WhisperModel

# S1 lane copy of the sibling lane's chunked-transcription pattern.
# Model dir is the sibling lane's local faster-whisper tiny model (read-only use).
MODEL = "/home/hatch/workspace/uvpw-reverse-engineering/work/fw_tiny"
CHUNK_DIR = "/home/hatch/workspace/bannon-verify-and-complete/lanes/study-s1/work/crit52_chunks"
OUT = "/home/hatch/workspace/bannon-verify-and-complete/lanes/study-s1/work/crit52_transcript.txt"
CHUNK_LEN = 600.0

model = WhisperModel(MODEL, device="cpu", compute_type="int8", num_workers=1)
print("model loaded", flush=True)

done = set()
if os.path.exists(OUT + ".done"):
    done = set(open(OUT + ".done").read().split())
chunks = sorted(glob.glob(os.path.join(CHUNK_DIR, "chunk_*.wav")))
with open(OUT, "a") as f:
    for i, ch in enumerate(chunks):
        name = os.path.basename(ch)
        if name in done:
            print(f"skip {name}", flush=True)
            continue
        w = wave.open(ch, "rb")
        n = w.getnframes()
        sr = w.getframerate()
        pcm = np.frombuffer(w.readframes(n), dtype=np.int16).astype(np.float32) / 32768.0
        w.close()
        offset = i * CHUNK_LEN
        segments, info = model.transcribe(pcm, beam_size=1, vad_filter=False, language="en")
        count = 0
        for seg in segments:
            line = f"[{offset + seg.start:8.1f}-{offset + seg.end:8.1f}] {seg.text.strip()}"
            f.write(line + "\n")
            f.flush()
            count += 1
        del pcm
        gc.collect()
        done.add(name)
        open(OUT + ".done", "w").write(" ".join(sorted(done)))
        print(f"done {name}: {count} segments (offset {offset:.0f}s)", flush=True)
print("TRANSCRIPTION DONE", flush=True)
