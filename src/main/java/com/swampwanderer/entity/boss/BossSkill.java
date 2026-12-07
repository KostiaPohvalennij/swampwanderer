package com.swampwanderer.entity.boss;

public enum BossSkill {
    CLAW_SWIPE("attack_claw_swipe", "attack_claw_swipe_left", 32, 15, 1.0f, false, 0, 0, 0),
    TWIN_COMBO_1("twin_combo_1", null, 10, 5, 1.70f, false, 0, 0, 0),
    TWIN_COMBO_2("twin_combo_2", null, 10, 5, 1.70f, false, 0, 0, 0),
    TWIN_COMBO_3("twin_combo_3", null, 12, 4, 1.50f, false, 0, 0, 0),
    TWIN_COMBO_4("twin_combo_4", null, 14, 8, 1.36f, false, 0, 0, 0),
    AOE_SWEEP("attack_aoe_sweep", null, 28, 12, 1.0f, true, 160, 160, 14),
    PETAL_NOVA("attack_petal_nova", null, 25, 11, 1.0f, true, 150, 150, 10),
    TOXIC_SPIT("attack_toxic_spit", "attack_toxic_spit_left", 22, 10, 1.0f, true, 130, 130, 11),
    ROOT_LASH("attack_root_lash", null, 26, 14, 1.0f, true, 180, 160, 15),
    SAKURA_BLOOM("attack_sakura_bloom", null, 28, 15, 1.0f, true, 240, 200, 17),
    IMPALE_RAM("attack_impale_ram", null, 35, 14, 1.0f, true, 140, 140, 14),
    PHASE2_TRANSITION("phase2_transition", null, 56, 34, 1.0f, false, 0, 0, 0);

    public final String animName;
    public final String leftAnimName;
    public final int durationTicks;
    public final int impactElapsedTicks;
    public final float animSpeed;
    public final boolean regularSkill;
    public final int cdPhase1;
    public final int cdPhase2;
    public final int weight;

    BossSkill(
        String animName,
        String leftAnimName,
        int durationTicks,
        int impactElapsedTicks,
        float animSpeed,
        boolean regularSkill,
        int cdPhase1,
        int cdPhase2,
        int weight
    ) {
        this.animName = animName;
        this.leftAnimName = leftAnimName;
        this.durationTicks = durationTicks;
        this.impactElapsedTicks = impactElapsedTicks;
        this.animSpeed = animSpeed;
        this.regularSkill = regularSkill;
        this.cdPhase1 = cdPhase1;
        this.cdPhase2 = cdPhase2;
        this.weight = weight;
    }

    public boolean isTwinCombo() {
        return this == TWIN_COMBO_1 || this == TWIN_COMBO_2 || this == TWIN_COMBO_3 || this == TWIN_COMBO_4;
    }

    public boolean isMobileCast() {
        return this == ROOT_LASH || this == TOXIC_SPIT || this == PETAL_NOVA || this == SAKURA_BLOOM;
    }
}
