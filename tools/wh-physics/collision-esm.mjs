// collision-esm.mjs — BodySDF, extracted VERBATIM from western-heart
// game/js/collision.js (main @ 9c3461db41ff00decc216391ef35fcd8c7e57280,
// lines 88-171) so the bake tools can run in the Bannon repo without a
// western-heart checkout. BodySDF is self-contained (no imports, no
// other collision.js symbols). The runtime copy lives in
// src/modules/BANNON_WH_COLLISION.js; keep the two in sync if WH
// changes the SDF format.

export class BodySDF {
  constructor(meta, data) {
    this.origin = meta.origin;         // [x,y,z]
    this.voxel = meta.voxel;           // metres
    this.dims = meta.dims;             // [nx,ny,nz]
    this.quant = meta.quant || 1;      // metres per Int16 unit (1 for float data)
    this.data = data;                  // Int16Array or Float32Array, x-fastest
    const [nx, ny, nz] = this.dims;
    this.maxX = this.origin[0] + (nx - 1) * this.voxel;
    this.maxY = this.origin[1] + (ny - 1) * this.voxel;
    this.maxZ = this.origin[2] + (nz - 1) * this.voxel;
  }

  _at(ix, iy, iz) {
    const [nx, ny] = this.dims;
    return this.data[ix + nx * (iy + ny * iz)] * this.quant;
  }

  /** Signed distance (metres) at a point in the bake frame. */
  sample(x, y, z) {
    const [nx, ny, nz] = this.dims;
    const v = this.voxel;
    // clamp into the lattice for the field value
    let gx = (x - this.origin[0]) / v, gy = (y - this.origin[1]) / v, gz = (z - this.origin[2]) / v;
    const cx = Math.min(Math.max(gx, 0), nx - 1), cy = Math.min(Math.max(gy, 0), ny - 1), cz = Math.min(Math.max(gz, 0), nz - 1);
    const x0 = Math.floor(cx), y0 = Math.floor(cy), z0 = Math.floor(cz);
    const x1 = Math.min(x0 + 1, nx - 1), y1 = Math.min(y0 + 1, ny - 1), z1 = Math.min(z0 + 1, nz - 1);
    const fx = cx - x0, fy = cy - y0, fz = cz - z0;
    const c000 = this._at(x0, y0, z0), c100 = this._at(x1, y0, z0);
    const c010 = this._at(x0, y1, z0), c110 = this._at(x1, y1, z0);
    const c001 = this._at(x0, y0, z1), c101 = this._at(x1, y0, z1);
    const c011 = this._at(x0, y1, z1), c111 = this._at(x1, y1, z1);
    const x00 = c000 + (c100 - c000) * fx, x10 = c010 + (c110 - c010) * fx;
    const x01 = c001 + (c101 - c001) * fx, x11 = c011 + (c111 - c011) * fx;
    const y0v = x00 + (x10 - x00) * fy, y1v = x01 + (x11 - x01) * fy;
    let d = y0v + (y1v - y0v) * fz;
    // outside the lattice: add the Euclidean distance to the box
    if (gx < 0 || gy < 0 || gz < 0 || gx > nx - 1 || gy > ny - 1 || gz > nz - 1) {
      const dx = Math.max(this.origin[0] - x, 0, x - this.maxX);
      const dy = Math.max(this.origin[1] - y, 0, y - this.maxY);
      const dz = Math.max(this.origin[2] - z, 0, z - this.maxZ);
      d += Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
    return d;
  }

  /** Gradient (unnormalized) at a point; writes into out[3]. */
  gradient(x, y, z, out) {
    const h = this.voxel;
    out[0] = this.sample(x + h, y, z) - this.sample(x - h, y, z);
    out[1] = this.sample(x, y + h, z) - this.sample(x, y - h, z);
    out[2] = this.sample(x, y, z + h) - this.sample(x, y, z - h);
    return out;
  }

  /** Project a point out of the volume: if sample(p) < margin,
      move p along the gradient to the margin iso-surface.
      p is a mutable [x,y,z]. Returns penetration depth resolved
      (0 when no contact). maxIter guards degenerate gradients. */
  project(p, margin = 0, maxIter = 3) {
    let resolved = 0;
    const g = [0, 0, 0];
    for (let i = 0; i < maxIter; i++) {
      const d = this.sample(p[0], p[1], p[2]);
      const pen = margin - d;
      if (pen <= 0) break;
      this.gradient(p[0], p[1], p[2], g);
      const gl = Math.sqrt(g[0] * g[0] + g[1] * g[1] + g[2] * g[2]);
      if (gl < 1e-9) break;
      const s = pen / gl;
      p[0] += g[0] * s; p[1] += g[1] * s; p[2] += g[2] * s;
      resolved += pen;
    }
    return resolved;
  }

  /** Serialize the header (data ships as a separate .bin). */
  static headerFromJSON(json) {
    return {
      origin: json.origin, voxel: json.voxel, dims: json.dims,
      quant: json.quant, format: json.format || 'int16',
    };
  }
}
