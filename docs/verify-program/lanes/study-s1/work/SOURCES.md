# study-s1 work media — sources

The study-s1 lane's raw media (267 MB: video frames, audio chunks, MP4s) was
cleared from local disk by disk-clear Lane C (2026-11-21). Nothing unique was
lost: the study's deliverables are in this repo under
`docs/verify-program/lanes/study-s1/` (report `S1_NECKBREAKER_UVPW_DEEP.md`,
`work/crit52_transcript.txt`, `work/dAWE04_interview.txt`, contact sheets,
screenshots), and every raw file below is regenerable from its public source.

## Sources

| Local file(s) | Source | Regenerate |
|---|---|---|
| `neckbreaker_trailer.mp4`, `frames_trailer/*.png` | NeckBreaker public trailer | frames extracted with ffmpeg from the trailer |
| `crit52.m4a`, `crit52_chunks/*.wav` | 52-minute critique audio (source URL not recorded by the lane) | transcript is in-repo at `work/crit52_transcript.txt`; chunks were 5-min ffmpeg splits for transcription |
| `yt_dAWE04_w4iY.en.vtt` (landed here), `frames_dec/*`, `debug_dec/*` | YouTube interview https://www.youtube.com/watch?v=dAWE04_w4iY | captions file landed in this directory; interview notes in-repo at `work/dAWE04_interview.txt` |
| `masson_bsky_20250322_spike.mp4`, `frames_spike/*.png` | Steve Masson Bluesky clip, 2025-03-22 (Spike/Moxley) | frames extracted with ffmpeg |
| `masson_bsky_20241208.mp4` | Steve Masson Bluesky clip, 2024-12-08 | re-download from the post |

Frame extraction used ffmpeg (`-vf fps=...` stills); audio chunks were split
for the transcription pass (`transcribe_crit52.py` is in-repo in this
directory). The `.vtt` captions, transcription log, and transcript marker in
this directory are the only raw work files kept — the rest is reproducible
from the sources above.
