#!/usr/bin/env python3
"""Apply the 2K26-moveset panel to Bannon's MovesetBrowser.tsx (additive only).

Usage: python3 apply_browser_patch.py <path-to-src/components/MovesetBrowser.tsx>

What it adds (nothing existing is changed except two conditionals):
  1. Import of src/data/moveset2k26.ts + slugifyMoveName/MOVE_LIBRARY_BY_ID.
  2. State for the 2K26 panel (open/closed, picked wrestler, loaded moveset).
  3. An effect that loads the picked wrestler's full 358-slot moveset.
  4. handleCopyCurated109 — copies the derived curated 109 into the editor
     where the 2K26 move exists in Bannon's library, and reports the count.
  5. twok26View — roster picker + full moveset grouped by situation + the
     copy button, in the existing K2 styling.
  6. A "2K26 full movesets" button in the left column; the main area shows
     twok26View while the panel is open (second panel hidden, like library).

Every replacement asserts its anchor matched exactly once; on any mismatch
the script aborts WITHOUT writing, so a drifted MovesetBrowser.tsx is never
half-patched. Run tsc after applying (the repo's frontend has no declared
package.json — typecheck with the standalone setup in WORKLOG.md).
"""
import sys

PATH = sys.argv[1]
src = open(PATH).read()
orig = src

def rep(anchor, new, label):
    global src
    n = src.count(anchor)
    assert n == 1, f'{label}: anchor matched {n}x, expected 1x — ABORTING (file unchanged)'
    src = src.replace(anchor, new)
    print(f'  applied: {label}')

# 1. imports
rep(
    "import { MOVE_LIBRARY, MOVE_STYLES, getMoveById, moveIdSet } from '../data/moveLibrary';",
    "import { MOVE_LIBRARY, MOVE_LIBRARY_BY_ID, MOVE_STYLES, getMoveById, moveIdSet, slugifyMoveName } from '../data/moveLibrary';\n"
    "import {\n"
    "    groupSlotsBySituation, loadMoveset2K26, MOVESET_2K26_ROSTER, movesetLabel,\n"
    "    nameStatusLabel, slotAt, wrestlerLabel, type Moveset2K26,\n"
    "} from '../data/moveset2k26';",
    'imports',
)

# 2. state (after the editorSegments state)
rep(
    "    const [editorSegments, setEditorSegments] = useState<string[]>(['stiff_palm', 'shoulder_reckoning', 'broken_architect_bomb']);",
    "    const [editorSegments, setEditorSegments] = useState<string[]>(['stiff_palm', 'shoulder_reckoning', 'broken_architect_bomb']);\n"
    "\n"
    "    // --- 2K26 full movesets: the real 2K26 data layer (673 wrestlers x 358\n"
    "    // slots) shown read-only, with one button to copy the derived curated\n"
    "    // 109 into this editor where the move exists in Bannon's library. ---\n"
    "    const [show2K26, setShow2K26] = useState(false);\n"
    "    const [twok26CharId, setTwok26CharId] = useState(312);\n"
    "    const [twok26Moveset, setTwok26Moveset] = useState<Moveset2K26 | null>(null);\n"
    "    const [twok26Loading, setTwok26Loading] = useState(false);\n"
    "    const [twok26Error, setTwok26Error] = useState<string | null>(null);",
    '2K26 state',
)

# 3a. load effect (after the subpanel effect)
rep(
    "    // Keep the subpanel valid when the category changes.\n"
    "    useEffect(() => {\n"
    "        if (!category.subpanels.includes(subpanel)) {\n"
    "            setSubpanel(category.subpanels[0]);\n"
    "        }\n"
    "    }, [categoryId]); // eslint-disable-line react-hooks/exhaustive-deps",
    "    // Keep the subpanel valid when the category changes.\n"
    "    useEffect(() => {\n"
    "        if (!category.subpanels.includes(subpanel)) {\n"
    "            setSubpanel(category.subpanels[0]);\n"
    "        }\n"
    "    }, [categoryId]); // eslint-disable-line react-hooks/exhaustive-deps\n"
    "\n"
    "    // Load the picked wrestler's full 2K26 moveset when the 2K26 panel is open.\n"
    "    useEffect(() => {\n"
    "        if (!show2K26) return;\n"
    "        let cancelled = false;\n"
    "        setTwok26Loading(true);\n"
    "        setTwok26Error(null);\n"
    "        loadMoveset2K26(twok26CharId)\n"
    "            .then((ms) => { if (!cancelled) setTwok26Moveset(ms); })\n"
    "            .catch((e) => { if (!cancelled) setTwok26Error(String((e as Error)?.message ?? e)); })\n"
    "            .finally(() => { if (!cancelled) setTwok26Loading(false); });\n"
    "        return () => { cancelled = true; };\n"
    "    }, [show2K26, twok26CharId]);",
    '2K26 load effect',
)

# 3b. groups memo (after the issues memo — must stay above the isEditor early return)
rep(
    "    const filled = useMemo(() => countFilledSlots(moveset), [moveset]);\n"
    "    const issues = useMemo(() => validateMoveset(moveset, moveIdSet()), [moveset]);",
    "    const filled = useMemo(() => countFilledSlots(moveset), [moveset]);\n"
    "    const issues = useMemo(() => validateMoveset(moveset, moveIdSet()), [moveset]);\n"
    "\n"
    "    const twok26Groups = useMemo(\n"
    "        () => (twok26Moveset ? groupSlotsBySituation(twok26Moveset) : []),\n"
    "        [twok26Moveset],\n"
    "    );",
    '2K26 groups memo',
)

# 4. copy handler (after handleImportDna)
rep(
    "        setMoveset(imported);\n"
    "        setDnaInput('');\n"
    "        setShowDna(false);\n"
    "        setNotice('Moveset imported from DNA.');\n"
    "    };",
    "        setMoveset(imported);\n"
    "        setDnaInput('');\n"
    "        setShowDna(false);\n"
    "        setNotice('Moveset imported from DNA.');\n"
    "    };\n"
    "\n"
    "    const handleCopyCurated109 = () => {\n"
    "        if (!twok26Moveset) return;\n"
    "        const curated = twok26Moveset.moveset_2k26_shape.curated_109;\n"
    "        let matched = 0;\n"
    "        let missing = 0;\n"
    "        let next = moveset;\n"
    "        for (const [bannonSlot, slotIndex] of Object.entries(curated)) {\n"
    "            const slot = slotAt(twok26Moveset, slotIndex);\n"
    "            const name = slot?.display_name;\n"
    "            if (!name) { missing += 1; continue; }\n"
    "            const libMove = MOVE_LIBRARY_BY_ID[slugifyMoveName(name)];\n"
    "            if (!libMove) { missing += 1; continue; }\n"
    "            next = assignToSlot(next, bannonSlot, libMove.MoveID);\n"
    "            matched += 1;\n"
    "        }\n"
    "        setMoveset(next);\n"
    "        setNotice(`Copied ${matched} moves from ${movesetLabel(twok26Moveset)} into the editor. ${missing} had no match in Bannon's ${MOVE_LIBRARY.length}-move library yet — the 2K26 moves land in the library as their clips do.`);\n"
    "    };",
    'copy-curated handler',
)

# 5. twok26View JSX (before the main return)
TWOK26_VIEW = """    const twok26View = (
        <div className="flex-1 flex flex-col min-h-0">
            <div className="p-4 border-b border-neutral-800">
                <div className="flex items-center gap-3 flex-wrap">
                    <select
                        value={twok26CharId}
                        onChange={(e) => setTwok26CharId(parseInt(e.target.value, 10))}
                        className="bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm text-white focus:outline-none max-w-xs"
                    >
                        {MOVESET_2K26_ROSTER.map((r) => (
                            <option key={r.char_id} value={r.char_id}>
                                {wrestlerLabel(r)} — {r.slots_assigned}/358 moves
                            </option>
                        ))}
                    </select>
                    <button
                        onClick={handleCopyCurated109}
                        disabled={!twok26Moveset}
                        className="px-3 py-2 text-white rounded text-xs font-bold uppercase tracking-wider transition-colors disabled:opacity-40 hover:brightness-110"
                        style={{ background: K2_RED }}
                    >
                        Copy curated 109 into editor
                    </button>
                    <button
                        onClick={() => setShow2K26(false)}
                        className="px-3 py-2 bg-neutral-800 hover:bg-neutral-700 text-neutral-300 rounded text-xs font-bold uppercase"
                    >
                        Back to editor
                    </button>
                </div>
                {twok26Moveset && (
                    <p className="text-xs text-neutral-400 mt-2">
                        {movesetLabel(twok26Moveset)} — {twok26Moveset.moveset_2k26_shape.slots_assigned} of 358 slots filled in 2K26&apos;s real files
                        · curated 109: {twok26Moveset.moveset_2k26_shape.curated_109_filled}/109
                        · 2K26 charId {twok26Moveset.char_id_2k26}.
                        Moves marked &ldquo;name not in the files yet&rdquo; are real 2K26 moves whose display names live in a string table we haven&apos;t pulled.
                    </p>
                )}
            </div>
            <div className="flex-1 overflow-y-auto p-4 space-y-5">
                {twok26Loading && <div className="text-sm text-neutral-400">Loading the full moveset…</div>}
                {twok26Error && <div className="text-sm text-red-400">Could not load this moveset: {twok26Error}</div>}
                {!twok26Loading && !twok26Error && twok26Groups.map((g) => (
                    <div key={g.situation}>
                        <div className="text-xs font-bold text-neutral-300 uppercase tracking-widest mb-2">
                            {g.situation} · {g.slots.length}
                        </div>
                        <div className="space-y-1">
                            {g.slots.map((s) => (
                                <div key={s.slot} className="flex items-center justify-between px-3 py-2 bg-neutral-900 border border-neutral-800 rounded-lg">
                                    <div className="flex items-center gap-3 min-w-0">
                                        <span className="text-[11px] font-mono text-neutral-500 w-8 shrink-0">#{s.slot}</span>
                                        <span className="text-sm text-white truncate">{s.display_name ?? `Move #${s.move_id}`}</span>
                                        {s.name_status !== 'named' && (
                                            <span className="text-[10px] text-yellow-300 bg-yellow-950/50 border border-yellow-800/50 rounded-full px-2 py-0.5 shrink-0">
                                                {nameStatusLabel(s.name_status)}
                                            </span>
                                        )}
                                    </div>
                                    <span className="text-[11px] text-neutral-500 font-mono shrink-0">ID {s.move_id}</span>
                                </div>
                            ))}
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );

"""
rep(
    "    return (\n"
    "        <K2Shell title=\"CUSTOM MOVE-SET\" breadcrumb=\"NORMAL EDIT\" prompts={shellPrompts} fullWidth>",
    TWOK26_VIEW
    + "    return (\n"
    "        <K2Shell title=\"CUSTOM MOVE-SET\" breadcrumb=\"NORMAL EDIT\" prompts={shellPrompts} fullWidth>",
    'twok26View JSX',
)

# 6. left-column button (under the MOVES header)
rep(
    "                        <div className=\"px-2 py-1 flex items-baseline gap-2\">\n"
    "                            <span className=\"text-sm font-bold text-white tracking-widest\">MOVES</span>\n"
    "                            <span className=\"text-[11px] text-neutral-400\">{filled.filled}/{filled.total} filled · {MOVE_LIBRARY.length} moves</span>\n"
    "                        </div>",
    "                        <div className=\"px-2 py-1 flex items-baseline gap-2\">\n"
    "                            <span className=\"text-sm font-bold text-white tracking-widest\">MOVES</span>\n"
    "                            <span className=\"text-[11px] text-neutral-400\">{filled.filled}/{filled.total} filled · {MOVE_LIBRARY.length} moves</span>\n"
    "                        </div>\n"
    "                        <button\n"
    "                            onClick={() => setShow2K26((v) => !v)}\n"
    "                            className={`mx-2 mb-1 px-3 py-2 rounded-lg text-xs font-bold uppercase tracking-wider text-left transition-colors ${show2K26 ? 'text-white' : 'bg-neutral-800 text-neutral-300 hover:bg-neutral-700'}`}\n"
    "                            style={show2K26 ? { background: K2_RED } : undefined}\n"
    "                        >\n"
    "                            2K26 full movesets · 673 wrestlers\n"
    "                        </button>",
    'left-column button',
)

# 7. hide the second panel while the 2K26 panel is open (like library)
rep(
    "                    {/* Second panel: sub-groups (FRONT / REAR / CARRY...), chains, or payback slots. */}\n"
    "                    {!isLibrary && (",
    "                    {/* Second panel: sub-groups (FRONT / REAR / CARRY...), chains, or payback slots. */}\n"
    "                    {!isLibrary && !show2K26 && (",
    'second-panel conditional',
)

# 8. main-area conditional
rep(
    "                        {isLibrary ? libraryView : isCombos ? combosView : isPaybacks ? paybacksView : slotsView}",
    "                        {show2K26 ? twok26View : isLibrary ? libraryView : isCombos ? combosView : isPaybacks ? paybacksView : slotsView}",
    'main-area conditional',
)

assert src != orig
open(PATH, 'w').write(src)
print(f'wrote {PATH} ({len(src.splitlines())} lines)')
