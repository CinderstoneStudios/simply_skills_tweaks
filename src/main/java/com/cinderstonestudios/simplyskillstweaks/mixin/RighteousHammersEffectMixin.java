package com.cinderstonestudios.simplyskillstweaks.mixin;

import com.cinderstonestudios.simplyskillstweaks.skill.HammerProjectile;
import com.cinderstonestudios.simplyskillstweaks.skill.RighteousHammersDamage;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.sweenus.simplyskills.effects.RighteousHammersEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(RighteousHammersEffect.class)
public abstract class RighteousHammersEffectMixin {

    @WrapOperation(
        method = "lambda$applyUpdateEffect$2",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
        )
    )
    private static boolean simply_skills_tweaks$scaleHammerDamage(LivingEntity target, DamageSource source, float amount, Operation<Boolean> original) {
        return original.call(target, source, RighteousHammersDamage.scale(source, amount));
    }

    @ModifyArg(
        method = "applyEffectTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/sweenus/simplyskills/abilities/SignatureAbilities;castSpellEngineIndirectTarget(Lnet/minecraft/world/entity/player/Player;Ljava/lang/String;ILnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)V"
        ),
        index = 1
    )
    private String simply_skills_tweaks$pickHammerProjectile(Player player, String spellId, int range, Entity target, BlockPos pos) {
        return HammerProjectile.pick(player, spellId);
    }
}
