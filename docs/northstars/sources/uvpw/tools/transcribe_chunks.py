import wave, numpy as np, glob, os, sys, gc
from faster_whisper import WhisperModel

model_name = sys.argv[1] if len(sys.argv) > 1 else "fw_tiny"
chunk_dir = sys.argv[2] if len(sys.argv) > 2 else "crit_chunks"
out_path = sys.argv[3] if len(sys.argv) > 3 else "crit100_gackdaw_transcript.txt"
chunk_len = 600.0

model = WhisperModel(model_name, device="cpu", compute_type="int8", num_workers=1)
print(f"model {model_name} loaded", flush=True)

done = set()
if os.path.exists(out_path + ".done"):
    done = set(open(out_path + ".done").read().split())
chunks = sorted(glob.glob(os.path.join(chunk_dir, "chunk_*.wav")))
with open(out_path, "a") as f:
    for i, ch in enumerate(chunks):
        name = os.path.basename(ch)
        if name in done:
            print(f"skip {name}", flush=True); continue
        w = wave.open(ch, "rb")
        n = w.getnframes(); sr = w.getframerate()
        pcm = np.frombuffer(w.readframes(n), dtype=np.int16).astype(np.float32) / 32768.0
        w.close()
        offset = i * chunk_len
        segments, info = model.transcribe(pcm, beam_size=1, vad_filter=False, language="en")
        count = 0
        for seg in segments:
            line = f"[{offset + seg.start:8.1f}-{offset + seg.end:8.1f}] {seg.text.strip()}"
            f.write(line + "\n"); f.flush()
            count += 1
        del pcm; gc.collect()
        done.add(name)
        open(out_path + ".done", "w").write(" ".join(sorted(done)))
        print(f"done {name}: {count} segments (offset {offset:.0f}s)", flush=True)
print("TRANSCRIPTION DONE", flush=True)
