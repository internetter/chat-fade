package com.chatfade;

import java.awt.Color;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.ChatMessageType;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Structural checks on the config panel and the built-in colour palette.
 *
 * <p>The position test exists because PR #19 left two Message Types items sharing
 * position 37, which makes their order in the panel arbitrary — a class of bug that is
 * invisible in review but trivial to catch here.
 */
public class ChatFadeConfigTest
{
	/** @return every {@code @ConfigItem}, grouped by the section it belongs to */
	private static Map<String, List<Method>> itemsBySection()
	{
		Map<String, List<Method>> bySection = new HashMap<>();
		for (Method method : ChatFadeConfig.class.getDeclaredMethods())
		{
			ConfigItem item = method.getAnnotation(ConfigItem.class);
			if (item == null)
			{
				continue;
			}
			bySection.computeIfAbsent(item.section(), k -> new ArrayList<>()).add(method);
		}
		return bySection;
	}

	@Test
	public void noTwoItemsInASectionShareAPosition()
	{
		List<String> clashes = new ArrayList<>();

		for (Map.Entry<String, List<Method>> section : itemsBySection().entrySet())
		{
			Map<Integer, String> seen = new HashMap<>();
			for (Method method : section.getValue())
			{
				ConfigItem item = method.getAnnotation(ConfigItem.class);
				String previous = seen.put(item.position(), item.keyName());
				if (previous != null)
				{
					clashes.add(String.format("section '%s' position %d: %s and %s",
						section.getKey(), item.position(), previous, item.keyName()));
				}
			}
		}

		if (!clashes.isEmpty())
		{
			fail("config items share a position, so their panel order is arbitrary:\n  "
				+ String.join("\n  ", clashes));
		}
	}

	@Test
	public void everyConfigItemHasAKeyNameAndDescription()
	{
		for (List<Method> methods : itemsBySection().values())
		{
			for (Method method : methods)
			{
				ConfigItem item = method.getAnnotation(ConfigItem.class);
				assertTrue("missing keyName on " + method.getName(), !item.keyName().isEmpty());
				assertTrue("missing name on " + method.getName(), !item.name().isEmpty());
				assertTrue("missing description on " + method.getName(), !item.description().isEmpty());
			}
		}
	}

	@Test
	public void configKeyNamesAreUnique()
	{
		Set<String> seen = new HashSet<>();
		for (List<Method> methods : itemsBySection().values())
		{
			for (Method method : methods)
			{
				String key = method.getAnnotation(ConfigItem.class).keyName();
				assertTrue("duplicate config keyName: " + key, seen.add(key));
			}
		}
	}

	@Test
	public void newClanTogglesExistAndDefaultToVisible()
	{
		// PR #19 added these; defaulting them to true keeps upgrade behaviour unchanged.
		assertTrue(new ChatFadeConfig() {}.showClanChat());
		assertTrue(new ChatFadeConfig() {}.showGuestClanChat());
		assertTrue(new ChatFadeConfig() {}.showGIMChat());
	}

	@Test
	public void pmDirectionDefaultsOn()
	{
		assertTrue(new ChatFadeConfig() {}.showPmDirection());
	}

	@Test
	public void theLayoutGapsDefaultToWhatUsedToBeHardcoded()
	{
		// #36 asked for both of these to be adjustable. They were LINE_SPACING = 1 and
		// WRAP_INDENT = 12 in the overlay, and nobody who liked the old spacing should have
		// to go and set it back by hand.
		ChatFadeConfig defaults = new ChatFadeConfig() {};

		assertEquals(1, defaults.lineSpacing());

		// #42: the range has to admit negatives, or the setting cannot be tightened at all.
		Range range = range(ChatFadeConfig.class, "lineSpacing");
		assertEquals(-5, range.min());
		assertEquals(20, range.max());
		assertEquals(12, defaults.wrapIndent());
	}

	@Test
	public void theNewGatesDefaultToOff()
	{
		// Both change what the overlay shows, so neither may turn itself on for an upgrade.
		ChatFadeConfig defaults = new ChatFadeConfig() {};

		assertFalse("#38 stops the overlay drawing during dialogue", defaults.hideWhenDialogOpen());
		assertFalse("#37 hides everything that does not match", defaults.allowOnlyMatching());
	}

	// ── Built-in palette (issue #19) ────────────────────────

	@Test
	public void clanVariantsHaveDistinctBuiltInColours()
	{
		Color clan = ChatFadePlugin.getColorForType(ChatMessageType.CLAN_CHAT);
		Color guest = ChatFadePlugin.getColorForType(ChatMessageType.CLAN_GUEST_CHAT);
		Color gim = ChatFadePlugin.getColorForType(ChatMessageType.CLAN_GIM_CHAT);

		assertNotEquals("clan and guest clan must be distinguishable", clan, guest);
		assertNotEquals("clan and GIM must be distinguishable", clan, gim);
		assertNotEquals("guest clan and GIM must be distinguishable", guest, gim);
	}

	@Test
	public void clanBroadcastsMatchTheirChatColour()
	{
		// The *_MESSAGE variants are the system lines for each channel and should track
		// the colour of the channel they belong to.
		assertEquals(ChatFadePlugin.getColorForType(ChatMessageType.CLAN_CHAT),
			ChatFadePlugin.getColorForType(ChatMessageType.CLAN_MESSAGE));
		assertEquals(ChatFadePlugin.getColorForType(ChatMessageType.CLAN_GUEST_CHAT),
			ChatFadePlugin.getColorForType(ChatMessageType.CLAN_GUEST_MESSAGE));
		assertEquals(ChatFadePlugin.getColorForType(ChatMessageType.CLAN_GIM_CHAT),
			ChatFadePlugin.getColorForType(ChatMessageType.CLAN_GIM_MESSAGE));
	}

	@Test
	public void everyMessageTypeResolvesToANonNullColour()
	{
		for (ChatMessageType type : ChatMessageType.values())
		{
			org.junit.Assert.assertNotNull("no colour for " + type,
				ChatFadePlugin.getColorForType(type));
		}
	}

	/**
	 * Every type the config interface hands back must be publicly accessible.
	 *
	 * <p>RuneLite serves the config through a dynamic proxy, which lives outside this package
	 * and therefore cannot touch a package-private type. Declaring an enum for a dropdown
	 * without {@code public} compiles and tests clean, then fails at runtime with an
	 * IllegalAccessError that stops the whole plugin from starting — the panel toggle simply
	 * does nothing. Caught here instead.
	 */
	@Test
	public void everyConfigReturnTypeIsAccessibleToTheProxy()
	{
		for (Method method : ChatFadeConfig.class.getMethods())
		{
			if (method.getAnnotation(ConfigItem.class) == null)
			{
				continue;
			}

			Class<?> returnType = method.getReturnType();
			assertTrue(
				"config method " + method.getName() + " returns " + returnType.getName()
					+ ", which is not public — RuneLite's config proxy cannot access it and the"
					+ " plugin will fail to start",
				java.lang.reflect.Modifier.isPublic(returnType.getModifiers())
			);
		}
	}

	private static Range range(Class<?> type, String method)
	{
		try
		{
			return type.getMethod(method).getAnnotation(Range.class);
		}
		catch (NoSuchMethodException ex)
		{
			throw new AssertionError(ex);
		}
	}

	// ── The colour gate (issue #41) ─────────────────────────

	/** @return the {@code @ConfigItem} stored under this key, or null if nothing uses it */
	private static ConfigItem item(String keyName)
	{
		for (Method method : ChatFadeConfig.class.getDeclaredMethods())
		{
			ConfigItem item = method.getAnnotation(ConfigItem.class);
			if (item != null && keyName.equals(item.keyName()))
			{
				return item;
			}
		}
		return null;
	}

	@Test
	public void theColourGateSitsWithThePickersItGoverns()
	{
		// #41 arrived as "GIM custom colour does nothing at all". It did nothing because this
		// gate defaults on and used to live in Display, two headings from the twelve pickers
		// it silently disables, so the pickers simply looked broken.
		ConfigItem gate = item("useOriginalColors");
		org.junit.Assert.assertNotNull("the colour gate must exist", gate);
		assertEquals(ChatFadeConfig.customColorsSection, gate.section());

		for (Method method : itemsBySection().get(ChatFadeConfig.customColorsSection))
		{
			ConfigItem picker = method.getAnnotation(ConfigItem.class);
			if ("useOriginalColors".equals(picker.keyName()))
			{
				continue;
			}

			assertTrue("the gate must be listed above " + picker.keyName(),
				gate.position() < picker.position());
		}
	}

	@Test
	public void everyCustomColourDefaultsToItsBuiltIn()
	{
		// This is what lets the gate stay a gate rather than being deleted: with the defaults
		// identical, turning it off changes nothing for anyone who never picked a colour. If
		// this ever fails, flipping the gate becomes a visible change on upgrade.
		ChatFadeConfig defaults = new ChatFadeConfig() {};

		for (ChatMessageType type : ChatMessageType.values())
		{
			assertEquals("custom default differs from the built-in colour for " + type,
				ChatFadePlugin.getColorForType(type),
				ChatFadePlugin.getCustomColorForType(defaults, type));
		}
	}

	@Test
	public void aPickedColourIsUsedOnceTheGateIsOff()
	{
		// The half of #41 that is a real question rather than a confusing panel: is the GIM
		// mapping wired up at all? It is — both the chat and the broadcast variant.
		final Color cyan = new Color(0, 255, 255);

		ChatFadeConfig picked = new ChatFadeConfig()
		{
			@Override
			public boolean useOriginalColors()
			{
				return false;
			}

			@Override
			public Color gimChatColor()
			{
				return cyan;
			}
		};

		assertEquals(cyan, ChatFadePlugin.colorForType(picked, ChatMessageType.CLAN_GIM_CHAT));
		assertEquals(cyan, ChatFadePlugin.colorForType(picked, ChatMessageType.CLAN_GIM_MESSAGE));
	}

	@Test
	public void thePickedColourIsIgnoredWhileTheGateIsOn()
	{
		ChatFadeConfig picked = new ChatFadeConfig()
		{
			@Override
			public boolean useOriginalColors()
			{
				return true;
			}

			@Override
			public Color gimChatColor()
			{
				return new Color(0, 255, 255);
			}
		};

		assertEquals(ChatFadePlugin.getColorForType(ChatMessageType.CLAN_GIM_CHAT),
			ChatFadePlugin.colorForType(picked, ChatMessageType.CLAN_GIM_CHAT));
	}
}
