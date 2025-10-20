package com.zeml.rotp_zmca.mixin;

import com.github.standobyte.jojo.action.stand.CrazyDiamondHeal;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.StandUtil;
import com.zeml.rotp_zmca.RipplesAliveAddon;
import forge.net.mca.entity.VillagerEntityMCA;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CrazyDiamondHeal.class, remap = false)
public class CrazyDiamondHealMixin {

    @Inject(method = "healLivingEntity",at = @At("HEAD"))
    private void onHealLivingEntity(World world, LivingEntity entity, StandEntity standEntity, StandEntityTask task, CallbackInfoReturnable<Boolean> cir){
        LivingEntity toHeal = StandUtil.getStandUser(entity);
        RipplesAliveAddon.getLogger().debug("Is this working? {} ", toHeal.getHealth() < toHeal.getMaxHealth());
        if(toHeal instanceof VillagerEntityMCA && standEntity.getUser() instanceof PlayerEntity &&
                !world.isClientSide && toHeal.getHealth() < toHeal.getMaxHealth()){
            ServerPlayerEntity player = (ServerPlayerEntity) standEntity.getUser();
            if(Math.random()< (double) 1 /20){
                RipplesAliveAddon.getLogger().debug("Stand {}", toHeal.getEntity().getName());
                ((VillagerEntityMCA) toHeal).getVillagerBrain().rewardHearts(player, 3);
            }
        }
    }



}
