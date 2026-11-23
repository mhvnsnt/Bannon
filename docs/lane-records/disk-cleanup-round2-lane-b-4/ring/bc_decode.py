"""Decode raw headerless BC1/BC3/BC5 texture data (2K26 CAK extraction output).

The CAK-extracted .dds files carry NO DDS header — just the BC blocks,
mip chain first (mip 0 first). Dimensions/format are inferred from file size
(see TEXTURE_MAP in texture_arena_glbs.py). This module decodes mip 0 only
with numpy; no PIL DDS support needed.
"""
import numpy as np


def _565_to_rgb(c):
    """u16 array -> (..., 3) uint8 RGB."""
    r = ((c >> 11) & 31)
    g = ((c >> 5) & 63)
    b = (c & 31)
    r = ((r << 3) | (r >> 2)).astype(np.uint8)
    g = ((g << 2) | (g >> 4)).astype(np.uint8)
    b = ((b << 3) | (b >> 2)).astype(np.uint8)
    return np.stack([r, g, b], axis=-1)


def decode_bc1(data, w, h):
    """data: bytes of mip 0, BC1 (8 B/block). Returns (h, w, 4) uint8 RGBA."""
    bw, bh = (w + 3) // 4, (h + 3) // 4
    blocks = np.frombuffer(data, dtype=np.uint8).reshape(bh, bw, 8)
    c0 = blocks[:, :, 0].astype(np.uint16) | (blocks[:, :, 1].astype(np.uint16) << 8)
    c1 = blocks[:, :, 2].astype(np.uint16) | (blocks[:, :, 3].astype(np.uint16) << 8)
    idx = blocks[:, :, 4:8]  # one byte per row, 2 bits per pixel, LSB = leftmost
    # indices: byte per row, LSB = leftmost pixel
    idxbits = np.zeros((bh, bw, 4, 4), dtype=np.uint8)
    for row in range(4):
        b = idx[:, :, row]
        for px in range(4):
            idxbits[:, :, row, px] = (b >> (2 * px)) & 3
    rgb0 = _565_to_rgb(c0)
    rgb1 = _565_to_rgb(c1)
    # palette (bh, bw, 4, 3)
    pal = np.zeros((bh, bw, 4, 3), dtype=np.uint8)
    pal[:, :, 0] = rgb0
    pal[:, :, 1] = rgb1
    gt = c0 > c1
    # c2 = (2*c0 + c1)/3 ; c3 = (c0 + 2*c1)/3  (when c0 > c1)
    c2 = ((2 * rgb0.astype(np.uint16) + rgb1.astype(np.uint16)) // 3).astype(np.uint8)
    c3 = ((rgb0.astype(np.uint16) + 2 * rgb1.astype(np.uint16)) // 3).astype(np.uint8)
    # c0 <= c1: c2 = avg, c3 = transparent black
    c2b = ((rgb0.astype(np.uint16) + rgb1.astype(np.uint16)) // 2).astype(np.uint8)
    pal[:, :, 2] = np.where(gt[:, :, None], c2, c2b)
    pal[:, :, 3] = np.where(gt[:, :, None], c3, 0)
    alpha = np.where((idxbits == 3) & (~gt[:, :, None, None]), 0, 255).astype(np.uint8)
    # gather palette entries by index
    out = np.zeros((bh, bw, 4, 4, 3), dtype=np.uint8)
    for k in range(4):
        mask = idxbits == k
        pk = np.broadcast_to(pal[:, :, k, :][:, :, None, None, :], (bh, bw, 4, 4, 3))
        out[mask] = pk[mask]
    out = out.transpose(0, 2, 1, 3, 4).reshape(bh * 4, bw * 4, 3)[:h, :w]
    a = alpha.transpose(0, 2, 1, 3).reshape(bh * 4, bw * 4)[:h, :w]
    return np.dstack([out, a])


def _decode_alpha_block(ab):
    """ab: (..., 8) uint8 BC3/BC4 alpha blocks -> (..., 4, 4) uint8 alpha."""
    a0 = ab[..., 0].astype(np.uint16)
    a1 = ab[..., 1].astype(np.uint16)
    # 48-bit index field, LSB first, row-major
    bits = np.zeros(ab.shape[:-1] + (16,), dtype=np.uint8)
    raw = ab[..., 2:8].astype(np.uint64)
    val = np.zeros(ab.shape[:-1], dtype=np.uint64)
    for i in range(6):
        val |= raw[..., i] << (8 * i)
    for px in range(16):
        bits[..., px] = (val >> (3 * px)) & 7
    pal = np.zeros(ab.shape[:-1] + (8,), dtype=np.uint8)
    pal[..., 0] = a0.astype(np.uint8)
    pal[..., 1] = a1.astype(np.uint8)
    gt = a0 > a1
    for k in range(1, 7):
        interp7 = ((7 - k) * a0 + k * a1) // 7
        interp5 = ((5 - k) * a0 + k * a1) // 5 if k <= 5 else None
        if k <= 5:
            pal[..., k + 1] = np.where(gt, interp7, interp5).astype(np.uint8)
        else:
            pal[..., 7] = np.where(gt, interp7, 255).astype(np.uint8)
    pal[..., 6] = np.where(gt, ((a0 + 6 * a1) // 7), 0).astype(np.uint8)
    out = np.take_along_axis(pal, bits, axis=-1)
    return out.reshape(ab.shape[:-1] + (4, 4))


def decode_bc3(data, w, h):
    """BC3 (DXT5): 16 B/block = 8 B alpha + 8 B BC1 color (opaque variant)."""
    bw, bh = (w + 3) // 4, (h + 3) // 4
    blocks = np.frombuffer(data, dtype=np.uint8).reshape(bh, bw, 16)
    alpha = _decode_alpha_block(blocks[:, :, 0:8])
    # color part: BC1 with opaque c3 (no transparency)
    c0 = blocks[:, :, 8].astype(np.uint16) | (blocks[:, :, 9].astype(np.uint16) << 8)
    c1 = blocks[:, :, 10].astype(np.uint16) | (blocks[:, :, 11].astype(np.uint16) << 8)
    idxbits = np.zeros((bh, bw, 4, 4), dtype=np.uint8)
    for row in range(4):
        b = blocks[:, :, 12 + row]
        for px in range(4):
            idxbits[:, :, row, px] = (b >> (2 * px)) & 3
    rgb0 = _565_to_rgb(c0)
    rgb1 = _565_to_rgb(c1)
    pal = np.zeros((bh, bw, 4, 3), dtype=np.uint8)
    pal[:, :, 0] = rgb0
    pal[:, :, 1] = rgb1
    gt = c0 > c1
    c2 = ((2 * rgb0.astype(np.uint16) + rgb1.astype(np.uint16)) // 3).astype(np.uint8)
    c3 = ((rgb0.astype(np.uint16) + 2 * rgb1.astype(np.uint16)) // 3).astype(np.uint8)
    c2b = ((rgb0.astype(np.uint16) + rgb1.astype(np.uint16)) // 2).astype(np.uint8)
    pal[:, :, 2] = np.where(gt[:, :, None], c2, c2b)
    pal[:, :, 3] = np.where(gt[:, :, None], c3, 0)
    out = np.zeros((bh, bw, 4, 4, 3), dtype=np.uint8)
    for k in range(4):
        mask = idxbits == k
        pk = np.broadcast_to(pal[:, :, k, :][:, :, None, None, :], (bh, bw, 4, 4, 3))
        out[mask] = pk[mask]
    out = out.transpose(0, 2, 1, 3, 4).reshape(bh * 4, bw * 4, 3)[:h, :w]
    a = alpha.transpose(0, 2, 1, 3).reshape(bh * 4, bw * 4)[:h, :w]
    return np.dstack([out, a])


def decode_bc5(data, w, h):
    """BC5 (ATI2): 16 B/block = two BC4 blocks (R, G). Returns RGBA with
    B reconstructed as sqrt(1-x^2-y^2) — standard tangent-space normal map."""
    bw, bh = (w + 3) // 4, (h + 3) // 4
    blocks = np.frombuffer(data, dtype=np.uint8).reshape(bh, bw, 16)
    r = _decode_alpha_block(blocks[:, :, 0:8])
    g = _decode_alpha_block(blocks[:, :, 8:16])
    r = r.transpose(0, 2, 1, 3).reshape(bh * 4, bw * 4)[:h, :w].astype(np.float32)
    g = g.transpose(0, 2, 1, 3).reshape(bh * 4, bw * 4)[:h, :w].astype(np.float32)
    x = r / 255.0 * 2 - 1
    y = g / 255.0 * 2 - 1
    z = np.sqrt(np.clip(1 - x * x - y * y, 0, 1))
    rgb = np.stack([(x * 0.5 + 0.5) * 255, (y * 0.5 + 0.5) * 255, z * 255], axis=-1)
    a = np.full((h, w, 1), 255, dtype=np.uint8)
    return np.dstack([rgb.astype(np.uint8), a])


def decode_bc5_raw(data, w, h):
    """BC5 as stored: R in red, G in green, B=255 — for visual inspection."""
    bw, bh = (w + 3) // 4, (h + 3) // 4
    blocks = np.frombuffer(data, dtype=np.uint8).reshape(bh, bw, 16)
    r = _decode_alpha_block(blocks[:, :, 0:8])
    g = _decode_alpha_block(blocks[:, :, 8:16])
    r = r.transpose(0, 2, 1, 3).reshape(bh * 4, bw * 4)[:h, :w]
    g = g.transpose(0, 2, 1, 3).reshape(bh * 4, bw * 4)[:h, :w]
    b = np.full((h, w), 255, dtype=np.uint8)
    a = np.full((h, w), 255, dtype=np.uint8)
    return np.dstack([r, g, b, a])
