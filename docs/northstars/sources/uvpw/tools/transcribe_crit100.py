import wave, numpy as np
from faster_whisper import WhisperModel

# Load wav with stdlib (avoids PyAV version issue)
w = wave.open("crit100_seg.wav", "rb")
n = w.getnframes()
pcm = np.frombuffer(w.readframes(n), dtype=np.int16).astype(np.float32) / 32768.0
sr = w.getframerate()
w.close()
print(f"loaded {len(pcm)/sr:.0f}s of audio at {sr}Hz", flush=True)

model = WhisperModel("fw_base", device="cpu", compute_type="int8", num_workers=2)
segments, info = model.transcribe(pcm, beam_size=1, vad_filter=False, language="en")
print(f"detected language: {info.language} prob {info.language_probability:.2f} duration {info.duration:.0f}s", flush=True)
with open("crit100_gackdaw_transcript.txt", "w") as f:
    for seg in segments:
        line = f"[{seg.start:8.1f}-{seg.end:8.1f}] {seg.text.strip()}"
        print(line, flush=True)
        f.write(line + "\n")
print("TRANSCRIPTION DONE", flush=True)
