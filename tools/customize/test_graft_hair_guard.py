#!/usr/bin/env python3
"""Regression tests for the graft_hair.py double-graft guard (PS-6).

Self-contained: builds minimal fixture GLBs in a temp dir (a hairless
target, a native-hair target, a triangle hair donor) and drives the real
graft_hair.py CLI as a subprocess. Optionally also exercises the real
Pablo Black Reign v2 GLB (which already carries a grafted M_Hair) when it
is present on disk — on a temp COPY, never the original.

Tests:
  1. graft onto a hairless target -> exit 0, exactly 1 reachable M_Hair,
     100% head-weighted.
  2. graft again (no --replace) -> exit 2, file byte-identical, still
     exactly 1 reachable M_Hair (the double-graft bug, refused).
  3. graft with --replace -> exit 0, exactly 1 reachable M_Hair; the old
     mesh entry remains as an orphan (dead bytes, no index shifts).
  4. native-hair target: graft refuses (exit 2); --replace strips the
     native hair and grafts (exit 0, exactly 1 reachable M_Hair).
  5. --head-joint by index works; unknown head joint errors (exit 1).
  6. --out writes elsewhere and leaves the target untouched.
  7. (real file, when present) Pablo v2: graft refuses, --replace grafts.

Usage: python3 test_graft_hair_guard.py
Exit 0 = all tests pass.
"""
import hashlib
import json
import os
import struct
import subprocess
import sys
import tempfile

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import graft_hair  # noqa: E402

SCRIPT = os.path.join(HERE, "graft_hair.py")
PABLO_V2 = os.path.expanduser(
    "~/workspace/bannon-pablo-goldust/reskin/v2/"
    "pablo_goldust_blackreign_v2.glb")

PASS = 0
FAIL = 0
FAILURES = []


def check(name, cond, extra=""):
    global PASS, FAIL
    if cond:
        PASS += 1
        print(f"  PASS {name}")
    else:
        FAIL += 1
        FAILURES.append(name)
        print(f"  FAIL {name} {extra}")


def run_cli(args):
    r = subprocess.run([sys.executable, SCRIPT] + args,
                       capture_output=True, text=True, timeout=120)
    return r.returncode, r.stdout + r.stderr


class BinBuilder:
    def __init__(self):
        self.bin = bytearray()
        self.bvs = []
        self.accs = []

    def add(self, arr, target=None):
        while len(self.bin) % 4:
            self.bin.append(0)
        data = np.ascontiguousarray(arr).tobytes()
        bv = {"buffer": 0, "byteOffset": len(self.bin),
              "byteLength": len(data)}
        if target:
            bv["target"] = target
        self.bvs.append(bv)
        self.bin.extend(data)
        return len(self.bvs) - 1

    def acc(self, bv, comp, count, type_, mn=None, mx=None):
        a = {"bufferView": bv, "componentType": comp,
             "count": count, "type": type_}
        if mn is not None:
            a["min"] = [float(v) for v in mn]
            a["max"] = [float(v) for v in mx]
        self.accs.append(a)
        return len(self.accs) - 1


def pack_glb(js, bin_bytes):
    jbytes = json.dumps(js, separators=(",", ":")).encode()
    while len(jbytes) % 4:
        jbytes += b" "
    binb = bytearray(bin_bytes)
    while len(binb) % 4:
        binb.append(0)
    total = 12 + 8 + len(jbytes) + 8 + len(binb)
    out = bytearray()
    out += struct.pack("<III", 0x46546C67, 2, total)
    out += struct.pack("<II", len(jbytes), 0x4E4F534A)
    out += jbytes
    out += struct.pack("<II", len(binb), 0x004E4942)
    out += binb
    return bytes(out)


TRI_POS = np.array([[0, 0, 0], [1, 0, 0], [0, 1, 0]], dtype=np.float32)
TRI_NOR = np.array([[0, 0, 1], [0, 0, 1], [0, 0, 1]], dtype=np.float32)
TRI_IDX = np.array([0, 1, 2], dtype=np.uint32)


def build_target(path, native_hair=False):
    """Minimal skinned target: root + M_Body + J_Hips + J_Head.

    J_Head is joints-list index 1 (skin joints [J_Hips, J_Head]).
    With native_hair, an M_Hair mesh node hangs from the root too.
    """
    b = BinBuilder()
    bv_p = b.add(TRI_POS, 34962)
    bv_n = b.add(TRI_NOR, 34962)
    bv_i = b.add(TRI_IDX, 34963)
    joints = np.array([[1, 0, 0, 0]] * 3, dtype=np.uint16)
    weights = np.array([[1, 0, 0, 0]] * 3, dtype=np.float32)
    bv_j = b.add(joints, 34962)
    bv_w = b.add(weights, 34962)
    ibm = np.tile(np.eye(4, dtype=np.float32), (2, 1, 1))
    bv_ibm = b.add(ibm)
    a_p = b.acc(bv_p, 5126, 3, "VEC3", TRI_POS.min(0), TRI_POS.max(0))
    a_n = b.acc(bv_n, 5126, 3, "VEC3")
    a_i = b.acc(bv_i, 5125, 3, "SCALAR")
    a_j = b.acc(bv_j, 5123, 3, "VEC4")
    a_w = b.acc(bv_w, 5126, 3, "VEC4")
    a_ibm = b.acc(bv_ibm, 5126, 2, "MAT4")
    meshes = [{"name": "M_Body", "primitives": [{
        "attributes": {"POSITION": a_p, "NORMAL": a_n,
                       "JOINTS_0": a_j, "WEIGHTS_0": a_w},
        "indices": a_i}]}]
    nodes = [
        {"name": "Root", "children": [1, 2, 3]},
        {"name": "M_Body", "mesh": 0, "skin": 0},
        {"name": "J_Hips"},
        {"name": "J_Head"},
    ]
    if native_hair:
        meshes.append({"name": "M_Hair", "primitives": [{
            "attributes": {"POSITION": a_p, "NORMAL": a_n,
                           "JOINTS_0": a_j, "WEIGHTS_0": a_w},
            "indices": a_i}]})
        nodes.append({"name": "M_Hair", "mesh": 1, "skin": 0})
        nodes[0]["children"].append(4)
    js = {
        "asset": {"version": "2.0"},
        "scene": 0,
        "scenes": [{"nodes": [0]}],
        "nodes": nodes,
        "meshes": meshes,
        "skins": [{"joints": [2, 3], "skeleton": 0,
                   "inverseBindMatrices": a_ibm}],
        "buffers": [{"byteLength": len(b.bin)}],
        "bufferViews": b.bvs,
        "accessors": b.accs,
    }
    open(path, "wb").write(pack_glb(js, bytes(b.bin)))


def build_hair(path):
    b = BinBuilder()
    bv_p = b.add(TRI_POS, 34962)
    bv_n = b.add(TRI_NOR, 34962)
    bv_i = b.add(TRI_IDX, 34963)
    a_p = b.acc(bv_p, 5126, 3, "VEC3", TRI_POS.min(0), TRI_POS.max(0))
    a_n = b.acc(bv_n, 5126, 3, "VEC3")
    a_i = b.acc(bv_i, 5125, 3, "SCALAR")
    js = {
        "asset": {"version": "2.0"},
        "scene": 0,
        "scenes": [{"nodes": [0]}],
        "nodes": [{"name": "HairBob", "mesh": 0}],
        "meshes": [{"name": "HairBob", "primitives": [{
            "attributes": {"POSITION": a_p, "NORMAL": a_n},
            "indices": a_i}]}],
        "buffers": [{"byteLength": len(b.bin)}],
        "bufferViews": b.bvs,
        "accessors": b.accs,
    }
    open(path, "wb").write(pack_glb(js, bytes(b.bin)))


def sha(path):
    return hashlib.sha256(open(path, "rb").read()).hexdigest()


def hair_joint_indices(path):
    """JOINTS_0 first-column values of the (reachable) grafted M_Hair."""
    js, binary = graft_hair.load_glb(path)
    found = graft_hair.find_hair_meshes(js)
    assert len(found) == 1, found
    mesh = js["meshes"][found[0][1]]
    j = graft_hair.read_accessor(
        js, binary, mesh["primitives"][0]["attributes"]["JOINTS_0"])
    return sorted(set(int(v) for v in j[:, 0])), found


def main():
    tmp = tempfile.mkdtemp(prefix="ps6-guard-")
    hair = os.path.join(tmp, "hair.glb")
    build_hair(hair)

    print("== 1. graft onto a hairless target ==")
    t1 = os.path.join(tmp, "t1.glb")
    build_target(t1)
    rc, out = run_cli([t1, hair, "--no-backup"])
    check("graft exits 0", rc == 0, out[-500:])
    js, _ = graft_hair.load_glb(t1)
    check("exactly 1 reachable hair mesh",
          len(graft_hair.find_hair_meshes(js)) == 1)
    joints, _ = hair_joint_indices(t1)
    check("grafted hair 100% J_Head (joints index 1)", joints == [1], joints)

    print("== 2. second graft refused (the double-graft bug) ==")
    before = sha(t1)
    rc, out = run_cli([t1, hair, "--no-backup"])
    check("second graft exits 2", rc == 2, f"rc={rc} {out[-300:]}")
    check("refusal message names the existing hair",
          "already carries a hair mesh" in out and "M_Hair" in out)
    check("file byte-identical after refusal", sha(t1) == before)
    js, _ = graft_hair.load_glb(t1)
    check("still exactly 1 reachable hair mesh",
          len(graft_hair.find_hair_meshes(js)) == 1)

    print("== 3. --replace strips then grafts ==")
    rc, out = run_cli([t1, hair, "--replace", "--no-backup"])
    check("--replace graft exits 0", rc == 0, out[-500:])
    js, _ = graft_hair.load_glb(t1)
    check("exactly 1 reachable hair mesh after --replace",
          len(graft_hair.find_hair_meshes(js)) == 1)
    n_named = sum(1 for m in js["meshes"]
                  if "hair" in str(m.get("name", "")).lower())
    check("old mesh entry remains as an orphan (2 M_Hair meshes, 1 reachable)",
          n_named == 2, f"meshes named *hair*: {n_named}")
    reach = graft_hair.reachable_nodes(js)
    orphan_nodes = [i for i, n in enumerate(js["nodes"])
                    if n.get("name") == "M_Hair" and i not in reach]
    check("old hair node is unreachable after strip",
          len(orphan_nodes) == 1, orphan_nodes)
    joints, _ = hair_joint_indices(t1)
    check("re-grafted hair 100% J_Head", joints == [1], joints)

    print("== 4. native-hair target ==")
    t4 = os.path.join(tmp, "t4.glb")
    build_target(t4, native_hair=True)
    rc, out = run_cli([t4, hair, "--no-backup"])
    check("graft onto native hair refuses (exit 2)", rc == 2, f"rc={rc}")
    rc, out = run_cli([t4, hair, "--replace", "--no-backup"])
    check("--replace on native hair exits 0", rc == 0, out[-500:])
    js, _ = graft_hair.load_glb(t4)
    check("exactly 1 reachable hair mesh after native --replace",
          len(graft_hair.find_hair_meshes(js)) == 1)

    print("== 5. --head-joint forms ==")
    t5 = os.path.join(tmp, "t5.glb")
    build_target(t5)
    rc, out = run_cli([t5, hair, "--no-backup", "--head-joint", "1"])
    check("--head-joint 1 (index) works", rc == 0, out[-300:])
    joints, _ = hair_joint_indices(t5)
    check("index form grafts 100% joints index 1", joints == [1], joints)
    t5b = os.path.join(tmp, "t5b.glb")
    build_target(t5b)
    rc, out = run_cli([t5b, hair, "--no-backup", "--head-joint", "NoSuchBone"])
    check("unknown head joint errors (exit 1)", rc == 1, f"rc={rc}")
    rc, out = run_cli([t5b, hair, "--no-backup", "--head-joint", "99"])
    check("out-of-range head joint index errors (exit 1)", rc == 1,
          f"rc={rc}")

    print("== 6. --out leaves the target untouched ==")
    t6 = os.path.join(tmp, "t6.glb")
    build_target(t6)
    before = sha(t6)
    out6 = os.path.join(tmp, "t6-out.glb")
    rc, out = run_cli([t6, hair, "--no-backup", "--out", out6])
    check("--out graft exits 0", rc == 0, out[-300:])
    check("target untouched with --out", sha(t6) == before)
    js, _ = graft_hair.load_glb(out6)
    check("out file has exactly 1 reachable hair mesh",
          len(graft_hair.find_hair_meshes(js)) == 1)

    print("== 7. real file: Pablo Black Reign v2 (already grafted) ==")
    if os.path.exists(PABLO_V2):
        import shutil
        t7 = os.path.join(tmp, "pablo-v2-copy.glb")
        shutil.copyfile(PABLO_V2, t7)
        before = sha(t7)
        rc, out = run_cli([t7, hair, "--no-backup"])
        check("Pablo v2 graft refuses (exit 2)", rc == 2, f"rc={rc}")
        check("Pablo v2 copy unchanged after refusal", sha(t7) == before)
        rc, out = run_cli([t7, hair, "--replace", "--no-backup"])
        check("Pablo v2 --replace exits 0", rc == 0, out[-500:])
        js, _ = graft_hair.load_glb(t7)
        check("Pablo v2 after --replace: exactly 1 reachable hair mesh",
              len(graft_hair.find_hair_meshes(js)) == 1)
        joints, _ = hair_joint_indices(t7)
        check("Pablo v2 re-grafted hair 100% J_Head (joints index 17)",
              joints == [17], joints)
    else:
        print("  SKIP real-file test: Pablo v2 not on disk")

    print(f"\n{ PASS} passed, {FAIL} failed")
    if FAILURES:
        print("failures:", ", ".join(FAILURES))
    return 1 if FAIL else 0


if __name__ == "__main__":
    sys.exit(main())
