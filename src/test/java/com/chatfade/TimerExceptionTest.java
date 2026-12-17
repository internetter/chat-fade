package com.chatfade;

import net.runelite.api.ChatMessageType;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Per-type timer exceptions (#52).
 *
 * <p>Display Duration covers everything; a type can be made an exception to it. Three settings
 * can claim a message, so the order is most specific first: the watch list picked out this one
 * message, an exception covers its whole category, Display Duration covers the rest.
 */
public class TimerExceptionTest
{
	@Test
	public void displayDurationAppliesWhenNoExceptionIsSet()
	{
		assertEquals(20_000L, ChatFadePlugin.displayMsFor(false, 0, 0, 20));
	}

	@Test
	public void anExceptionBeatsDisplayDuration()
	{
		// The reporter's example: everything at 20s, private messages at 40s.
		assertEquals(40_000L, ChatFadePlugin.displayMsFor(false, 0, 40, 20));
	}

	@Test
	public void anExceptionCanAlsoBeShorter()
	{
		// The second asker wanted game chat at 3s against a longer default.
		assertEquals(3_000L, ChatFadePlugin.displayMsFor(false, 0, 3, 20));
	}

	@Test
	public void watchedBeatsAnException()
	{
		// A watched word picks out one message; an exception covers a whole category, so the
		// watch list is the more specific of the two and wins.
		assertEquals(60_000L, ChatFadePlugin.displayMsFor(true, 60, 40, 20));
	}

	@Test
	public void anExceptionStillAppliesToAWatchedMessageWithNoWatchedDuration()
	{
		// Watched Message Duration at 0 means "no special treatment", so the message falls
		// through to its category rather than all the way to Display Duration.
		assertEquals(40_000L, ChatFadePlugin.displayMsFor(true, 0, 40, 20));
	}

	@Test
	public void theOldThreeArgumentFormStillMeansNoException()
	{
		// Kept so existing behaviour, and the tests that pin it, are unchanged.
		assertEquals(ChatFadePlugin.displayMsFor(false, 0, 0, 5),
			ChatFadePlugin.displayMsFor(false, 0, 5));
		assertEquals(ChatFadePlugin.displayMsFor(true, 60, 0, 5),
			ChatFadePlugin.displayMsFor(true, 60, 5));
	}

	// ── Category mapping ────────────────────────────────────

	@Test
	public void everyMessageTypeHasACategory()
	{
		for (ChatMessageType type : ChatMessageType.values())
		{
			assertNotNull("no category for " + type, MessageCategory.of(type));
		}
	}

	@Test
	public void aNullTypeFallsBackRatherThanThrowing()
	{
		assertEquals(MessageCategory.GAME, MessageCategory.of(null));
	}

	@Test
	public void theGroupingMatchesTheVisibilitySwitch()
	{
		// Mirrors isMessageTypeEnabled, including the places it differs from the colour
		// switch: login/logout sits with private chat, and the other notifications with game
		// messages. Spot-checked per channel so a regrouping cannot pass unnoticed.
		assertEquals(MessageCategory.PUBLIC, MessageCategory.of(ChatMessageType.PUBLICCHAT));
		assertEquals(MessageCategory.PUBLIC, MessageCategory.of(ChatMessageType.MODCHAT));
		assertEquals(MessageCategory.PRIVATE, MessageCategory.of(ChatMessageType.PRIVATECHAT));
		assertEquals(MessageCategory.PRIVATE, MessageCategory.of(ChatMessageType.PRIVATECHATOUT));
		assertEquals(MessageCategory.PRIVATE,
			MessageCategory.of(ChatMessageType.LOGINLOGOUTNOTIFICATION));
		assertEquals(MessageCategory.CLAN, MessageCategory.of(ChatMessageType.CLAN_CHAT));
		assertEquals(MessageCategory.CLAN, MessageCategory.of(ChatMessageType.CLAN_MESSAGE));
		assertEquals(MessageCategory.GIM, MessageCategory.of(ChatMessageType.CLAN_GIM_CHAT));
		assertEquals(MessageCategory.GUEST_CLAN,
			MessageCategory.of(ChatMessageType.CLAN_GUEST_CHAT));
		assertEquals(MessageCategory.FRIENDS, MessageCategory.of(ChatMessageType.FRIENDSCHAT));
		assertEquals(MessageCategory.TRADE, MessageCategory.of(ChatMessageType.TRADEREQ));
		assertEquals(MessageCategory.EXAMINE, MessageCategory.of(ChatMessageType.ITEM_EXAMINE));
		assertEquals(MessageCategory.BROADCAST, MessageCategory.of(ChatMessageType.BROADCAST));
		assertEquals(MessageCategory.NPC_DIALOGUE, MessageCategory.of(ChatMessageType.DIALOG));
		assertEquals(MessageCategory.GAME, MessageCategory.of(ChatMessageType.GAMEMESSAGE));
		assertEquals(MessageCategory.GAME, MessageCategory.of(ChatMessageType.SPAM));
		assertEquals(MessageCategory.GAME,
			MessageCategory.of(ChatMessageType.FRIENDNOTIFICATION));
	}

	// ── Defaults ────────────────────────────────────────────

	@Test
	public void everyExceptionDefaultsToOff()
	{
		// Zero everywhere is what makes this feature invisible until someone opts in, so an
		// upgrade cannot change how long anybody's messages last.
		ChatFadeConfig defaults = new ChatFadeConfig() {};

		for (MessageCategory category : MessageCategory.values())
		{
			assertEquals("timer exception for " + category + " must default to 0",
				0, category.timerSeconds(defaults));
		}
	}

	@Test
	public void aPickedExceptionReachesTheCategory()
	{
		ChatFadeConfig picked = new ChatFadeConfig()
		{
			@Override
			public int privateChatTimer()
			{
				return 40;
			}
		};

		assertEquals(40, ChatFadePlugin.exceptionSecondsFor(picked, ChatMessageType.PRIVATECHAT));
		assertEquals(0, ChatFadePlugin.exceptionSecondsFor(picked, ChatMessageType.CLAN_CHAT));
	}
}
