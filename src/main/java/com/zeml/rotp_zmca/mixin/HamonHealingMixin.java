package com.zeml.rotp_zmca.mixin;

import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.non_stand.HamonHealing;
import com.github.standobyte.jojo.init.power.non_stand.ModPowers;
import com.github.standobyte.jojo.init.power.non_stand.hamon.ModHamonSkills;
import com.github.standobyte.jojo.power.impl.nonstand.INonStandPower;
import com.github.standobyte.jojo.power.impl.nonstand.type.hamon.HamonData;
import com.github.standobyte.jojo.power.impl.nonstand.type.hamon.HamonUtil;
import com.github.standobyte.jojo.util.mod.JojoModUtil;
import com.zeml.rotp_zmca.RipplesAliveAddon;
import forge.net.mca.entity.VillagerEntityMCA;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HamonHealing.class, remap = false)
public class HamonHealingMixin {

    @Inject(method = "holdTick(Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;Lcom/github/standobyte/jojo/power/impl/nonstand/INonStandPower;ILcom/github/standobyte/jojo/action/ActionTarget;Z)V",at = @At("TAIL"))
    private void onHoldTick(World world, LivingEntity user, INonStandPower power, int ticksHeld, ActionTarget target, boolean requirementsFulfilled, CallbackInfo ci){
        HamonData hamon = power.getTypeSpecificData(ModPowers.HAMON.get()).get();
        if (JojoModUtil.useShiftVar(user)) {
            Entity targetEntity = target.getType() == ActionTarget.TargetType.ENTITY && hamon.isSkillLearned(ModHamonSkills.HEALING_TOUCH.get()) ? target.getEntity() : null;
            if (targetEntity instanceof VillagerEntityMCA && user instanceof PlayerEntity
                    && !world.isClientSide && ticksHeld % 20 ==0 &&
                    ((VillagerEntityMCA) targetEntity).getHealth()<((VillagerEntityMCA) targetEntity).getMaxHealth()) {
                VillagerEntityMCA targetLiving = (VillagerEntityMCA) targetEntity;
                targetLiving.getVillagerBrain().rewardHearts((ServerPlayerEntity) user,3);
            }
        }

    }
}
