package com.zeml.rotp_zmca.mixin;

import com.github.standobyte.jojo.item.StandArrowItem;
import com.github.standobyte.jojo.power.IPower;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.type.StandType;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.item.BabyItem;
import forge.net.mca.server.world.data.BabyTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Mixin(value = BabyItem.class, remap = false)
public class BabyItemMixin {

    @Inject(method = "birthChild", at = @At("TAIL"))
    private void onBirthChild(BabyTracker.ChildSaveState state, ServerWorld world, ServerPlayerEntity player, CallbackInfoReturnable<VillagerEntityMCA> cir){
        handleStandPower(state, world,cir.getReturnValue());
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

    @Unique
    private void handleStandPower(BabyTracker.ChildSaveState state, ServerWorld world, VillagerEntityMCA child) {
        try {
            Class<?> configClass = Class.forName("net.weever.rotp_mwp.Config");
            Method getConfigMethod = configClass.getMethod("getCommonConfigInstance", boolean.class);
            Object configInstance = getConfigMethod.invoke(null, false);
            Field chanceField = configInstance.getClass().getField("percentageChanceToGettingAStandForMob");
            int standChance = (int) chanceField.get(configInstance);
            Stream<UUID> var10000 = state.getParents();
            List<Entity> parents =  var10000.map(world::getEntity).filter(Objects::nonNull).collect(Collectors.toList());
            Optional<Entity> mother = parents.stream().findFirst();
            Optional<Entity> father = parents.stream().skip(1L).findFirst();
            if(ModList.get().isLoaded("rotp_mwp")){
                boolean motherStand = false;
                boolean fatherStand = false;
                if(mother.get() instanceof LivingEntity){
                    motherStand = IStandPower.getStandPowerOptional((LivingEntity) mother.get()).map(IPower::hasPower).orElse(false);
                }
                if(father.get() instanceof LivingEntity){
                    fatherStand = IStandPower.getStandPowerOptional((LivingEntity) father.get()).map(IPower::hasPower).orElse(false);
                }
                if(fatherStand || motherStand){
                    standChance = (int) (100-(100*(motherStand?.5:1)*(fatherStand?.5:1)));
                }
                if(Math.random()*100<standChance){
                    mCA_Ripples_MWP$giveStand(child);
                }
            }


        } catch (Exception e) {
            System.err.println("It didn't find rotp_mwp: " + e.getMessage());
        }
    }
}
