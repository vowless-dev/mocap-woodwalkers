package net.vowless.mocapwoodwalkers.mixin;

import dev.tocraft.walkers.api.PlayerAbilities;
import net.minecraft.server.level.ServerPlayer;
import net.vowless.mocapwoodwalkers.MorphEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerAbilities.class, remap = false)
public class PlayerAbilitiesMixin
{
	@Inject(method = "useAbility", at = @At("HEAD"))
	private static void beforeUseAbility(ServerPlayer player, CallbackInfo ci)
	{
		MorphEffects.begin(player);
	}

	@Inject(method = "useAbility", at = @At("RETURN"))
	private static void afterUseAbility(ServerPlayer player, CallbackInfo ci)
	{
		MorphEffects.end(player);
	}
}
