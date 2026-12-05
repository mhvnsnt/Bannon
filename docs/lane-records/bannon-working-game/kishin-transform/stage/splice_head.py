#!/usr/bin/env python3
"""Splice BANNON_CHAR_ACTION into BOTH engine files identically.
Lane (j5b). Base: muse/web-upgrade @ 6acbbaa1 (fetch-head/BANNON_v150*.html). Lane (j5c) re-splice.
Every edit asserts its anchor occurs EXACTLY ONCE in each file before
applying, and re-verifies the result after. Never rebuild the dist.
"""
import sys, os

W = os.path.dirname(os.path.abspath(__file__))
FETCH = os.path.join(W, '..', 'fetch-head')
OUT = os.path.join(W, 'patched')
os.makedirs(OUT, exist_ok=True)

module = open(os.path.join(W, 'BANNON_CHAR_ACTION.js'), encoding='utf-8').read()
assert '</script' not in module, 'module must not contain a literal script close tag'
assert 'BANNON_CHAR_ACTION' in module

# E4a anchor (keymap comment tail) — verified unique in both files at build time
EDITS = [
    ('E1-css', '.act-grab   { border-color:#aa55ff; color:#cc88ff; box-shadow:0 0 14px rgba(170,85,255,0.45); } /* grapple */',
     '\n.act-charaction { border-color:#39ff6a; color:#7dff9e; box-shadow:0 0 14px rgba(57,255,106,0.45); } /* character-specific action (2K26 RT + D-pad Down) */',
     'append'),
    ('E2-touch-btn', '    <button class="act-btn act-grab" data-btn="grab">\u25cb<span class="lbl-sub">GRAB</span></button>',
     '\n    <button class="act-btn act-charaction" data-btn="charaction">\u2726<span class="lbl-sub">CHAR ACTION</span></button>',
     'append'),
    ('E3-btn-branch', "      if (kind==='block'){ heldBtns['block']=true; if(window.__tryReversal) window.__tryReversal(fighters&&fighters[0]); }",
     "\n      else if (kind==='charaction'){ try{ window.BANNON_CHAR_ACTION && window.BANNON_CHAR_ACTION.triggerPlayer(); }catch(e){} }",
     'append'),
    ('E4a-keymap-comment', '    // M = move forge                 ESC/P = pause',
     '\n    // C = character action (2K26 RT + D-pad Down: strap removal / transform)',
     'append'),
    ('E4b-key-c', "    else if (k==='f'){ heldBtns['block']=true; }",
     "    else if (k==='c'){ try{ window.BANNON_CHAR_ACTION && window.BANNON_CHAR_ACTION.triggerPlayer(); }catch(e){} }\n",
     'prepend'),
    ('E5-startfight-hook', "  if(typeof applyChosenModels==='function') applyChosenModels();  // then per-side fallback for any unset",
     "\n  // CHARACTER-SPECIFIC ACTION: a fighter who ENTERED as a transformed form (e.g. a Kishin attire) starts transformed.\n  if(window.BANNON_CHAR_ACTION&&window.BANNON_CHAR_ACTION.applyStartForms) try{ window.BANNON_CHAR_ACTION.applyStartForms(); }catch(e){}",
     'append'),
]

TAIL_ANCHOR = ("try{ console.log('%c[BANNON_CROWD_PLACEMENT] live v' + VERSION + ' \u2014 audience seats only, ramp CLEAR "
               "(BANNON_CROWD_PLACEMENT.setEnabled / fixCrowd / status)', 'color:#ff7a1a'); }catch(e){}\n})();\n</script>\n")

def splice(text, fname):
    for name, anchor, ins, mode in EDITS:
        n = text.count(anchor)
        assert n == 1, f'{fname} {name}: anchor count {n} (want 1)'
        if mode == 'append':
            text = text.replace(anchor, anchor + ins, 1)
        else:
            text = text.replace(anchor, ins + anchor, 1)
        print(f'  {fname} {name}: OK')
    # E6 tail brick
    n = text.count(TAIL_ANCHOR)
    assert n == 1, f'{fname} E6-tail: anchor count {n} (want 1)'
    brick = ("\n/* ===== BANNON_CHAR_ACTION (src/modules/BANNON_CHAR_ACTION.js, inlined RAW — "
             "lane (j5b), 2K26 character-specific action system) ===== */\n" + module + "\n")
    text = text.replace(TAIL_ANCHOR,
                        TAIL_ANCHOR.replace('})();\n</script>\n', '})();\n' + brick + '</script>\n'), 1)
    assert text.count('window.BANNON_CHAR_ACTION = {') == 1, f'{fname}: module install count wrong'
    assert text.count('<button class="act-btn act-charaction"') == 1, f'{fname}: touch button count wrong'
    assert text.count("querySelector('[data-btn=\"charaction\"]')") == 1, f'{fname}: module selfTest ref count wrong'
    assert text.count("k==='c'") == 1, f'{fname}: C-key count wrong'
    print(f'  {fname} E6-tail: OK')
    return text

for fname in ('BANNON_v150.html', 'BANNON_v150.src.html'):
    src = open(os.path.join(FETCH, fname), encoding='utf-8').read()
    out = splice(src, fname)
    op = os.path.join(OUT, fname)
    open(op, 'w', encoding='utf-8').write(out)
    print(f'WROTE {op} ({len(out)} bytes, +{len(out)-len(src)})')
print('SPLICE COMPLETE')
