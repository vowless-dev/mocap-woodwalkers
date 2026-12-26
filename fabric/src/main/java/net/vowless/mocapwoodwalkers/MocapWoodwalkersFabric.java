package net.vowless.mocapwoodwalkers;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class MocapWoodwalkersFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		MocapWoodwalkers.init();
		ServerTickEvents.END_SERVER_TICK.register(ActorMorphs::onEndTick);
	}
}
