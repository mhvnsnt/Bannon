#!/usr/bin/env python3
"""Parse decompressed KoC2 MVS motion data.

Layout (reverse-engineered from SLPM_656.02):
  File header (16 bytes):
    +0x00 u32 total_frames
    +0x04 u32 event_count (number of 4-byte event markers after the tracks)
    +0x08 u32 events_offset (== offset just past the last joint track)
    +0x0C u32 ? (0 in all samples so far)
  Event markers (4 bytes each, at events_offset):
    [u8 frame][u8 type (0x10 or 0x50)][u8 code][u8 0]
    Frames are within [0, total]; codes seen: 0x01, 0x06, 0x0a, 0x1a, 0x33.
    Likely impact/sound cues; not needed for animation.
  Root track (sampled by 0x290EE8):
    +0x10 u32 state: low byte = keyframe count, byte1 = cached index
    +0x14 keyframes, 16 bytes each: [u32 time][f32 x][f32 y][f32 z]
  Joint tracks (sampled by 0x291158), one per joint, sequential:
    u32 state: low byte = keyframe count, byte1 = cached index,
               high u16 != 0 marks the LAST track
    ceil(count/2) entries, 12 bytes each:
      byte0: time0 low 8 | byte1: A0 low 8 | byte2: B0 low 8 | byte3: C0 low 8
      byte4: time1 low 8 | byte5: A1 low 8 | byte6: B1 low 8 | byte7: C1 low 8
      u32 bitfield: bits 0-3 time0 hi, 4-7 A0 hi(sign bit7), 8-11 B0 hi,
                    12-15 C0 hi, 16-19 time1 hi, 20-23 A1 hi, 24-27 B1 hi,
                    28-31 C1 hi.
      Angle = sign * magnitude * pi/1024, magnitude = 11-bit (byte + hi<<8).
      Each entry is a segment [time0, time1] with start angles (A0,B0,C0)
      and end angles (A1,B1,C1). Gaps between entries interpolate from the
      previous entry's end angles to the next entry's start angles.
"""
import math
import struct

from koc2_mvs_lzss import decompress

ANGLE_SCALE = math.pi / 1024.0


def _angle(byte_lo, nibble):
    mag = byte_lo | ((nibble & 0x7) << 8)
    v = mag * ANGLE_SCALE
    return -v if (nibble & 0x8) else v


def parse_root(d):
    """Return (total_frames, header_words, [(time, x, y, z), ...], end_offset)."""
    total, w1, w2, w3 = struct.unpack_from("<IIII", d, 0)
    state, = struct.unpack_from("<I", d, 0x10)
    count = state & 0xFF
    keys = []
    for k in range(count):
        t, x, y, z = struct.unpack_from("<Ifff", d, 0x14 + k * 16)
        keys.append((t, x, y, z))
    return total, (w1, w2, w3), keys, 0x14 + count * 16


def parse_joint_track(d, off):
    """Parse one joint track at offset off.

    Returns (keyframes, next_offset, is_last, count, state).
    """
    state, = struct.unpack_from("<I", d, off)
    count = state & 0xFF
    is_last = (state & 0xFFFF0000) != 0
    n_entries = (count + 1) // 2
    keys = []
    p = off + 4
    for _ in range(n_entries):
        b0, b1, b2, b3, b4, b5, b6, b7, t1 = struct.unpack_from("<8BI", d, p)
        t0 = b0 | ((t1 & 0xF) << 8)
        a0 = _angle(b1, (t1 >> 4) & 0xF)
        bb0 = _angle(b2, (t1 >> 8) & 0xF)
        c0 = _angle(b3, (t1 >> 12) & 0xF)
        t1v = b4 | (((t1 >> 16) & 0xF) << 8)
        a1 = _angle(b5, (t1 >> 20) & 0xF)
        bb1 = _angle(b6, (t1 >> 24) & 0xF)
        c1 = _angle(b7, (t1 >> 28) & 0xF)
        keys.append((t0, (a0, bb0, c0)))
        keys.append((t1v, (a1, bb1, c1)))
        p += 12
    return keys, p, is_last, count, state


def parse_events(d, motion):
    """Parse the event markers after the joint tracks."""
    count, off, _ = motion["header"]
    events = []
    for k in range(count):
        frame, typ, code, zero = struct.unpack_from("<BBBB", d, off + k * 4)
        events.append({"frame": frame, "type": typ, "code": code})
    return events


def parse_motion(d):
    """Parse a whole decompressed motion.

    Returns dict with total, header, root keys, joint tracks, events.
    """
    total, header, root_keys, off = parse_root(d)
    tracks = []
    while True:
        keys, off, is_last, count, state = parse_joint_track(d, off)
        tracks.append({"count": count, "state": state, "keys": keys,
                       "is_last": is_last})
        if is_last:
            break
        if len(tracks) > 200:
            raise ValueError("too many tracks, runaway parse")
    m = {"total": total, "header": header, "root": root_keys,
         "tracks": tracks, "end": off, "len": len(d)}
    m["events"] = parse_events(d, m)
    return m


# ------------------------------------------------------------------ sampling
# Mirrors the game's samplers: root = plain linear interp (0x290EE8);
# joints = wraparound-aware angle lerp (0x291118: diff normalized to
# [-pi, pi] before interpolating).

def _wrap_delta(a, b):
    d = b - a
    while d > math.pi:
        d -= 2 * math.pi
    while d < -math.pi:
        d += 2 * math.pi
    return d


def _lerp_keys(keys, t, angle=False):
    """Interpolate a [(time, value), ...] list at time t.

    Keys are sorted by time; sentinel keys at time 4095 (odd-count joint
    tracks) are ignored since t <= total < 4095. Values are tuples.
    """
    if t <= keys[0][0]:
        return keys[0][1]
    for i in range(1, len(keys)):
        t1, v1 = keys[i]
        if t1 >= 4095:
            continue
        if t <= t1:
            t0, v0 = keys[i - 1]
            if t1 == t0:
                return v1
            f = (t - t0) / (t1 - t0)
            if angle:
                return tuple(v0[c] + _wrap_delta(v0[c], v1[c]) * f
                             for c in range(len(v0)))
            return tuple(v0[c] + (v1[c] - v0[c]) * f for c in range(len(v0)))
    return keys[-1][1] if keys[-1][0] < 4095 else keys[-2][1]


def sample_motion(m, t):
    """Sample a parsed motion at frame time t (float, clamped to total).

    Returns {"root": (x, rotY, z), "joints": [(A, B, C), ...]}.
    """
    t = max(0.0, min(float(t), m["total"]))
    root_keys = [(k[0], (k[1], k[2], k[3])) for k in m["root"]]
    root = _lerp_keys(root_keys, t, angle=False)
    joints = [_lerp_keys(tr["keys"], t, angle=True) for tr in m["tracks"]]
    return {"root": root, "joints": joints}


if __name__ == "__main__":
    import sys

    mvs = "/home/hatch/workspace/grok-declined-items/lane-koc2/extract/kc2firemvs"
    for name in sys.argv[1:]:
        d = decompress(open(f"{mvs}/{name}", "rb").read())
        m = parse_motion(d)
        print(f"{name}: total={m['total']} header={m['header']} "
              f"root_keys={len(m['root'])} joint_tracks={len(m['tracks'])} "
              f"end=0x{m['end']:x} len=0x{m['len']:x} trailing={m['len']-m['end']}")
        for i, t in enumerate(m["tracks"][:6]):
            times = [k[0] for k in t["keys"]]
            print(f"  track {i}: count={t['count']} state=0x{t['state']:08x} "
                  f"times={times}")
        print(f"  last track: count={m['tracks'][-1]['count']} "
              f"state=0x{m['tracks'][-1]['state']:08x}")
        print(f"  root keys: {m['root']}")
