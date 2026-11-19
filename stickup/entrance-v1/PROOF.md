# Stick-Up entrance v1: proof (media-proof-standard)

| File | Spec | ffprobe | Full decode |
|---|---|---|---|
| stickup_entrance_v1.mp4 | 1920x1080, 30 fps, 50 s, audio | h264 1920x1080 30/1, 1502 frames, aac, 50.067 s | OK (no errors) |
| stickup_entrance_v1_vertical.mp4 | 1080x1920, 30 fps, 50 s, audio | h264 1080x1920 30/1, 1502 frames, aac, 50.067 s | OK |

Audio: the owner's official 50 s cut (`stickup/audio/stickup_video_cut.mp3`), integrated loudness -11.4 LUFS, 0.5 s fade at the end. **The bot can't hear audio, so the owner needs to listen to it.**

The contact sheets were opened and inspected: `contact_sheet_v1.png` and `contact_sheet_vertical.png`. Each has 8 stills, taken at 3.9, 7.5, 16, 23.9, 33.5, 41.2, 44.0, and 48.0 s. The stills show:
- the titantron emblem;
- the STICK UP lower third with AMERICUS, GEORGIA | 6'1" | 155 LBS;
- the walk;
- a taunt in the ring;
- the TWISTED FAITH and SWANTON BOMB finisher titles;
- the "THE ENIGMATIC GANGSTER" tagline;
- the end card with both taglines and the billing.

The name Andre Curtis appears nowhere, and there's no placeholder text and no expressions.

Known v1 issues (polish later):
- In the S1B shot, the lower third repeats the "AMERICUS, GEORGIA" line that's already on the titantron.
- The turnbuckle climb is a pose blend; it isn't mocap.
- The hero figure on the vertical end card is small.
- The Swanton and Twisted Faith are procedural pose animation on his rig (MISSING_CLIP: no mocap source yet). Creator-motion references are approved but not used yet.
- The opponent is a STAND-IN: NPC_FINXSSE.glb, a roster NPC.

SHA-256: see SHA256SUMS.
