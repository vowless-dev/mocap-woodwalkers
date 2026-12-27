package net.vowless.mocapwoodwalkers.test.harness;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.vowless.mocapwoodwalkers.test.WoodwalkersTest;

/** Minimal replacement for the client game test API, which doesn't exist on NeoForge. */
public class HarnessRunner implements ClientModInitializer
{
	private static boolean started = false;

	@Override public void onInitializeClient()
	{
		if (System.getenv("MOCAP_TEST") == null) { return; }

		ServerTickEvents.END_SERVER_TICK.register(WoodwalkersTest::watch);
		ClientTickEvents.END_CLIENT_TICK.register((minecraft) ->
		{
			ClientGameTestContext.onClientTick();
			if (started || minecraft.gui.screen() == null || minecraft.gui.overlay() != null) { return; }

			started = true;
			Thread thread = new Thread(HarnessRunner::runTests, "Test thread");
			thread.setDaemon(true);
			thread.start();
		});
	}

	private static void runTests()
	{
		int exitCode = 0;
		try { new WoodwalkersTest().runTest(new ClientGameTestContext()); }
		catch (Throwable e)
		{
			e.printStackTrace();
			exitCode = 1;
		}
		System.out.println("Tests finished with exit code " + exitCode);
		System.out.flush();
		if (exitCode != 0) { Runtime.getRuntime().halt(exitCode); }
		Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
	}
}
