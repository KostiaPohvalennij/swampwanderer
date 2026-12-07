/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.common.EventBusSubscriber$Bus
 *  net.neoforged.neoforge.client.event.ClientTickEvent$Pre
 *  net.neoforged.neoforge.client.event.InputEvent$InteractionKeyMappingTriggered
 *  net.neoforged.neoforge.client.event.InputEvent$MouseScrollingEvent
 *  net.neoforged.neoforge.client.event.MovementInputUpdateEvent
 *  net.neoforged.neoforge.event.RegisterCommandsEvent
 *  net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent
 *  net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent$Start
 *  net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent$Tick
 *  net.neoforged.neoforge.event.entity.living.LivingEvent$LivingJumpEvent
 *  net.neoforged.neoforge.event.entity.player.AttackEntityEvent
 *  net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$EntityInteract
 *  net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$LeftClickBlock
 *  net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$RightClickBlock
 *  net.neoforged.neoforge.event.entity.player.PlayerInteractEvent$RightClickItem
 */
package com.swampwanderer.event;

import com.mojang.brigadier.CommandDispatcher;
import com.swampwanderer.SwampWandererMod;
import com.swampwanderer.command.BossArenaCommand;
import com.swampwanderer.entity.ForgottenSwampWandererEntity;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = SwampWandererMod.MODID)
public class BossEvents {
    private static boolean isRootStunned(LivingEntity entity) {
        return entity != null && entity.hasEffect(SwampWandererMod.ROOT_STUN);
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        BossArenaCommand.register((CommandDispatcher<CommandSourceStack>)event.getDispatcher());
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof ForgottenSwampWandererEntity && !(event.getEntity() instanceof Player)) {
            event.setCanceled(true);
            event.setNewAboutToBeSetTarget(null);
            LivingEntity livingEntity = event.getEntity();
            if (livingEntity instanceof Mob) {
                Mob mob = (Mob)livingEntity;
                mob.setTarget(null);
                mob.setLastHurtByMob(null);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (BossEvents.isRootStunned(event.getEntity())) {
            Vec3 dm = event.getEntity().getDeltaMovement();
            event.getEntity().setDeltaMovement(0.0, Math.min(0.0, dm.y), 0.0);
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (BossEvents.isRootStunned((LivingEntity)event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (BossEvents.isRootStunned((LivingEntity)event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (BossEvents.isRootStunned((LivingEntity)event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (BossEvents.isRootStunned((LivingEntity)event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (BossEvents.isRootStunned((LivingEntity)event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onUseItemStart(LivingEntityUseItemEvent.Start event) {
        if (BossEvents.isRootStunned(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onUseItemTick(LivingEntityUseItemEvent.Tick event) {
        if (BossEvents.isRootStunned(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @EventBusSubscriber(modid = SwampWandererMod.MODID, value = Dist.CLIENT)
    public static class ClientBossEvents {
        private static int lockedHotbarSlot = -1;

        @SubscribeEvent
        public static void onMovementInputUpdate(MovementInputUpdateEvent event) {
            Player player = event.getEntity();
            if (BossEvents.isRootStunned((LivingEntity)player)) {
                event.getInput().forwardImpulse = 0.0f;
                event.getInput().leftImpulse = 0.0f;
                event.getInput().up = false;
                event.getInput().down = false;
                event.getInput().left = false;
                event.getInput().right = false;
                event.getInput().jumping = false;
                event.getInput().shiftKeyDown = false;
            }
        }

        @SubscribeEvent
        public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (BossEvents.isRootStunned((LivingEntity)player)) {
                event.setCanceled(true);
                event.setSwingHand(false);
            }
        }

        @SubscribeEvent
        public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (BossEvents.isRootStunned((LivingEntity)player)) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onClientTickPre(ClientTickEvent.Pre event) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (BossEvents.isRootStunned((LivingEntity)player)) {
                if (lockedHotbarSlot < 0) {
                    lockedHotbarSlot = player.getInventory().selected;
                } else {
                    player.getInventory().selected = lockedHotbarSlot;
                }
                for (KeyMapping hotbarKey : mc.options.keyHotbarSlots) {
                    while (hotbarKey.consumeClick()) {
                    }
                    hotbarKey.setDown(false);
                }
                mc.options.keyAttack.setDown(false);
                mc.options.keyUse.setDown(false);
                mc.options.keyJump.setDown(false);
                mc.options.keyShift.setDown(false);
                for (KeyMapping km : mc.options.keyMappings) {
                    if (!km.getCategory().toLowerCase().contains("epicfight") && !km.getName().toLowerCase().contains("epicfight")) continue;
                    while (km.consumeClick()) {
                    }
                    km.setDown(false);
                }
            } else {
                lockedHotbarSlot = -1;
            }
        }
    }
}

