package com.zeml.rotp_zmca.mixin;

import com.github.standobyte.jojo.action.stand.GoldExperienceHeal;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.zeml.rotp_zmca.RipplesAliveAddon;
import forge.net.mca.entity.VillagerEntityMCA;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GoldExperienceHeal.class, remap = false)
public class GoldExperienceHealMixin {

    @Inject(method = "giveGEHealEffect", at = @At("TAIL"))
    private static void onGiveGEHealEffect(LivingEntity entity, IStandPower userPower, int durationMax, CallbackInfo ci){
        if(!entity.level.isClientSide && entity instanceof VillagerEntityMCA &&
                entity.getHealth() < entity.getMaxHealth() && userPower.getUser() instanceof PlayerEntity){
            ServerPlayerEntity player = (ServerPlayerEntity) userPower.getUser();
            if(Math.random()< (double) 1/3){
                RipplesAliveAddon.getLogger().debug("Stand {}", entity.getEntity().getName());
                ((VillagerEntityMCA) entity).getVillagerBrain().rewardHearts(player, 3);
            }
        }
    }

}
