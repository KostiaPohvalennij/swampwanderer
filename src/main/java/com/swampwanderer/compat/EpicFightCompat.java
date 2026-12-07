package com.swampwanderer.compat;

import com.swampwanderer.SwampBalance;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackAnimationProperty;
import yesman.epicfight.api.animation.types.AirSlashAnimation;
import yesman.epicfight.api.animation.types.ComboAttackAnimation;
import yesman.epicfight.api.animation.types.MovementAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.event.types.registry.WeaponCapabilityPresetRegistryEvent;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.gameasset.ColliderPreset;
import yesman.epicfight.registry.entries.EpicFightParticles;
import yesman.epicfight.registry.entries.EpicFightSounds;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.CapabilityItem.Styles;
import yesman.epicfight.world.capabilities.item.CapabilityItem.WeaponCategories;
import yesman.epicfight.world.capabilities.item.WeaponCapability;

/**
 * Registers custom Epic Fight animations and weapon capability preset
 * for Twin Bog-Iron Fangs without modifying any built-in Epic Fight animations.
 */
public final class EpicFightCompat {
    public static AnimationManager.AnimationAccessor<StaticAnimation> TWIN_FANGS_IDLE;
    public static AnimationManager.AnimationAccessor<MovementAnimation> TWIN_FANGS_WALK;
    public static AnimationManager.AnimationAccessor<MovementAnimation> TWIN_FANGS_RUN;
    public static AnimationManager.AnimationAccessor<ComboAttackAnimation> TWIN_FANGS_AUTO1;
    public static AnimationManager.AnimationAccessor<ComboAttackAnimation> TWIN_FANGS_AUTO2;
    public static AnimationManager.AnimationAccessor<ComboAttackAnimation> TWIN_FANGS_AUTO3;
    public static AnimationManager.AnimationAccessor<AirSlashAnimation> TWIN_FANGS_AIRSLASH;

    @SuppressWarnings("removal")
    public static final Function<Item, CapabilityItem.Builder<?>> TWIN_FANGS_PRESET = (item) ->
        WeaponCapability.builder()
            .category(WeaponCategories.SWORD)
            .styleProvider((entityPatch) -> Styles.TWO_HAND)
            .collider(ColliderPreset.DUAL_SWORD)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .canBePlacedOffhand(true)
            .newStyleCombo(
                Styles.TWO_HAND,
                TWIN_FANGS_AUTO1,
                TWIN_FANGS_AUTO2,
                TWIN_FANGS_AUTO3,
                TWIN_FANGS_AUTO1,
                TWIN_FANGS_AIRSLASH
            )
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.IDLE, TWIN_FANGS_IDLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.WALK, TWIN_FANGS_WALK)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.RUN, TWIN_FANGS_RUN)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.CHASE, TWIN_FANGS_RUN)
            .weaponCombinationPredicator((entityPatch) -> true)
            .comboCancel((style) -> false);

    private EpicFightCompat() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(EpicFightCompat::registerAnimations);
        EpicFightEventHooks.Registry.WEAPON_CAPABILITY_PRESET.registerEvent(EpicFightCompat::registerWeaponPresets);
    }

    private static void registerAnimations(AnimationManager.AnimationRegistryEvent event) {
        event.newBuilder("swampwanderer", EpicFightCompat::buildAnimations);
    }

    private static void buildAnimations(AnimationManager.AnimationBuilder builder) {
        TWIN_FANGS_IDLE = builder.nextAccessor(
            "biped/living/twin_fangs_idle",
            (accessor) -> new StaticAnimation(true, accessor, Armatures.BIPED)
        );
        TWIN_FANGS_WALK = builder.nextAccessor(
            "biped/living/twin_fangs_walk",
            (accessor) -> new MovementAnimation(true, accessor, Armatures.BIPED)
        );
        TWIN_FANGS_RUN = builder.nextAccessor(
            "biped/living/twin_fangs_run",
            (accessor) -> new MovementAnimation(true, accessor, Armatures.BIPED)
        );
        TWIN_FANGS_AUTO1 = builder.nextAccessor(
            "biped/combat/twin_fangs_auto1",
            (accessor) -> new ComboAttackAnimation(
                0.08f, 0.11f, 0.23f, 0.45f,
                ColliderPreset.DUAL_SWORD,
                Armatures.BIPED.get().toolR,
                accessor,
                Armatures.BIPED
            ).addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, SwampBalance.AUTO_ATTACK_BASIS_SPEED)
        );
        TWIN_FANGS_AUTO2 = builder.nextAccessor(
            "biped/combat/twin_fangs_auto2",
            (accessor) -> new ComboAttackAnimation(
                0.08f, 0.08f, 0.22f, 0.45f,
                ColliderPreset.DUAL_SWORD,
                Armatures.BIPED.get().toolL,
                accessor,
                Armatures.BIPED
            ).addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, SwampBalance.AUTO_ATTACK_BASIS_SPEED)
        );
        TWIN_FANGS_AUTO3 = builder.nextAccessor(
            "biped/combat/twin_fangs_auto3",
            (accessor) -> new ComboAttackAnimation(
                0.10f, 0.22f, 0.40f, 0.78f,
                ColliderPreset.DUAL_SWORD,
                Armatures.BIPED.get().toolR,
                accessor,
                Armatures.BIPED
            ).addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, SwampBalance.AUTO3_BASIS_SPEED)
        );
        TWIN_FANGS_AIRSLASH = builder.nextAccessor(
            "biped/combat/twin_fangs_airslash",
            (accessor) -> (AirSlashAnimation) new AirSlashAnimation(
                0.1f, 0.15f, 0.26f, 0.5f,
                ColliderPreset.DUAL_SWORD_AIR_SLASH,
                Armatures.BIPED.get().torso,
                accessor,
                Armatures.BIPED
            ).addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, SwampBalance.AIRSLASH_BASIS_SPEED)
        );
    }

    private static void registerWeaponPresets(WeaponCapabilityPresetRegistryEvent event) {
        event.getTypeEntry().put(
            ResourceLocation.fromNamespaceAndPath("swampwanderer", "twin_fangs"),
            TWIN_FANGS_PRESET
        );
    }
}
