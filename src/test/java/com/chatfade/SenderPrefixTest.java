package com.chatfade;

import net.runelite.api.ChatMessageType;
import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * A trade request rendered as "Tanver: Tanver wishes to trade with you." (#46).
 *
 * <p>The game supplies the sender separately *and* names them inside its own sentence, so the
 * overlay's usual "Name: " prefix duplicated it. Captured from a live client.
 */
public class SenderPrefixTest
{
	@Test
	public void aTradeRequestDoesNotRepeatTheName()
	{
		assertFalse(ChatFadePlugin.showsSenderPrefix(ChatMessageType.TRADEREQ, "Tanver",
			"Tanver wishes to trade with you."));
	}

	@Test
	public void otherGameNotificationsKeepTheirPrefix()
	{
		// Only a sentence that opens with the sender is a duplicate; anything else still reads
		// as chat and keeps its prefix.
		assertTrue(ChatFadePlugin.showsSenderPrefix(ChatMessageType.TRADEREQ, "Tanver",
			"wishes to trade with you."));
	}

	@Test
	public void aPlayerMayTypeTheirOwnName()
	{
		// The same shape, but typed by a player: "Danky: Danky is great" is correct, and
		// suppressing the prefix here would be the same bug in reverse.
		assertTrue(ChatFadePlugin.showsSenderPrefix(ChatMessageType.PUBLICCHAT, "Danky",
			"Danky is great"));
		assertTrue(ChatFadePlugin.showsSenderPrefix(ChatMessageType.CLAN_CHAT, "Danky",
			"Danky is great"));
		assertTrue(ChatFadePlugin.showsSenderPrefix(ChatMessageType.PRIVATECHAT, "Danky",
			"Danky is great"));
	}

	@Test
	public void ordinaryChatIsUnaffected()
	{
		assertTrue(ChatFadePlugin.showsSenderPrefix(ChatMessageType.PUBLICCHAT, "Danky", "hello"));
		assertTrue(ChatFadePlugin.showsSenderPrefix(ChatMessageType.CLAN_CHAT, "Adelie",
			"nice drop"));
	}

	@Test
	public void aNameThatMerelyPrefixesAnotherNameStillShows()
	{
		// "Danky" is not "Dankye": the sentence is about someone else, so the prefix stays.
		assertTrue(ChatFadePlugin.showsSenderPrefix(ChatMessageType.TRADEREQ, "Danky",
			"Dankye wishes to trade with you."));
	}

	@Test
	public void nullsNeverSuppressThePrefix()
	{
		assertTrue(ChatFadePlugin.showsSenderPrefix(ChatMessageType.TRADEREQ, null, "x"));
		assertTrue(ChatFadePlugin.showsSenderPrefix(ChatMessageType.TRADEREQ, "Tanver", null));
	}
}
