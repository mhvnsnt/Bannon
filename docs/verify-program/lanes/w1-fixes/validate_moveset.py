#!/usr/bin/env python3
"""Replicate UBannonMovesetDataLibrary::LoadMovesetFromJson +
ValidateMoveset (BannonMovesetDataLibrary.cpp:390-479) in Python, since
no UE toolchain exists in the sandbox. Constants from BannonMoveData.h:
MaxSignatures 5, MaxFinishers 5, ComboCount 30, ComboMinSteps 2,
ComboMaxSteps 4. Loader pads combos to 30 with empty chains; empty
strings become None and are skipped by CheckMove.

Usage: validate_moveset.py <moves_dt.json> <slots_dt.json> <default_moveset.json>
Exit 0 + 'PASS' when ValidateMoveset returns zero issues.
"""
import json
import sys

MAX_SIG = 5
MAX_FIN = 5
COMBO_COUNT = 30
COMBO_MIN = 2
COMBO_MAX = 4


def main():
    moves_dt = json.load(open(sys.argv[1], encoding='utf-8'))
    slots_dt = json.load(open(sys.argv[2], encoding='utf-8'))
    state = json.load(open(sys.argv[3], encoding='utf-8'))
    assert state['Version'] == 1, 'moveset JSON is not version 1'

    valid_moves = set(moves_dt.keys())
    slot_labels = {s['SlotId']: s['Label'] for s in slots_dt.values()}
    issues = []

    def check_move(move_id, where):
        if not move_id:  # None / empty -> skipped
            return
        if move_id not in valid_moves:
            issues.append(f"{where} points to a move that is not in the catalogue: {move_id}.")

    # Filled slots: loader skips empty move strings.
    for slot_id, move_id in state['Slots'].items():
        if not move_id:
            continue
        label = slot_labels.get(slot_id)
        if label is None:
            issues.append(f"Unknown slot in the moveset: {slot_id}.")
            continue
        check_move(move_id, f"Slot {label}")

    sigs = [s for s in state['Signatures']]
    fins = [f for f in state['Finishers']]
    if len(sigs) != MAX_SIG:
        issues.append(f"Signatures must have exactly {MAX_SIG} slots.")
    if len(fins) != MAX_FIN:
        issues.append(f"Finishers must have exactly {MAX_FIN} slots.")
    for i, s in enumerate(sigs):
        check_move(s, f"Signature {i + 1}")
    for i, f in enumerate(fins):
        check_move(f, f"Finisher {i + 1}")
    check_move(state.get('SuperFinisher'), "Super Finisher")

    paybacks = [p if p else None for p in state.get('Paybacks', [])]
    if len(paybacks) == 2 and paybacks[0] and paybacks[0] == paybacks[1]:
        issues.append("The same payback is equipped twice — pick two different ones.")

    combos = list(state.get('Combos', []))
    while len(combos) < COMBO_COUNT:  # loader pads with empty chains
        combos.append({'Id': f"combo_{len(combos) + 1:02d}", 'Name': f"Combo {len(combos) + 1}",
                       'Steps': [], 'EnderMoveId': ''})
    if len(combos) != COMBO_COUNT:
        issues.append(f"Combos must have exactly {COMBO_COUNT} chains.")
    for chain in combos:
        where = chain.get('Name') or chain.get('Id')
        steps = chain.get('Steps', [])
        ender = chain.get('EnderMoveId') or ''
        if not steps and not ender:
            continue  # empty chain: fine
        if 0 < len(steps) < COMBO_MIN:
            issues.append(f"{where} needs at least {COMBO_MIN} hits in the chain.")
        if len(steps) > COMBO_MAX:
            issues.append(f"{where} has too many hits — {COMBO_MAX} at most.")
        if steps and steps[0] != 'light':
            issues.append(f"{where} must start with a light attack.")
        if steps and not ender:
            issues.append(f"{where} has a chain but no ender move picked.")
        check_move(ender, where + " ender")

    if issues:
        print(f"FAIL — {len(issues)} issue(s):")
        for i in issues:
            print(f"  - {i}")
        return 1
    print("PASS — ValidateMoveset returns zero issues.")
    return 0


if __name__ == '__main__':
    sys.exit(main())
