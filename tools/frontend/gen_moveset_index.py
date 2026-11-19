#!/usr/bin/env python3
"""Generate src/data/moveset_sources_index.ts from the moveset registry.

The registry (assets/moves/moveset_sources.json, ~467 KB, 926 clip refs)
is too big to import into the React bundle. GameClient only needs the
per-wrestler source list (id, source game, move count) plus the default
source — this script shrinks it to that index.

Defaults come from the moveset brick's DEFAULTS table
(tools/aki/bricks/BANNON_MOVESET_SOURCES.js), NOT from the registry, so the
index can never disagree with what the engine actually plays. A wrestler
with no DEFAULTS entry defaults to their first registry source.

Usage:
  python3 tools/frontend/gen_moveset_index.py [registry.json]
Default input: assets/moves/moveset_sources.json (in-repo).
Output: src/data/moveset_sources_index.ts (overwritten).
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BRICK = ROOT / "tools/aki/bricks/BANNON_MOVESET_SOURCES.js"
OUT = ROOT / "src/data/moveset_sources_index.ts"


def read_defaults():
    """Parse the brick's DEFAULTS table: { UPPER_KEY:'source', ... }."""
    text = BRICK.read_text()
    m = re.search(r"var DEFAULTS\s*=\s*\{(.*?)\};", text, re.S)
    if not m:
        raise SystemExit(f"DEFAULTS table not found in {BRICK}")
    out = {}
    for k, v in re.findall(r"([A-Z0-9_]+)\s*:\s*'([^']+)'", m.group(1)):
        out[k.lower()] = v
    return out


def main():
    src = Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / "assets/moves/moveset_sources.json"
    reg = json.loads(src.read_text())
    defaults = read_defaults()
    wrestlers = reg["wrestlers"]

    lines = []
    lines.append("// GENERATED — do not hand-edit. Regenerate with:")
    lines.append("//   python3 tools/frontend/gen_moveset_index.py")
    lines.append(f"// Source: assets/moves/moveset_sources.json (registry v{reg.get('version')}, generated {reg.get('generated')}).")
    lines.append("// A small index of the per-game moveset registry: wrestler -> the")
    lines.append("// per-game moveset sources the engine can play, with move counts.")
    lines.append("// The full registry (~467 KB) stays out of the React bundle.")
    lines.append("")
    lines.append("export interface MovesetSourceInfo {")
    lines.append("  /** Source id as the engine knows it (e.g. 'tekken3'). */")
    lines.append("  id: string;")
    lines.append("  /** Human source-game label from the registry. */")
    lines.append("  sourceGame: string;")
    lines.append("  /** Moves registered for this source. */")
    lines.append("  moves: number;")
    lines.append("}")
    lines.append("")
    lines.append("export interface MovesetIndexEntry {")
    lines.append("  /** Lowercase roster key (e.g. 'pantera'). */")
    lines.append("  key: string;")
    lines.append("  name: string;")
    lines.append("  /** Per-game sources, registry order. First = engine default unless DEFAULTS says otherwise. */")
    lines.append("  sources: MovesetSourceInfo[];")
    lines.append("  /** The source the engine plays by default (the moveset brick's DEFAULTS table). */")
    lines.append("  defaultSource: string;")
    lines.append("}")
    lines.append("")
    lines.append("export const MOVESET_SOURCES_INDEX: Record<string, MovesetIndexEntry> = {")
    for key in sorted(wrestlers):
        w = wrestlers[key]
        srcs = []
        for sid, mv in w["movesets"].items():
            srcs.append(
                "    { id: %s, sourceGame: %s, moves: %d },"
                % (json.dumps(sid), json.dumps(mv.get("source_game", sid)), len(mv.get("moves", {})))
            )
        default = defaults.get(key) or next(iter(w["movesets"]))
        lines.append(f"  {json.dumps(key)}: {{")
        lines.append(f"    key: {json.dumps(key)},")
        lines.append(f"    name: {json.dumps(w.get('name', key))},")
        lines.append("    sources: [")
        lines.extend(srcs)
        lines.append("    ],")
        lines.append(f"    defaultSource: {json.dumps(default)},")
        lines.append("  },")
    lines.append("};")
    lines.append("")
    lines.append("/** Per-game moveset sources for a wrestler (any key case). Empty when the")
    lines.append(" *  wrestler has no registry entry — their moves are the roster default +")
    lines.append(" *  procedural moves, and Classic (procedural) is the only alternate. */")
    lines.append("export function movesetSourcesFor(key: string): MovesetSourceInfo[] {")
    lines.append("  return MOVESET_SOURCES_INDEX[key.toLowerCase()]?.sources ?? [];")
    lines.append("}")
    lines.append("")
    lines.append("/** The engine's default moveset source for a wrestler, or null. */")
    lines.append("export function defaultMovesetSource(key: string): string | null {")
    lines.append("  return MOVESET_SOURCES_INDEX[key.toLowerCase()]?.defaultSource ?? null;")
    lines.append("}")
    lines.append("")

    OUT.write_text("\n".join(lines))
    total = sum(len(w["movesets"]) for w in wrestlers.values())
    print(f"wrote {OUT} ({len(wrestlers)} wrestlers, {total} sources)")


if __name__ == "__main__":
    main()
