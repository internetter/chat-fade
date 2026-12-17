package com.chatfade;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.runelite.api.ChatMessageType;
import net.runelite.api.gameval.InterfaceID;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * The separate private message section: which messages go to it, how its size limit pushes
 * out the oldest, where it stacks against the main feed, and which "Clear history" clicks
 * empty it.
 */
public class PrivateMessageSectionTest
{
	private static FadingMessage pm(String text)
	{
		return FadingMessage.builder()
			.senderName("From Bob")
			.text(text)
			.type(ChatMessageType.PRIVATECHAT)
			.messageId(-1)
			.build();
	}

	@Test
	public void everyPrivateMessageDirectionCounts()
	{
		assertTrue(ChatFadePlugin.isPrivateMessage(ChatMessageType.PRIVATECHAT));
		assertTrue(ChatFadePlugin.isPrivateMessage(ChatMessageType.MODPRIVATECHAT));
		assertTrue(ChatFadePlugin.isPrivateMessage(ChatMessageType.PRIVATECHATOUT));
	}

	@Test
	public void otherChatIsNotAPrivateMessage()
	{
		assertFalse(ChatFadePlugin.isPrivateMessage(ChatMessageType.PUBLICCHAT));
		assertFalse(ChatFadePlugin.isPrivateMessage(ChatMessageType.GAMEMESSAGE));
		assertFalse(ChatFadePlugin.isPrivateMessage(ChatMessageType.CLAN_CHAT));
		// Friend login notices live on the Private tab but are not messages from anyone.
		assertFalse(ChatFadePlugin.isPrivateMessage(ChatMessageType.LOGINLOGOUTNOTIFICATION));
	}

	@Test
	public void privateMessagesStayInTheFeedUntilTheSectionIsTurnedOn()
	{
		assertFalse(ChatFadePlugin.routesToPrivateSection(ChatMessageType.PRIVATECHAT, false));
		assertTrue(ChatFadePlugin.routesToPrivateSection(ChatMessageType.PRIVATECHAT, true));
		assertTrue(ChatFadePlugin.routesToPrivateSection(ChatMessageType.PRIVATECHATOUT, true));
	}

	@Test
	public void otherChatNeverGoesToThePrivateSection()
	{
		assertFalse(ChatFadePlugin.routesToPrivateSection(ChatMessageType.PUBLICCHAT, true));
		assertFalse(ChatFadePlugin.routesToPrivateSection(ChatMessageType.GAMEMESSAGE, true));
	}

	@Test
	public void aNewMessageOverTheLimitPushesOutTheOldest()
	{
		List<FadingMessage> section = new ArrayList<>();
		FadingMessage first = pm("one");
		FadingMessage second = pm("two");
		FadingMessage third = pm("three");

		ChatFadePlugin.addToPrivateSection(section, first, 2);
		ChatFadePlugin.addToPrivateSection(section, second, 2);
		ChatFadePlugin.addToPrivateSection(section, third, 2);

		assertEquals(2, section.size());
		assertSame(second, section.get(0));
		assertSame(third, section.get(1));
	}

	@Test
	public void aLimitOfZeroKeepsNothing()
	{
		List<FadingMessage> section = new ArrayList<>();
		ChatFadePlugin.addToPrivateSection(section, pm("hi"), 0);
		assertTrue(section.isEmpty());
	}

	@Test
	public void loweringTheLimitDropsTheOldestFirst()
	{
		FadingMessage a = pm("a");
		FadingMessage b = pm("b");
		FadingMessage c = pm("c");
		List<FadingMessage> section = new ArrayList<>(Arrays.asList(a, b, c));

		ChatFadePlugin.trimToLimit(section, 1);

		assertEquals(1, section.size());
		assertSame(c, section.get(0));
	}

	@Test
	public void theSectionCanStackAboveTheFeed()
	{
		List<String> stacked = ChatFadeOverlay.stackSections(
			Arrays.asList("feed1", "feed2"), Arrays.asList("pm1"), true);
		assertEquals(Arrays.asList("pm1", "feed1", "feed2"), stacked);
	}

	@Test
	public void theSectionCanStackBelowTheFeed()
	{
		List<String> stacked = ChatFadeOverlay.stackSections(
			Arrays.asList("feed1", "feed2"), Arrays.asList("pm1"), false);
		assertEquals(Arrays.asList("feed1", "feed2", "pm1"), stacked);
	}

	@Test
	public void clearingThePrivateTabClearsTheSection()
	{
		assertTrue(ChatFadePlugin.clearsPrivateHistory(
			"<col=ffff00>Private:</col> Clear history", InterfaceID.Chatbox.CHAT_PRIVATE));
	}

	@Test
	public void clearingAllClearsTheSection()
	{
		assertTrue(ChatFadePlugin.clearsPrivateHistory(
			"<col=ffff00>All:</col> Clear history", InterfaceID.Chatbox.CHAT_ALL));
	}

	@Test
	public void clearingAnotherTabLeavesTheSectionAlone()
	{
		assertFalse(ChatFadePlugin.clearsPrivateHistory(
			"<col=ffff00>Public:</col> Clear history", InterfaceID.Chatbox.CHAT_PUBLIC));
	}

	@Test
	public void otherPrivateTabOptionsLeaveTheSectionAlone()
	{
		assertFalse(ChatFadePlugin.clearsPrivateHistory("Switch tab", InterfaceID.Chatbox.CHAT_PRIVATE));
		assertFalse(ChatFadePlugin.clearsPrivateHistory(null, InterfaceID.Chatbox.CHAT_PRIVATE));
	}
}
