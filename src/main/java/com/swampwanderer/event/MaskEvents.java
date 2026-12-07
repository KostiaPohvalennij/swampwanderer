package com.swampwanderer.event;

import com.swampwanderer.SwampWandererMod;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid = SwampWandererMod.MODID)
public class MaskEvents {
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) {
            return;
        }
        if (!target.hasEffect(MobEffects.POISON)) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player)) {
            return;
        }
        boolean equipped = CuriosApi.getCuriosInventory(player)
            .map(inv -> inv.isEquipped(SwampWandererMod.FORGOTTEN_CROWN_MASK.get()))
            .orElse(false);
        if (equipped) {
            event.setAmount(event.getAmount() * 1.10f);
        }
    }
}
