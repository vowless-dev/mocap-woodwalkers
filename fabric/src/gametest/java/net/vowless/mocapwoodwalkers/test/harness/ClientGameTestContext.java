package net.vowless.mocapwoodwalkers.test.harness;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.MinecraftServer;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ClientGameTestContext
{
	private static final Object TICK_LOCK = new Object();
	private static long ticks = 0;
	private static int screenshotCounter = 0;

	static void onClientTick()
	{
		synchronized (TICK_LOCK)
		{
			ticks++;
			TICK_LOCK.notifyAll();
		}
	}

	static <T> T join(CompletableFuture<T> future)
	{
		try { return future.join(); }
		catch (CompletionException e)
		{
			if (e.getCause() instanceof AssertionError error) { throw new AssertionError(error.getMessage(), error); }
			throw e;
		}
	}

	public TestWorldBuilder worldBuilder()
	{
		return new TestWorldBuilder(this);
	}

	public void waitTick()
	{
		waitTicks(1);
	}

	/** Both the client and the server have to execute at least given number of ticks. */
	public void waitTicks(int count)
	{
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		int serverTarget = server != null ? server.getTickCount() + count : 0;

		synchronized (TICK_LOCK)
		{
			long target = ticks + count;
			while (ticks < target)
			{
				try { TICK_LOCK.wait(); }
				catch (InterruptedException e) { throw new RuntimeException(e); }
			}
		}
		if (server != null) { waitForServer(server, serverTarget); }
	}

	private static void waitForServer(MinecraftServer server, int target)
	{
		while (server.getTickCount() < target && server.isRunning())
		{
			try { Thread.sleep(5); }
			catch (InterruptedException e) { throw new RuntimeException(e); }
		}
	}

	public void waitFor(Predicate<Minecraft> predicate, int timeout)
	{
		for (int i = 0; i < timeout; i++)
		{
			if (computeOnClient(predicate::test)) { return; }
			waitTick();
		}
		throw new AssertionError("Timed out waiting for predicate");
	}

	public void waitForScreen(Class<? extends Screen> screen)
	{
		waitFor((minecraft) -> screen.isInstance(minecraft.gui.screen()), 200);
	}

	public void setScreen(Supplier<Screen> screen)
	{
		runOnClient((minecraft) -> minecraft.gui.setScreen(screen.get()));
	}

	public void runOnClient(Consumer<Minecraft> action)
	{
		Minecraft minecraft = Minecraft.getInstance();
		join(minecraft.submit(() -> action.accept(minecraft)));
	}

	public <T> T computeOnClient(Function<Minecraft, T> function)
	{
		Minecraft minecraft = Minecraft.getInstance();
		return join(minecraft.submit(() -> function.apply(minecraft)));
	}

	void executeOnClient(Consumer<Minecraft> action)
	{
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.execute(() -> action.accept(minecraft));
	}

	public void takeScreenshot(String name)
	{
		runOnClient((minecraft) ->
		{
			File directory = new File(minecraft.gameDirectory, "screenshots");
			directory.mkdirs();
			File file = new File(directory, String.format("%04d_%s.png", screenshotCounter++, name));
			Screenshot.takeScreenshot(minecraft.gameRenderer.mainRenderTarget(), (image) ->
			{
				try (image) { image.writeToFile(file); }
				catch (IOException e) { throw new RuntimeException(e); }
			});
		});
	}
}
