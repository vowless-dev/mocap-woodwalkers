package net.vowless.mocapwoodwalkers;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(MocapWoodwalkers.MOD_ID)
public class MocapWoodwalkersNeoForge
{
	public MocapWoodwalkersNeoForge()
	{
		MocapWoodwalkers.init();
		NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, (event) -> ActorMorphs.onEndTick(event.getServer()));
	}
}
