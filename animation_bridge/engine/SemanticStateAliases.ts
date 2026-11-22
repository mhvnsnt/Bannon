/* PULLED — mhvnsnt/Brutal-Fist @ main, src/engine/retarget/SemanticStateAliases.ts
 * Fetched 2026-11-21 (pull lane F, move retargeting).
 * License fact: source is mhvnsnt/Brutal-Fist (Mars's own org repo); no separate license file was recorded at fetch.
 * Status: self-contained (imports only three + files pulled alongside it)
 * Changes from upstream: none — verbatim
 * Part of the Bannon retarget pull — see docs/RETARGET-PULL.md.
 * Landing: copy package/animation_bridge/ onto the repo's animation_bridge/.
 */
/**
 * SemanticStateAliases.ts
 * ─────────────────────────────────────────────────────────────────────────────
 * Canonical semantic state alias tables shared between CharacterPipeline,
 * AnimationBridge, and FighterMesh.
 *
 * Extracted here to avoid circular imports between:
 *   animation_bridge/retarget.ts ↔ src/engine/pipeline/CharacterPipeline.ts
 * ─────────────────────────────────────────────────────────────────────────────
 */

/**
 * Maps semantic animation state names to actual clip names from various sources.
 * Used by AnimationBridge to find the best clip for each semantic state.
 */
export const SEMANTIC_STATE_ALIASES: Record<string, string[]> = {
  idle: ['idle', 'Idle', 'neutral', 'Neutral', 'standing', 'Standing', 'stance', 'Stance', 'combatIdle', 'CombatIdle', 'idle_procedural_placeholder', 'IDLE', 'BOX_IDLE', 'STANCE_BLADED', 'STANCE_WIDE', 'DRUNK_IDLE_VARIATION', 'BREAKDANCE_READY', 'LOCO_PROWL', 'ACTION_IDLE_TO_STANDING_IDLE'],
  walk_forward: ['walk', 'Walk', 'walkForward', 'WalkForward', 'walking', 'Walking', 'walk_fwd', 'SBW_walk_fwd', 'walk_forward_procedural_placeholder', 'walk_forward', 'DWARF_WALK', 'DRUNK_WALK', 'GINGA_FORWARD', 'LOCO_STRUT', 'LOCO_LIGHT', 'LOCO_LUMBER', 'LOCO_STALK', 'LOCO_PROWL', 'DRUNK_RUN_FORWARD'],
  walk_back: ['walkBack', 'WalkBack', 'walkBackward', 'WalkBackward', 'walk_back', 'walk_bwd', 'SBW_walk_back', 'walk_back_procedural_placeholder', 'GINGA_BACKWARD', 'INJURED_RUN_BACKWARDS_RIGHT_TURN'],
  strafe_left: ['strafeLeft', 'StrafeLeft', 'sidestepLeft', 'SidestepLeft', 'SBW_strafe_left', 'strafe_left', 'GINGA_SIDEWAYS_2', 'LOCO_PROWL', 'sidestepUp'],
  strafe_right: ['strafeRight', 'StrafeRight', 'sidestepRight', 'SidestepRight', 'SBW_strafe_right', 'strafe_right', 'CROUCH_TORCH_WALK_RIGHT', 'INJURED_TURN_RIGHT', 'sidestepDown'],
  attack_1: ['lightAttack', 'LightAttack', 'punch', 'Punch', 'jab', 'Jab', 'attack', 'Attack', 'LP', 'T_1', 'bf_jab', 'attack_1_procedural_placeholder', 'attack_1', 'BOXING', 'BODY_JAB_CROSS', 'BOXING__1_', 'bf_chop'],
  attack_2: ['heavyAttack', 'HeavyAttack', 'kick', 'Kick', 'cross', 'Cross', 'RP', 'T_2', 'bf_cross', 'attack_2_procedural_placeholder', 'attack_2', 'HURRICANE_KICK', 'DROP_KICK', 'ILLEGAL_KNEE', 'TIGER_FEINT_KICK', 'BASH', 'AU', 'CAPOEIRA', 'bf_kick'],
  block: ['guard', 'Guard', 'block', 'Block', 'defend', 'Defend', 'SBW_guard', 'T_guard', 'block_procedural_placeholder', 'CENTER_BLOCK', 'GUARD_HIGH', 'GUARD_LOW', 'DEFENDER', 'ESQUIVA_4'],
  hit_reaction: ['hit', 'Hit', 'hurt', 'Hurt', 'flinch', 'Flinch', 'hitstun', 'Hitstun', 'SBW_hit', 'T_hit', 'hit_reaction_procedural_placeholder', 'hit_reaction', 'HIT_REACTION', 'HIT_TO_BODY', 'HIT_TO_HEAD', 'BIG_RIB_HIT', 'HIT_ON_THE_BACK', 'HIT_ON_SIDE_OF_HEAD', 'BIG_BODY_BLOW'],
  knockdown: ['knockdown', 'Knockdown', 'ko', 'KO', 'fall', 'Fall', 'SBW_knockdown', 'T_knockdown', 'knockdown_procedural_placeholder', 'FALLING_FLAT_IMPACT', 'FALLING_FORWARD_DEATH', 'DEFEAT', 'DYING_BACKWARDS'],
  getup: ['getUp', 'GetUp', 'quickStand', 'QuickStand', 'gettingUp', 'GettingUp', 'T_quickstand', 'getup_procedural_placeholder', 'getup', 'KIP_UP', 'CORKSCREW_KIP_UP', 'CORKSCREW_EVADE'],
  // Prefer Mixamo-compatible attacker clinch only. Do NOT alias DOUBLE_LEG_TAKEDOWN___VICTIM
  // (victim role) or MoMask STANCE_CROUCH as authored grapple — those stay MISSING_CLIP in preferred bank.
  grapple: ['grab', 'Grab', 'throw', 'Throw', 'grapple', 'Grapple', 'clinch', 'Clinch', 'suplex', 'Suplex', 'chokeslam', 'Chokeslam', 'SBW_throw', 'T_1_3', 'bf_clinch', 'bf_grab', 'SUPLEX', 'GERMANSUPLEX', 'DDT', 'CHOKESLAM', 'DOUBLE_LEG_TAKEDOWN___VICTIM', 'bf_powerbomb', 'bf_suplex', 'bf_exploder', 'bf_maime_driver', 'bf_body_slam', 'CommandThrow'],
  crouch: ['crouch', 'Crouch', 'duck', 'Duck', 'SBW_crouch', 'T_crouch', 'STANCE_CROUCH', 'CROUCH_IDLE_02_LOOKING_AROUND', 'CROUCH_WALK_FORWARD'],
  run: ['run', 'Run', 'running', 'Running', 'sprint', 'Sprint', 'DRUNK_RUN_FORWARD', 'LOCO_LIGHT'],
  dash_forward: ['dashForward', 'DashForward', 'dash', 'Dash', 'run', 'Run', 'dash_forward', 'DRUNK_RUN_FORWARD'],
  backdash: ['backdash', 'Backdash', 'backDash', 'BackDash', 'SBW_backdash', 'T_backdash', 'GINGA_BACKWARD', 'Backdashing'],
  victory: ['victory', 'Victory', 'win', 'Win', 'victoryPose', 'VictoryPose', 'BREAKDANCE_READY', 'STANCE_WIDE'],
  defeat: ['defeat', 'Defeat', 'lose', 'Lose', 'knockdown', 'Knockdown', 'DEFEAT'],
  taunt: ['taunt', 'Taunt', 'idle', 'Idle', 'TAUNT', 'TAUNT_CALLOUT', 'TAUNT_ARMS_WIDE', 'TAUNT_POINT', 'TAUNT_FLEX', 'BREAKDANCE_READY', 'CAPOEIRA'],
  attack_rp: ['attack_rp', 'heavyAttack', 'HeavyAttack', 'COMBO_PUNCH', 'BOXING__2_', 'BOXING__3_', 'BOXING__5_', 'ILLEGAL_ELBOW_PUNCH', 'ILLEGAL_ELBOW_PUNCH__1_', 'BASEBALL_HIT', 'cross', 'Cross', 'RP', 'T_2', 'bf_cross', 'bf_elbow', 'bf_hook', 'bf_uppercut'],
  attack_lk: ['attack_lk', 'lightKick', 'LightKick', 'DROP_KICK', 'ILLEGAL_KNEE', 'TIGER_FEINT_KICK', 'LK', 'T_3', 'bf_lk', 'bf_low_kick', 'bf_mid_kick'],
  attack_rk: ['attack_rk', 'heavyKick', 'HeavyKick', 'HURRICANE_KICK', 'AU', 'CAPOEIRA', 'BASH', 'CROSS_JUMPS', 'RK', 'T_4', 'bf_rk', 'bf_high_kick', 'bf_spin_kick', 'bf_spinning_kick', 'bf_cipher_strike'],
  jump: ['jump', 'Jump', 'hop', 'Hop', 'CROSS_JUMPS', 'BIG_JUMP', 'jumpForward', 'jumpBack'],
};

/**
 * Maps FighterStateMachine combat states to semantic animation states.
 * Used by FighterMesh and AnimationBridge to resolve the correct clip
 * for each combat state transition.
 */
export const COMBAT_STATE_TO_SEMANTIC: Record<string, string> = {
  // Idle / neutral
  idle:              'idle',
  Neutral:           'idle',
  standing:          'idle',
  // Locomotion
  walk:              'walk_forward',
  walkForward:       'walk_forward',
  Walking:           'walk_forward',
  walkBackward:      'walk_back',
  strafeLeft:        'strafe_left',
  strafeRight:       'strafe_right',
  sidestepLeft:      'strafe_left',
  sidestepRight:     'strafe_right',
  Backdashing:       'backdash',
  run:               'walk_forward',
  dash:              'walk_forward',
  dashForward:       'walk_forward',
  crouch:            'crouch',
  crouchWalk:        'walk_forward',
  // Attacks
  lightAttack:       'attack_1',
  light:             'attack_1',
  Startup:           'attack_1',
  Active:            'attack_1',
  heavyAttack:       'attack_2',
  heavy:             'attack_2',
  heatBurst:         'attack_2',
  rageArt:           'attack_2',
  powerCrush:        'attack_2',
  crouchLightAttack: 'attack_1',
  crouchHeavyAttack: 'attack_2',
  jumpAttack:        'attack_2',
  runAttack:         'attack_2',
  CommandThrow:      'grapple',
  ThrowWhiff:        'idle',
  // Guard / block
  guard:             'block',
  Guard:             'block',
  block:             'block',
  Blockstun:         'block',
  guardLow:          'block',
  // Hit reactions
  hit:               'hit_reaction',
  Hitstun:           'hit_reaction',
  HitStun:           'hit_reaction',
  Stunned:           'hit_reaction',
  hitLow:            'hit_reaction',
  hitHigh:           'hit_reaction',
  // Knockdown / wakeup
  knockdown:         'knockdown',
  Knockdown:         'knockdown',
  ko:                'knockdown',
  KO:                'knockdown',
  Crumple:           'knockdown',
  WakeupTechRoll:    'getup',
  WakeupBackrise:    'getup',
  WakeupQuickStand:  'getup',
  wake:              'getup',
  // Post-match
  victory:           'victory',
  defeat:            'knockdown',
  taunt:             'taunt',
  intro:             'idle',
};

/**
 * Infer a semantic state from a clip name via SEMANTIC_STATE_ALIASES.
 * Returns null when no alias matches — never invents idle.
 */
export function inferSemanticStateFromClipName(clipName: string): string | null {
  const lower = clipName.toLowerCase();
  for (const [semanticState, aliases] of Object.entries(SEMANTIC_STATE_ALIASES)) {
    if (aliases.some((a) => a.toLowerCase() === lower || lower === semanticState.toLowerCase())) {
      return semanticState;
    }
  }
  return null;
}
