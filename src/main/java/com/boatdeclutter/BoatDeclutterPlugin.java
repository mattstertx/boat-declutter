package com.boatdeclutter;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.Renderable;
import net.runelite.api.Scene;
import net.runelite.api.WorldEntity;
import net.runelite.api.WorldEntityConfig;
import net.runelite.api.WorldView;
import net.runelite.client.callback.Hooks;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.party.PartyService;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(
	name = "Boat Declutter",
	description = "Hides NPC boats and other players' boats",
	tags = {"boat", "boats", "sailing", "hide", "hider", "declutter", "ship"}
)
public class BoatDeclutterPlugin extends Plugin
{
	// World entity config id of the patrolling charter ships. RuneLite has no gameval constant for these.
	private static final int CHARTER_SHIP_CONFIG_ID = 6;

	@Inject
	private Client client;

	@Inject
	private BoatDeclutterConfig config;

	@Inject
	private Hooks hooks;

	@Inject
	private PartyService partyService;

	// Cached so the draw listener does not read the config every frame
	private boolean hideNpcBoats;
	private boolean hideOtherPlayerBoats;
	private boolean keepFriendBoats;
	private boolean keepClanBoats;
	private boolean keepPartyBoats;

	private final Hooks.RenderableDrawListener drawListener = this::shouldDraw;

	@Provides
	BoatDeclutterConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BoatDeclutterConfig.class);
	}

	@Override
	protected void startUp()
	{
		updateConfig();
		hooks.registerRenderableDrawListener(drawListener);
	}

	@Override
	protected void shutDown()
	{
		hooks.unregisterRenderableDrawListener(drawListener);
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (BoatDeclutterConfig.GROUP.equals(event.getGroup()))
		{
			updateConfig();
		}
	}

	private void updateConfig()
	{
		hideNpcBoats = config.hideNpcBoats();
		hideOtherPlayerBoats = config.hideOtherPlayerBoats();
		keepFriendBoats = config.keepFriendBoats();
		keepClanBoats = config.keepClanBoats();
		keepPartyBoats = config.keepPartyBoats();
	}

	/**
	 * Called on the client thread for every entity, every frame. Keep it cheap.
	 */
	private boolean shouldDraw(Renderable renderable, boolean drawingUI)
	{
		if (!(renderable instanceof Scene) || !(hideNpcBoats || hideOtherPlayerBoats))
		{
			return true;
		}

		int worldViewId = ((Scene) renderable).getWorldViewId();
		WorldEntity worldEntity = client.getTopLevelWorldView().worldEntities().byIndex(worldViewId);
		if (worldEntity == null || !isHiddenType(worldEntity))
		{
			return true;
		}

		// Never hide the boat the local player is standing on, whoever owns it
		Player local = client.getLocalPlayer();
		if (local != null && local.getWorldView().getId() == worldViewId)
		{
			return true;
		}

		return hasExemptPlayer(worldEntity.getWorldView());
	}

	private boolean isHiddenType(WorldEntity worldEntity)
	{
		switch (worldEntity.getOwnerType())
		{
			case WorldEntity.OWNER_TYPE_NOT_PLAYER:
				// Not every non-player world entity is a boat (e.g. trawling shoals), so only hide known ids
				return hideNpcBoats && isNpcBoat(worldEntity.getConfig());
			case WorldEntity.OWNER_TYPE_OTHER_PLAYER:
				return hideOtherPlayerBoats;
			default:
				// Includes OWNER_TYPE_SELF_PLAYER
				return false;
		}
	}

	private static boolean isNpcBoat(WorldEntityConfig entityConfig)
	{
		return entityConfig != null && entityConfig.getId() == CHARTER_SHIP_CONFIG_ID;
	}

	private boolean hasExemptPlayer(WorldView worldView)
	{
		if (worldView == null || !(keepFriendBoats || keepClanBoats || keepPartyBoats))
		{
			return false;
		}

		boolean checkParty = keepPartyBoats && partyService.isInParty();
		for (Player player : worldView.players())
		{
			// isFriend() throws when the name has not loaded yet
			if (player == null || player.getName() == null)
			{
				continue;
			}

			if ((keepFriendBoats && player.isFriend())
				|| (keepClanBoats && player.isClanMember())
				|| (checkParty && partyService.getMemberByDisplayName(player.getName()) != null))
			{
				return true;
			}
		}

		return false;
	}
}
