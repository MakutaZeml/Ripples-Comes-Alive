package com.zeml.rotp_zmca.mixin;

import com.github.standobyte.jojo.item.StandArrowItem;
import com.github.standobyte.jojo.power.IPower;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.type.StandType;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.entity.VillagerLike;
import forge.net.mca.entity.ai.BreedableRelationship;
import forge.net.mca.entity.ai.Genetics;
import forge.net.mca.entity.ai.Traits;
import forge.net.mca.entity.ai.brain.VillagerBrain;
import forge.net.mca.entity.ai.relationship.CompassionateEntity;
import forge.net.mca.entity.interaction.VillagerCommandHandler;
import forge.net.mca.util.network.datasync.CDataManager;
import net.minecraft.entity.*;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;


@Mixin(value = VillagerEntityMCA.class, remap = false)
public abstract class VillagerEntityMCAMixin extends VillagerEntity implements VillagerLike<VillagerEntityMCA>, INamedContainerProvider, CompassionateEntity<BreedableRelationship>, ICrossbowUser {



    public VillagerEntityMCAMixin(EntityType<? extends VillagerEntity> p_i50182_1_, World p_i50182_2_) {
        super(p_i50182_1_, p_i50182_2_);
    }

    @Inject(method = "createChild", at = @At("TAIL"))
    private void onCreateChild(ServerWorld world, AgeableEntity partner, CallbackInfoReturnable<VillagerEntityMCA> cir){
        VillagerEntityMCA child= cir.getReturnValue();
        mCA_Ripples_MWP$handleStandPower(child,partner);
    }

    @Unique
    private void mCA_Ripples_MWP$handleStandPower(VillagerEntityMCA child, LivingEntity parent1){
        try {
            Class<?> configClass = Class.forName("net.weever.rotp_mwp.Config");
            Method getConfigMethod = configClass.getMethod("getCommonConfigInstance", boolean.class);
            Object configInstance = getConfigMethod.invoke(null, false);
            Field chanceField = configInstance.getClass().getField("percentageChanceToGettingAStandForMob");
            int standChance = (int) chanceField.get(configInstance);
            boolean motherStand = false;
            boolean fatherStand = false;
            if(this instanceof LivingEntity){
                motherStand = IStandPower.getStandPowerOptional(this).map(IPower::hasPower).orElse(false);
            }
            if(parent1 != null){
                fatherStand = IStandPower.getStandPowerOptional(parent1).map(IPower::hasPower).orElse(false);
            }
            if(fatherStand || motherStand){
                standChance = (int) (100-(100*(motherStand?.5:1)*(fatherStand?.5:1)));
            }
            if(Math.random()*100<standChance){
                mCA_Ripples_MWP$giveStand(child);
            }

        } catch (Exception e) {
            System.err.println("It didn't find rotp_mwp: " + e.getMessage());
        }
    }

    @Unique
    public void mCA_Ripples_MWP$giveStand(LivingEntity entity) {
        IStandPower.getStandPowerOptional(entity).map(power -> {
            try{
                Class<?> addonUtilClass = Class.forName("net.weever.rotp_mwp.util.AddonUtil");
                Method randomStandMethod = addonUtilClass.getMethod("randomStand", LivingEntity.class, Random.class);
                StandType<?> standToGive = (StandType<?>) randomStandMethod.invoke(null, entity, entity.getRandom());                if (standToGive != null) {
                    return StandArrowItem.giveStandFromArrow(entity, power, standToGive);
                }
                return false;
            }catch (Exception e) {
                System.err.println("It didn't find rotp_mwp: " + e.getMessage());
            }
            return false;
        });

    }



    @Shadow public abstract Genetics getGenetics();
    @Shadow public abstract Traits getTraits();
    @Shadow public abstract VillagerBrain<?> getVillagerBrain();
    @Shadow public abstract VillagerCommandHandler getInteractions();
    @Shadow public abstract boolean isBurned();
    @Shadow public abstract float getInfectionProgress();
    @Shadow public abstract void setInfectionProgress(float progress);
    @Shadow public abstract BreedableRelationship getRelationships();
    @Shadow public abstract CDataManager<VillagerEntityMCA> getTypeDataManager();
    @Shadow public abstract void setChargingCrossbow(boolean charging);
    @Shadow public abstract void shootCrossbowProjectile(LivingEntity target, ItemStack crossbow, ProjectileEntity projectile, float multiShotSpray);
    @Shadow public abstract void onCrossbowAttackPerformed();
    @Shadow public abstract void performRangedAttack(LivingEntity target, float pullProgress);
    @Shadow public abstract @Nullable Container createMenu(int i, PlayerInventory playerInventory, PlayerEntity playerEntity);


}
