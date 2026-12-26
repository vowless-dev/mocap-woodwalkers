package net.vowless.mocapwoodwalkers.mixin;

import net.minecraft.world.entity.player.Player;
import net.vowless.mocapwoodwalkers.MorphEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tocraft.walkers.api.PlayerAbilities;

@Mixin(value = PlayerAbilities.class, remap = false)
public class PlayerAbilitiesMixin
{
	@Inject(method = "useAbility", at = @At("HEAD"))
	private static void beforeUseAbility(Player player, CallbackInfo ci)
	{
		MorphEffects.begin(player);
	}

	@Inject(method = "useAbility", at = @At("RETURN"))
	private static void afterUseAbility(Player player, CallbackInfo ci)
	{
		MorphEffects.end(player);
	}
}
