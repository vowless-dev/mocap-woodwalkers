package net.vowless.mocapwoodwalkers.test;

import tocraft.remorphed.network.NetworkHandler;
import tocraft.walkers.api.variant.ShapeType;

/** Separate class, because Remorphed is optional. */
public class RemorphedRequest
{
	public static void send(ShapeType<?> type)
	{
		NetworkHandler.sendSwap2ndShapeRequest(type);
	}
}
