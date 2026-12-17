package com.chatfade;

import java.awt.Color;
import java.awt.event.KeyEvent;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.FontType;
import net.runelite.client.config.Keybind;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup("chatfade")
public interface ChatFadeConfig extends Config
{
	// ── Timing ──────────────────────────────────────────────

	@ConfigSection(
		name = "Timing",
		description = "Control how long messages stay visible and how they fade",
		position = 0
	)
	String timingSection = "timing";

	@ConfigItem(
		keyName = "displayDuration",
		name = "Display Duration",
		description = "How long (seconds) a message stays at full opacity before fading",
		position = 1,
		section = timingSection
	)
	@Units(Units.SECONDS)
	@Range(min = 1, max = 300)
	default int displayDuration()
	{
		return 3;
	}

	@ConfigItem(
		keyName = "fadeDuration",
		name = "Fade Duration",
		description = "How long (seconds) the fade-out animation takes",
		position = 2,
		section = timingSection
	)
	@Units(Units.SECONDS)
	@Range(min = 1, max = 15)
	default int fadeDuration()
	{
		return 2;
	}

	// ── Timer Exceptions ───────────────────────

	@ConfigSection(
		name = "Timer Exceptions",
		description = "Make individual message types last longer or shorter than Display "
			+ "Duration. Anything left at 0 uses Display Duration as usual.",
		position = 5,
		closedByDefault = true
	)
	String timerExceptionsSection = "timerExceptions";

	@ConfigItem(
		keyName = "gameMessagesTimer",
		name = "Game Messages",
		description = "How long game Messages stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 1,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int gameMessagesTimer()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "publicChatTimer",
		name = "Public Chat",
		description = "How long public Chat stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 2,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int publicChatTimer()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "privateChatTimer",
		name = "Private Messages",
		description = "How long private Messages stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 3,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int privateChatTimer()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "clanChatTimer",
		name = "Clan Chat",
		description = "How long clan Chat stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 4,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int clanChatTimer()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "gimChatTimer",
		name = "GIM Chat",
		description = "How long gIM Chat stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 5,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int gimChatTimer()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "guestChatTimer",
		name = "Guest Clan Chat",
		description = "How long guest Clan Chat stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 6,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int guestChatTimer()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "friendsChatTimer",
		name = "Friends Chat",
		description = "How long friends Chat stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 7,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int friendsChatTimer()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "tradeTimer",
		name = "Trade Messages",
		description = "How long trade Messages stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 8,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int tradeTimer()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "examineTimer",
		name = "Examine Messages",
		description = "How long examine Messages stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 9,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int examineTimer()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "broadcastTimer",
		name = "Broadcast Messages",
		description = "How long broadcast Messages stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 10,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int broadcastTimer()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "npcDialogueTimer",
		name = "NPC Dialogue",
		description = "How long nPC Dialogue stay at full opacity, instead of Display "
			+ "Duration. Leave at 0 to use Display Duration.",
		position = 11,
		section = timerExceptionsSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int npcDialogueTimer()
	{
		return 0;
	}

	// ── Display ─────────────────────────────────────────────

	@ConfigSection(
		name = "Display",
		description = "Visual appearance settings",
		position = 10
	)
	String displaySection = "display";

	@ConfigItem(
		keyName = "maxMessages",
		name = "Max Visible Messages",
		description = "Maximum number of messages shown at once",
		position = 11,
		section = displaySection
	)
	@Range(min = 1, max = 20)
	default int maxMessages()
	{
		return 8;
	}

	@ConfigItem(
		keyName = "fontType",
		name = "Font",
		description = "Font used for fading text and typing overlay",
		position = 12,
		section = displaySection
	)
	default FontType fontType()
	{
		return FontType.SMALL;
	}

	@ConfigItem(
		keyName = "maxMessageWidth",
		name = "Max Message Width",
		description = "Maximum width in pixels before a message is truncated",
		position = 13,
		section = displaySection
	)
	@Range(min = 200, max = 800)
	default int maxMessageWidth()
	{
		return 500;
	}

	@ConfigItem(
		keyName = "xOffset",
		name = "Horizontal Offset",
		description = "Shift the overlay right (positive) or left (negative) from its default position",
		position = 22,
		section = displaySection
	)
	@Units(Units.PIXELS)
	@Range(min = -2000, max = 2000)
	default int xOffset()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "yOffset",
		name = "Vertical Offset",
		description = "Shift the overlay down (positive) or up (negative) from its default position",
		position = 23,
		section = displaySection
	)
	@Units(Units.PIXELS)
	@Range(min = -2000, max = 2000)
	default int yOffset()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "bottomPadding",
		name = "Bottom Padding",
		description = "Gap between the overlay and the chatbox below it. Only applies when "
			+ "'Anchored / Draggable Overlay' is off, since an anchored overlay sits wherever "
			+ "it is dragged.",
		position = 28,
		section = displaySection
	)
	@Units(Units.PIXELS)
	@Range(min = 0, max = 100)
	default int bottomPadding()
	{
		return 4;
	}

	@ConfigItem(
		keyName = "lineSpacing",
		name = "Line Spacing",
		description = "Pixels between one message and the next. 0 is the tightest stack the "
			+ "font allows; negative values pull the lines closer still, to match the "
			+ "chatbox's own spacing.",
		position = 29,
		section = displaySection
	)
	@Units(Units.PIXELS)
	@Range(min = -5, max = 20)
	default int lineSpacing()
	{
		return 1;
	}

	@ConfigItem(
		keyName = "wrapIndent",
		name = "Wrap Indent",
		description = "How far a wrapped continuation line sits in from the line it continues. "
			+ "Set to 0 to line wrapped text up with the rest, as the chatbox does. Only applies "
			+ "when 'Wrap Long Messages' is on.",
		position = 30,
		section = displaySection
	)
	@Units(Units.PIXELS)
	@Range(min = 0, max = 40)
	default int wrapIndent()
	{
		return 12;
	}

	@ConfigItem(
		keyName = "anchoredOverlay",
		name = "Anchored / Draggable Overlay",
		description = "Position the overlay with RuneLite's overlay system so it can be dragged "
			+ "and snapped to an anchor, and other overlays stack around it instead of on top. "
			+ "When off the overlay positions itself above the chatbox.",
		position = 26,
		section = displaySection
	)
	default boolean anchoredOverlay()
	{
		return false;
	}

	@ConfigItem(
		keyName = "newestFirst",
		name = "Newest Message First",
		description = "Reverse the chat order so the newest message is at the top and older ones "
			+ "sit below it. Useful with the anchored overlay, where the newest message then "
			+ "stays on the box's fixed top edge instead of growing off the bottom of the screen.",
		position = 27,
		section = displaySection
	)
	default boolean newestFirst()
	{
		return false;
	}

	@ConfigItem(
		keyName = "wrapMessages",
		name = "Wrap Long Messages",
		description = "Continue long messages on an indented line instead of cutting them off "
			+ "at Max Message Width. Max Visible Messages then counts lines rather than messages.",
		position = 25,
		section = displaySection
	)
	default boolean wrapMessages()
	{
		return true;
	}

	@ConfigItem(
		keyName = "drawUnderInterfaces",
		name = "Draw Behind Interfaces",
		description = "Let interfaces such as the bank cover the overlay instead of the text "
			+ "being drawn on top of them",
		position = 24,
		section = displaySection
	)
	default boolean drawUnderInterfaces()
	{
		return true;
	}

	@ConfigItem(
		keyName = "colorizeUsernames",
		name = "Colorize Usernames",
		description = "Show player names in a separate color from the message text",
		position = 14,
		section = displaySection
	)
	default boolean colorizeUsernames()
	{
		return true;
	}

	@ConfigItem(
		keyName = "usernameColor",
		name = "Username Color",
		description = "Color used for player names when 'Colorize Usernames' is on",
		position = 15,
		section = displaySection
	)
	default Color usernameColor()
	{
		return Color.WHITE;
	}

	@ConfigItem(
		keyName = "colorizeNpcNames",
		name = "Colorize NPC Names",
		description = "Show NPC names in a separate color from their dialogue text",
		position = 16,
		section = displaySection
	)
	default boolean colorizeNpcNames()
	{
		return true;
	}

	@ConfigItem(
		keyName = "npcNameColor",
		name = "NPC Name Color",
		description = "Color used for NPC names when 'Colorize NPC Names' is on",
		position = 17,
		section = displaySection
	)
	default Color npcNameColor()
	{
		return new Color(255, 220, 80);
	}

	@ConfigItem(
		keyName = "showChatIcons",
		name = "Show Chat Icons",
		description = "Draw inline chat icons instead of dropping them: emoji, clan and friends "
			+ "chat rank badges, ironman icons and mod crowns",
		position = 18,
		section = displaySection
	)
	default boolean showChatIcons()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showChannelName",
		name = "Show Channel Name",
		description = "Prefix clan and friends chat with the channel name in brackets, e.g. \"[Valence] Bob: hi\"",
		position = 19,
		section = displaySection
	)
	default boolean showChannelName()
	{
		return false;
	}

	@ConfigItem(
		keyName = "preserveInlineColors",
		name = "Preserve In-Game Colors",
		description = "Show messages with their original in-game colors (e.g. prayer warnings, PVM notifications). When off, all messages use per-type colors.",
		position = 20,
		section = displaySection
	)
	default boolean preserveInlineColors()
	{
		return true;
	}

	// ── Custom Colors ──────────────────────────────────────

	@ConfigSection(
		name = "Custom Colors",
		description = "Per-type message colors (turn off 'Use Built-In Colors' to apply them)",
		position = 15,
		closedByDefault = true
	)
	String customColorsSection = "customColors";

	/**
	 * The switch that decides whether the pickers below are consulted at all.
	 *
	 * <p>It used to sit in the Display section, two headings away from the twelve colour
	 * pickers it governs, which made the pickers look broken: changing one did nothing and
	 * nothing on screen said why (#41). It lives here now, directly above them.
	 *
	 * <p>The keyName is deliberately unchanged — it is what the setting is stored under, so
	 * renaming it would silently reset the choice for everyone who has already made one.
	 */
	@ConfigItem(
		keyName = "useOriginalColors",
		name = "Use Built-In Colors",
		description = "On: every message type uses its built-in color and the pickers below are "
			+ "ignored. Turn this off to use your own colors.",
		position = 15,
		section = customColorsSection
	)
	default boolean useOriginalColors()
	{
		return true;
	}

	@ConfigItem(
		keyName = "gameMessageColor",
		name = "Game Messages",
		description = "Loot drops, kill counts, system messages",
		position = 16,
		section = customColorsSection
	)
	default Color gameMessageColor()
	{
		return new Color(100, 200, 255);
	}

	@ConfigItem(
		keyName = "notificationColor",
		name = "Notifications",
		description = "Login/logout, friend notifications",
		position = 17,
		section = customColorsSection
	)
	default Color notificationColor()
	{
		return new Color(255, 255, 100);
	}

	@ConfigItem(
		keyName = "publicChatColor",
		name = "Public Chat",
		description = "Public chat messages from other players",
		position = 18,
		section = customColorsSection
	)
	default Color publicChatColor()
	{
		return Color.WHITE;
	}

	@ConfigItem(
		keyName = "privateChatColor",
		name = "Private Messages",
		description = "Incoming and outgoing private messages",
		position = 19,
		section = customColorsSection
	)
	default Color privateChatColor()
	{
		return new Color(100, 255, 200);
	}

	@ConfigItem(
		keyName = "clanChatColor",
		name = "Clan Chat",
		description = "Clan chat messages",
		position = 20,
		section = customColorsSection
	)
	default Color clanChatColor()
	{
		return new Color(255, 130, 130);
	}

	@ConfigItem(
			keyName = "gimChatColor",
			name = "GIM Chat",
			description = "GIM chat messages",
			position = 21,
			section = customColorsSection
	)
	default Color gimChatColor()
	{
		return new Color(127, 0, 0);
	}

	@ConfigItem(
			keyName = "guestChatColor",
			name = "Guest Clan Chat",
			description = "Guest clan chat messages",
			position = 22,
			section = customColorsSection
	)
	default Color guestChatColor()
	{
		return new Color(0, 211, 0);
	}

	@ConfigItem(
		keyName = "friendsChatColor",
		name = "Friends Chat",
		description = "Friends chat messages",
		position = 23,
		section = customColorsSection
	)
	default Color friendsChatColor()
	{
		return new Color(255, 160, 100);
	}

	@ConfigItem(
		keyName = "tradeColor",
		name = "Trade Messages",
		description = "Trade-related messages",
		position = 24,
		section = customColorsSection
	)
	default Color tradeColor()
	{
		return new Color(220, 150, 255);
	}

	@ConfigItem(
		keyName = "broadcastColor",
		name = "Broadcast Messages",
		description = "Broadcast messages",
		position = 25,
		section = customColorsSection
	)
	default Color broadcastColor()
	{
		return new Color(255, 215, 0);
	}

	@ConfigItem(
		keyName = "examineColor",
		name = "Examine Messages",
		description = "Item/NPC/object examine text",
		position = 26,
		section = customColorsSection
	)
	default Color examineColor()
	{
		return new Color(150, 255, 150);
	}

	@ConfigItem(
		keyName = "npcDialogueColor",
		name = "NPC Dialogue",
		description = "NPC dialogue message text",
		position = 27,
		section = customColorsSection
	)
	default Color npcDialogueColor()
	{
		return new Color(255, 220, 80);
	}

	// ── Behavior ────────────────────────────────────────────

	@ConfigSection(
		name = "Behavior",
		description = "When the overlay is shown",
		position = 30
	)
	String behaviorSection = "behavior";

	@ConfigItem(
		keyName = "onlyWhenCollapsed",
		name = "Only When Chatbox Hidden",
		description = "Only show fading messages when the chatbox is hidden/collapsed",
		position = 31,
		section = behaviorSection
	)
	default boolean onlyWhenHidden()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showTypingInput",
		name = "Show Typing Input",
		description = "Show your typed text as an overlay when the chatbox is collapsed",
		position = 32,
		section = behaviorSection
	)
	default boolean showTypingInput()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showOwnName",
		name = "Show Your Name",
		description = "Put your character name, and your account type icon, in front of what you "
			+ "are typing, the way the chatbox does. Replaces the blinking caret.",
		position = 33,
		section = behaviorSection
	)
	default boolean showOwnName()
	{
		return false;
	}

	@ConfigItem(
		keyName = "respectChatFilter",
		name = "Respect Chat Filter Plugin",
		description = "Hide messages from the overlay that were blocked by RuneLite's Chat Filter plugin. "
			+ "This relies on that plugin reporting a block while the chatbox is being redrawn, which "
			+ "does not always happen when the chatbox is collapsed — use the Message Filter section "
			+ "below for filtering that does not depend on it.",
		position = 34,
		section = behaviorSection
	)
	default boolean respectChatFilter()
	{
		return true;
	}

	@ConfigItem(
		keyName = "ignoredMessages",
		name = "Ignored Messages",
		description = "Comma-separated text fragments. Any message containing one of these will not fade in. "
			+ "Matching ignores colour tags and is case-insensitive.",
		position = 35,
		section = behaviorSection
	)
	default String ignoredMessages()
	{
		return "";
	}

	@ConfigItem(
		keyName = "ignoredRegex",
		name = "Ignored Regex",
		description = "One regular expression per line. Any message matching one will not fade in. "
			+ "Use this instead of Ignored Messages when the text contains a comma.",
		position = 36,
		section = behaviorSection
	)
	default String ignoredRegex()
	{
		return "";
	}

	@ConfigItem(
		keyName = "showPmDirection",
		name = "Show PM Direction",
		description = "Prefix private messages with From/To, matching the in-game chatbox, "
			+ "so incoming and outgoing messages can be told apart",
		position = 37,
		section = behaviorSection
	)
	default boolean showPmDirection()
	{
		return true;
	}

	@ConfigItem(
		keyName = "colorTypingByChannel",
		name = "Color Typing By Channel",
		description = "Colour the typing line by the channel the message will be sent to, so a "
			+ "clan message looks like clan chat before you send it. Uses the same colours the "
			+ "overlay already uses for each channel.",
		position = 38,
		section = behaviorSection
	)
	default boolean colorTypingByChannel()
	{
		return true;
	}

	@ConfigItem(
		keyName = "collapseGameMessages",
		name = "Collapse Duplicate Game Messages",
		description = "Show a repeated game message once with a \"(3)\" counter instead of a new "
			+ "line each time it fires",
		position = 39,
		section = behaviorSection
	)
	default boolean collapseGameMessages()
	{
		return false;
	}

	@ConfigItem(
		keyName = "collapsePlayerMessages",
		name = "Collapse Duplicate Player Messages",
		description = "Show a player repeating themselves once with a \"(3)\" counter instead of a "
			+ "new line each time",
		position = 40,
		section = behaviorSection
	)
	default boolean collapsePlayerMessages()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideWhenDialogOpen",
		name = "Hide During Dialogue",
		description = "Hide the overlay while something is using the chat area — NPC and quest "
			+ "dialogue, a 'how many?' prompt, the fairy ring or spellbook search. The overlay "
			+ "otherwise draws over them, since from its point of view the chatbox is away.",
		position = 41,
		section = behaviorSection
	)
	default boolean hideWhenDialogOpen()
	{
		return false;
	}

	// ── Message Filter ──────────────────────────────────────

	@ConfigSection(
		name = "Private Messages",
		description = "Give private messages their own section of the overlay, so they can stand "
			+ "in for the game's split private chat",
		position = 32,
		closedByDefault = true
	)
	String privateMessagesSection = "privateMessages";

	@ConfigItem(
		keyName = "splitPrivateMessages",
		name = "Separate Private Messages",
		description = "Show private messages in their own section instead of mixed in with "
			+ "other chat. Turn off the game's 'Split friends private chat' setting to have "
			+ "this section take its place.",
		position = 0,
		section = privateMessagesSection
	)
	default boolean splitPrivateMessages()
	{
		return false;
	}

	@ConfigItem(
		keyName = "privateMessageLimit",
		name = "Max Private Messages",
		description = "How many private messages the section shows at once. A new message "
			+ "pushes out the oldest. 0 hides private messages altogether.",
		position = 1,
		section = privateMessagesSection
	)
	@Range(min = 0, max = 8)
	default int privateMessageLimit()
	{
		return 5;
	}

	@ConfigItem(
		keyName = "keepPrivateMessages",
		name = "Keep Until Cleared",
		description = "Private messages stay on screen until a newer one pushes them out or "
			+ "you use 'Clear history' on the Private or All chat tab. Off, they fade like "
			+ "everything else.",
		position = 2,
		section = privateMessagesSection
	)
	default boolean keepPrivateMessages()
	{
		return true;
	}

	@ConfigItem(
		keyName = "privateMessagePosition",
		name = "Section Position",
		description = "Whether private messages sit above or below the other messages",
		position = 3,
		section = privateMessagesSection
	)
	default PrivateMessagePosition privateMessagePosition()
	{
		return PrivateMessagePosition.ABOVE;
	}

	@ConfigSection(
		name = "Message Filter",
		description = "Built-in word, pattern and name filtering — does not need the Chat Filter plugin",
		position = 35,
		closedByDefault = true
	)
	String messageFilterSection = "messageFilter";

	@ConfigItem(
		keyName = "filteredWords",
		name = "Filtered Words",
		description = "Comma-separated words to filter. Matched anywhere in the message, "
			+ "case-insensitively, ignoring colour tags.",
		position = 70,
		section = messageFilterSection
	)
	default String filteredWords()
	{
		return "";
	}

	@ConfigItem(
		keyName = "filteredRegex",
		name = "Filtered Regex",
		description = "One regular expression per line, matched against the message. "
			+ "Use this instead of Filtered Words when the text contains a comma.",
		position = 71,
		section = messageFilterSection
	)
	default String filteredRegex()
	{
		return "";
	}

	@ConfigItem(
		keyName = "filteredNames",
		name = "Filtered Names",
		description = "One regular expression per line, matched against the sender's name. "
			+ "Everything these players say is filtered.",
		position = 72,
		section = messageFilterSection
	)
	default String filteredNames()
	{
		return "";
	}

	@ConfigItem(
		keyName = "filterType",
		name = "Filter Type",
		description = "What to do with a filtered message: star out the matched words, replace the "
			+ "whole message, or hide it from the overlay entirely",
		position = 73,
		section = messageFilterSection
	)
	default MessageFilterType filterType()
	{
		return MessageFilterType.CENSOR_WORDS;
	}

	@ConfigItem(
		keyName = "filterGameChat",
		name = "Filter Game Chat",
		description = "Also filter game messages, examine text and clan broadcasts, not just what players say",
		position = 74,
		section = messageFilterSection
	)
	default boolean filterGameChat()
	{
		return false;
	}

	@ConfigItem(
		keyName = "filterFriends",
		name = "Filter Friends",
		description = "Apply the filter to your friends as well",
		position = 75,
		section = messageFilterSection
	)
	default boolean filterFriends()
	{
		return false;
	}

	@ConfigItem(
		keyName = "filterFriendsChat",
		name = "Filter Friends Chat Members",
		description = "Apply the filter to members of your friends chat as well",
		position = 76,
		section = messageFilterSection
	)
	default boolean filterFriendsChat()
	{
		return false;
	}

	@ConfigItem(
		keyName = "filterClanChat",
		name = "Filter Clan Members",
		description = "Apply the filter to members of your clan as well",
		position = 77,
		section = messageFilterSection
	)
	default boolean filterClanChat()
	{
		return false;
	}

	@ConfigItem(
		keyName = "filterOverheadText",
		name = "Filter Overhead Text",
		description = "Also censor the text that floats above a player's head, not just the chat "
			+ "line. This changes what is drawn in the game world rather than only in the overlay.",
		position = 79,
		section = messageFilterSection
	)
	default boolean filterOverheadText()
	{
		return true;
	}

	@ConfigItem(
		keyName = "filterStripAccents",
		name = "Strip Accents",
		description = "Match accented characters as their plain equivalent, so a filter for \"cabbage\" "
			+ "also catches \"cábbage\"",
		position = 78,
		section = messageFilterSection
	)
	default boolean filterStripAccents()
	{
		return false;
	}

	// ── Message Allowlist ───────────────────────────────────

	@ConfigSection(
		name = "Message Allowlist",
		description = "Show only the messages you are watching for — the inverse of Message Filter",
		position = 36,
		closedByDefault = true
	)
	String messageAllowlistSection = "messageAllowlist";

	@ConfigItem(
		keyName = "allowOnlyMatching",
		name = "Only Show Matching",
		description = "Hide every message that does not match one of the entries below. Nothing is "
			+ "exempt — game messages, your clan and your own chat all have to match — so leave "
			+ "this off unless you are watching for something specific. Affects this overlay only; "
			+ "the real chatbox still shows everything.",
		position = 80,
		section = messageAllowlistSection
	)
	default boolean allowOnlyMatching()
	{
		return false;
	}

	@ConfigItem(
		keyName = "watchedDuration",
		name = "Watched Message Duration",
		description = "How long a message that matches one of the entries below stays at full "
			+ "opacity, instead of the usual Display Duration. Leave at 0 to give watched "
			+ "messages no special treatment. Applies whether or not 'Only Show Matching' is on.",
		position = 84,
		section = messageAllowlistSection
	)
	@Units(Units.SECONDS)
	@Range(min = 0, max = 600)
	default int watchedDuration()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "highlightWatchedWords",
		name = "Colour Watched Words",
		description = "Colour the words and patterns below where they appear in a message, so a "
			+ "match stands out without having to read the whole line. Does not override a "
			+ "colour the game chose.",
		position = 85,
		section = messageAllowlistSection
	)
	default boolean highlightWatchedWords()
	{
		return true;
	}

	@ConfigItem(
		keyName = "watchedWordColor",
		name = "Watched Word Colour",
		description = "Colour used for the matched part of a watched message",
		position = 86,
		section = messageAllowlistSection
	)
	default Color watchedWordColor()
	{
		return new Color(255, 105, 180);
	}

	@ConfigItem(
		keyName = "allowedWords",
		name = "Watched Words",
		description = "Comma-separated words to watch for. Matched anywhere in the message, "
			+ "case-insensitively, ignoring colour tags.",
		position = 81,
		section = messageAllowlistSection
	)
	default String allowedWords()
	{
		return "";
	}

	@ConfigItem(
		keyName = "allowedRegex",
		name = "Watched Regex",
		description = "One regular expression per line, matched against the message. "
			+ "Use this instead of Watched Words when the text contains a comma.",
		position = 82,
		section = messageAllowlistSection
	)
	default String allowedRegex()
	{
		return "";
	}

	@ConfigItem(
		keyName = "allowedNames",
		name = "Watched Names",
		description = "One regular expression per line, matched against the sender's name. "
			+ "Everything these players say is kept.",
		position = 83,
		section = messageAllowlistSection
	)
	default String allowedNames()
	{
		return "";
	}

	// ── Message Types ───────────────────────────────────────

	@ConfigSection(
		name = "Message Types",
		description = "Which types of chat messages to display",
		position = 40,
		closedByDefault = true
	)
	String messageTypesSection = "messageTypes";

	@ConfigItem(
		keyName = "showGameMessages",
		name = "Game Messages",
		description = "Loot drops, kill counts, system messages, etc.",
		position = 31,
		section = messageTypesSection
	)
	default boolean showGameMessages()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showPublicChat",
		name = "Public Chat",
		description = "Public chat messages from other players",
		position = 32,
		section = messageTypesSection
	)
	default boolean showPublicChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showPrivateChat",
		name = "Private Messages",
		description = "Incoming and outgoing private messages",
		position = 33,
		section = messageTypesSection
	)
	default boolean showPrivateChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showClanChat",
		name = "Clan Chat",
		description = "Clan chat messages",
		position = 34,
		section = messageTypesSection
	)
	default boolean showClanChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showGIMChat",
		name = "GIM Chat",
		description = "Group Ironman chat messages",
		position = 35,
		section = messageTypesSection
	)
	default boolean showGIMChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showGuestClanChat",
		name = "Guest Clan Chat",
		description = "Guest clan chat messages",
		position = 36,
		section = messageTypesSection
	)
	default boolean showGuestClanChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showFriendsChat",
		name = "Friends Chat",
		description = "Friends chat messages",
		position = 37,
		section = messageTypesSection
	)
	default boolean showFriendsChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showTradeMessages",
		name = "Trade Messages",
		description = "Trade-related messages",
		position = 38,
		section = messageTypesSection
	)
	default boolean showTradeMessages()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showExamineMessages",
		name = "Examine Messages",
		description = "Item/NPC/object examine text",
		position = 39,
		section = messageTypesSection
	)
	default boolean showExamineMessages()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showBroadcasts",
		name = "Broadcast Messages",
		description = "Broadcast messages",
		position = 40,
		section = messageTypesSection
	)
	default boolean showBroadcasts()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showNpcDialogue",
		name = "NPC Dialogue",
		description = "Messages from NPC dialogue boxes",
		position = 41,
		section = messageTypesSection
	)
	default boolean showNpcDialogue()
	{
		return true;
	}

	// ── Item Highlighting ──────────────────────────────────

	@ConfigSection(
		name = "Item Highlighting",
		description = "Colour item names and drop values inside messages",
		position = 45,
		closedByDefault = true
	)
	String itemHighlightSection = "itemHighlight";

	@ConfigItem(
		keyName = "highlightLootValue",
		name = "Colour Loot Drops By Value",
		description = "Colour the item and value in clan drop broadcasts using the value tiers below. "
			+ "Never overrides a colour the game already applied.",
		position = 46,
		section = itemHighlightSection
	)
	default boolean highlightLootValue()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightCollectionLog",
		name = "Highlight Collection Log Items",
		description = "Colour the item name in clan collection log broadcasts. These carry no "
			+ "value, so they use their own colour rather than a value tier.",
		position = 55,
		section = itemHighlightSection
	)
	default boolean highlightCollectionLog()
	{
		return true;
	}

	@ConfigItem(
		keyName = "collectionLogColor",
		name = "Collection Log Item",
		description = "Colour for item names in collection log broadcasts",
		position = 56,
		section = itemHighlightSection
	)
	default Color collectionLogColor()
	{
		return Color.decode("#FFD700");
	}

	@ConfigItem(
		keyName = "lowValueColor",
		name = "Low Value",
		description = "Colour for drops worth at least the low value threshold",
		position = 47,
		section = itemHighlightSection
	)
	default Color lowValueColor()
	{
		return Color.decode("#66B2FF");
	}

	@ConfigItem(
		keyName = "lowValuePrice",
		name = "Low Value Threshold",
		description = "Drops worth less than this are not coloured. Note that clans also apply "
			+ "their own broadcast minimum, so low-value drops may never be announced at all.",
		position = 48,
		section = itemHighlightSection
	)
	default int lowValuePrice()
	{
		return 20000;
	}

	@ConfigItem(
		keyName = "mediumValueColor",
		name = "Medium Value",
		description = "Colour for drops worth at least the medium value threshold",
		position = 49,
		section = itemHighlightSection
	)
	default Color mediumValueColor()
	{
		return Color.decode("#99FF99");
	}

	@ConfigItem(
		keyName = "mediumValuePrice",
		name = "Medium Value Threshold",
		description = "Value at which drops use the medium colour",
		position = 50,
		section = itemHighlightSection
	)
	default int mediumValuePrice()
	{
		return 500000;
	}

	@ConfigItem(
		keyName = "highValueColor",
		name = "High Value",
		description = "Colour for drops worth at least the high value threshold",
		position = 51,
		section = itemHighlightSection
	)
	default Color highValueColor()
	{
		return Color.decode("#FF9600");
	}

	@ConfigItem(
		keyName = "highValuePrice",
		name = "High Value Threshold",
		description = "Value at which drops use the high colour",
		position = 52,
		section = itemHighlightSection
	)
	default int highValuePrice()
	{
		return 5000000;
	}

	@ConfigItem(
		keyName = "insaneValueColor",
		name = "Insane Value",
		description = "Colour for drops worth at least the insane value threshold",
		position = 53,
		section = itemHighlightSection
	)
	default Color insaneValueColor()
	{
		return Color.decode("#FF66B2");
	}

	@ConfigItem(
		keyName = "insaneValuePrice",
		name = "Insane Value Threshold",
		description = "Value at which drops use the insane colour",
		position = 54,
		section = itemHighlightSection
	)
	default int insaneValuePrice()
	{
		return 50000000;
	}

	// ── Fixed Mode ─────────────────────────────────────────

	@ConfigSection(
		name = "Fixed Mode",
		description = "Hide the chatbox in fixed mode and expand the game view",
		position = 60,
		closedByDefault = true
	)
	String fixedModeSection = "fixedMode";

	@ConfigItem(
		keyName = "fixedModeHideChat",
		name = "Hide Chatbox (Fixed Mode)",
		description = "Hide the chatbox in fixed mode and expand the viewport. Click a chat tab to toggle visibility.",
		position = 51,
		section = fixedModeSection
	)
	default boolean fixedModeHideChat()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideChatHotkey",
		name = "Hide Chat Hotkey",
		description = "Hotkey to hide the chatbox when it is visible in fixed mode",
		position = 52,
		section = fixedModeSection
	)
	default Keybind hideChatHotkey()
	{
		return new Keybind(KeyEvent.VK_ESCAPE, 0);
	}

	@ConfigItem(
		keyName = "shrinkViewportWithChatbox",
		name = "Shrink View With Chatbox",
		description = "Put the game view back to its normal height whenever the chatbox is "
			+ "showing, so the chatbox sits below it instead of covering the bottom of it.",
		position = 53,
		section = fixedModeSection
	)
	default boolean shrinkViewportWithChatbox()
	{
		return false;
	}

}
