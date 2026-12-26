package com.boatdeclutter;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(BoatDeclutterConfig.GROUP)
public interface BoatDeclutterConfig extends Config
{
	String GROUP = "boat-declutter";

	@ConfigItem(
		position = 1,
		keyName = "hideNpcBoats",
		name = "Hide NPC boats",
		description = "Hide patrolling charter ships"
	)
	default boolean hideNpcBoats()
	{
		return false;
	}

	@ConfigItem(
		position = 2,
		keyName = "hideOtherPlayerBoats",
		name = "Hide other players' boats",
		description = "Hide boats that belong to other players"
	)
	default boolean hideOtherPlayerBoats()
	{
		return false;
	}

	@ConfigItem(
		position = 3,
		keyName = "keepFriendBoats",
		name = "Keep friends' boats",
		description = "Always show boats that have a friend aboard"
	)
	default boolean keepFriendBoats()
	{
		return false;
	}

	@ConfigItem(
		position = 4,
		keyName = "keepClanBoats",
		name = "Keep clan members' boats",
		description = "Always show boats that have a clan member aboard"
	)
	default boolean keepClanBoats()
	{
		return false;
	}

	@ConfigItem(
		position = 5,
		keyName = "keepPartyBoats",
		name = "Keep party members' boats",
		description = "Always show boats that have a RuneLite party member aboard"
	)
	default boolean keepPartyBoats()
	{
		return false;
	}
}
