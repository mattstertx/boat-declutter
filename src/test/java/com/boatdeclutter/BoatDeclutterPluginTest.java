package com.boatdeclutter;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class BoatDeclutterPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(BoatDeclutterPlugin.class);
		RuneLite.main(args);
	}
}