package com.swampwanderer;

/**
 * Centralized combat and weapon balance constants for Swamp Wanderer.
 */
public final class SwampBalance {
    private SwampBalance() {}

    // Twin Bog-Iron Fangs combo scaling (+15% per hit, max +75% at 5 stacks)
    public static final float COMBO_BONUS_PER_STACK = 0.15f;
    public static final int MAX_COMBO_STACKS = 5;
    public static final long COMBO_WINDOW_TICKS = 60L;

    // Epic Fight Twin Fangs attack speed divisors
    public static final float AUTO_ATTACK_BASIS_SPEED = 2.35f;
    public static final float AUTO3_BASIS_SPEED = 2.25f;
    public static final float AIRSLASH_BASIS_SPEED = 2.20f;
}
