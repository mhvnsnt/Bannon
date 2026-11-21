# Table-matched join (M2 lane, 2026-11-19): 2K MoveID -> (AnimID,
# AnimFileId hex, confidence). Machine-matched against the No Mercy
# move table itself (western-heart main,
# teardown/wwf-no-mercy/moves/moves.json, 1,682 entries) — exact
# name match, unambiguous AnimID (or resolved by the 2K row's own
# required position; see M2_DATATABLE.md). The game's own anim_ids
# were spot-checked against the hand-verified map on 8 moves (exact).
# All Medium: right move, best pick, visuals unconfirmed by hand.
# Hand-verified AKI_ANIM_JOIN_2K above always wins on conflict.
AKI_ANIM_JOIN_2K_TABLE = {
    'backslide_pin':             (0x2A1, '0x35C3', 'Medium'),  # Backslide Pin — [Move Names] Front Grapple Strong
    'brainbuster':               (0x307, '0x3629', 'Medium'),  # Brainbuster — [Move Names] Front Grapple Strong
    'chokeslam':                 (0xE1E, '0x4140', 'Medium'),  # Chokeslam — [Move Names] Running Front Grapple
    'death_valley_driver':       (0x19F, '0x34C1', 'Medium'),  # Death Valley Driver — [Move Names] Front Grapple Strong
    'diving_headbutt':           (0xDD5, '0x40F7', 'Medium'),  # Diving Headbutt — [Move Names] Flying Attack Strong Laying Opponent
    'dragon_sleeper_hold':       (0xBBB, '0x3EDD', 'Medium'),  # Dragon Sleeper Hold — [Move Names] Upper Body Sitting Up Ground Grapple
    'electric_chair_drop':       (0x576, '0x3898', 'Medium'),  # Electric Chair Drop — [Move Names] Back Grapple Special
    'eye_rake':                  (0x5F, '0x3381', 'Medium'),  # Eye rake — [Move Names] Front Grapple Weak (A)
    'full_nelson_face_drop':     (0x586, '0x38A8', 'Medium'),  # Full Nelson Face Drop — [Move Names] Back Grapple Special
    'full_nelson_slam':          (0x55E, '0x3880', 'Medium'),  # Full Nelson Slam — [Move Names] Back Grapple Strong
    'guillotine_drop':           (0xEA3, '0x41C5', 'Medium'),  # Guillotine Drop — [Move Names] (Apron) Strong Grapple From Apron
    'knee_drop':                 (0xD87, '0x40A9', 'Medium'),  # Knee Drop — [Move Names] Running Ground Attack
    'low_blow':                  (0xA53, '0x3D75', 'Medium'),  # Low Blow — [Move Names] Recovering Attack
    'reverse_suplex':            (0x53E, '0x3860', 'Medium'),  # Reverse Suplex — [Move Names] Back Grapple Strong
    'roundhouse_kick':           (0xEBC, '0x41DE', 'Medium'),  # Roundhouse Kick — [Move Names] (Apron) Apron Attack to inside
    'running_knee_strike':       (0x177, '0x3499', 'Medium'),  # Running Knee Strike — [Move Names] Front Grapple Strong
    'sharpshooter':              (0xCBC, '0x3FDE', 'Medium'),  # Sharpshooter — [Move Names] Special Ground Grapple Facing Up (Feet)
    'small_package':             (0x239, '0x355B', 'Medium'),  # Small Package — [Move Names] Front Grapple Strong
    'standing_armbar':           (0x381, '0x36A3', 'Medium'),  # Standing Armbar — [Move Names] Front Grapple Strong
    'suplex':                    (0x91, '0x33B3', 'Medium'),  # Suplex — [Move Names] Weak Grapple (B)
    'tombstone_piledriver':      (0x4F6, '0x3818', 'Medium'),  # Tombstone Piledriver — [Move Names] Front Grapple Special
}

# Damage join (M2 lane, 2026-11-19): 2K MoveID -> (DamageIndex,
# SpiritGain, SpiritDrain, BloodChance, KOChance, HeadDamage,
# BodyDamage, ArmDamage, LegDamage, MoveType, AkiMenuLabel). Values
# copied VERBATIM from the No Mercy damage table (western-heart
# main, teardown/wwf-no-mercy/moves/move-damage.json, 2,136 rows;
# damage_index == row position, verified) via the NM move entry's
# damage_info pointer — the source game's own damage data. Covers
# the 10 hand-verified links AND the 21 table-matched links above.
# SpiritDrain stays negative as stored (same as the AKI import).
AKI_DAMAGE_JOIN_2K = {
    'ankle_lock':                (24, 2, 3, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Lower Body Facing Up Ground Grapple'),
    'backslide_pin':             (84, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Front Grapple Strong'),
    'brainbuster':               (96, 5, -7, 0, 0, 1, 2, 0, 0, 0, '[Move Names] Front Grapple Strong'),
    'chokeslam':                 (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] Running Front Grapple'),
    'core_stunner':              (130, 0, -2, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Front Grapple Special'),
    'death_valley_driver':       (82, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Front Grapple Strong'),
    'diving_headbutt':           (80, 7, -10, 0, 0, 3, 0, 0, 0, 0, '[Move Names] Flying Attack Strong Laying Opponent'),
    'dragon_sleeper_hold':       (40, 5, -7, 0, 0, 0, 2, 0, 0, 4, '[Move Names] Upper Body Sitting Up Ground Grapple'),
    'electric_chair_drop':       (98, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Back Grapple Special'),
    'eye_rake':                  (32, 7, -10, 0, 0, 0, 4, 0, 0, 0, '[Move Names] Front Grapple Weak (A)'),
    'frog_splash':               (84, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Flying Attack Weak Laying Opponent'),
    'full_nelson_face_drop':     (96, 5, -7, 0, 0, 1, 2, 0, 0, 0, '[Move Names] Back Grapple Special'),
    'full_nelson_slam':          (80, 7, -10, 0, 0, 3, 0, 0, 0, 0, '[Move Names] Back Grapple Strong'),
    'german_suplex':             (80, 7, -10, 0, 0, 3, 0, 0, 0, 0, '[Move Names] Back Grapple Strong'),
    'german_suplex_pin':         (84, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Back Grapple Strong'),
    'gore':                      (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] Running Attack (Opp standing)'),
    'guillotine_drop':           (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] (Apron) Strong Grapple From Apron'),
    'knee_drop':                 (35, 7, -10, 0, 0, 0, 0, 0, 0, 8, '[Move Names] Running Ground Attack'),
    'low_blow':                  (16, 2, 3, 1, 0, 0, 0, 0, 0, 0, '[Move Names] Recovering Attack'),
    'multiple_german_suplex':    (80, 7, -10, 0, 0, 3, 0, 0, 0, 0, '[Move Names] Back Grapple Special'),
    'piledriver':                (64, 10, -12, 0, 0, 1, 0, 0, 0, 0, '[Move Names] Weak Grapple (B)'),
    'reverse_suplex':            (80, 7, -10, 0, 0, 3, 0, 0, 0, 0, '[Move Names] Back Grapple Strong'),
    'roundhouse_kick':           (16, 2, 3, 1, 0, 0, 0, 0, 0, 0, '[Move Names] (Apron) Apron Attack to inside'),
    'running_knee_strike':       (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] Front Grapple Strong'),
    'senton_splash':             (16, 2, 3, 1, 0, 0, 0, 0, 0, 0, '[Move Names] Running Ground Attack'),
    'sharpshooter':              (24, 2, 3, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Special Ground Grapple Facing Up (Feet)'),
    'small_package':             (84, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Front Grapple Strong'),
    'spear':                     (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] Running Attack (Opp standing)'),
    'standing_armbar':           (40, 5, -7, 0, 0, 0, 2, 0, 0, 4, '[Move Names] Front Grapple Strong'),
    'suplex':                    (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] Weak Grapple (B)'),
    'tombstone_piledriver':      (131, 10, -12, 0, 0, 1, 0, 0, 0, 0, '[Move Names] Front Grapple Special'),
}
