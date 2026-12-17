package com.chatfade;

import java.util.function.ToIntFunction;
import net.runelite.api.ChatMessageType;

/**
 * The user-facing groupings the config panel talks in, over the 33 {@link ChatMessageType}
 * values the game actually sends.
 *
 * <p>Timers are keyed off this rather than off a fresh switch of their own. There are already
 * two hand-written switches mapping types into categories — one for visibility, one for colour
 * — and they do not quite agree: the colour switch gives login, friend and ignore notifications
 * a category of their own, while the visibility switch folds them into game messages and
 * private chat. That near-miss is exactly how the colour fallback bug got in (#41), where the
 * two switches disagreed about unlisted types and flipping a setting silently recoloured them.
 * A third copy would be a third chance to drift.
 *
 * <p>This mirrors the visibility switch, {@code isMessageTypeEnabled}, because "how long does it
 * stay" is the same axis as "do I see it at all" — including its fallback, where anything the
 * game sends that is not listed counts as a game message.
 */
enum MessageCategory
{
	GAME(ChatFadeConfig::gameMessagesTimer),
	PUBLIC(ChatFadeConfig::publicChatTimer),
	PRIVATE(ChatFadeConfig::privateChatTimer),
	CLAN(ChatFadeConfig::clanChatTimer),
	GIM(ChatFadeConfig::gimChatTimer),
	GUEST_CLAN(ChatFadeConfig::guestChatTimer),
	FRIENDS(ChatFadeConfig::friendsChatTimer),
	TRADE(ChatFadeConfig::tradeTimer),
	EXAMINE(ChatFadeConfig::examineTimer),
	BROADCAST(ChatFadeConfig::broadcastTimer),
	NPC_DIALOGUE(ChatFadeConfig::npcDialogueTimer);

	private final ToIntFunction<ChatFadeConfig> timer;

	MessageCategory(ToIntFunction<ChatFadeConfig> timer)
	{
		this.timer = timer;
	}

	/**
	 * How long this category holds at full opacity, or 0 to use the global Display Duration.
	 */
	int timerSeconds(ChatFadeConfig config)
	{
		return timer.applyAsInt(config);
	}

	/** @return the category a message type belongs to; never null */
	static MessageCategory of(ChatMessageType type)
	{
		if (type == null)
		{
			return GAME;
		}

		switch (type)
		{
			case PUBLICCHAT:
			case MODCHAT:
			case AUTOTYPER:
			case MODAUTOTYPER:
				return PUBLIC;

			case PRIVATECHAT:
			case MODPRIVATECHAT:
			case PRIVATECHATOUT:
			case LOGINLOGOUTNOTIFICATION:
				return PRIVATE;

			case CLAN_CHAT:
			case CLAN_MESSAGE:
				return CLAN;

			case CLAN_GIM_CHAT:
			case CLAN_GIM_MESSAGE:
				return GIM;

			case CLAN_GUEST_CHAT:
			case CLAN_GUEST_MESSAGE:
				return GUEST_CLAN;

			case FRIENDSCHAT:
			case FRIENDSCHATNOTIFICATION:
				return FRIENDS;

			case TRADE:
			case TRADE_SENT:
			case TRADEREQ:
				return TRADE;

			case ITEM_EXAMINE:
			case NPC_EXAMINE:
			case OBJECT_EXAMINE:
				return EXAMINE;

			case BROADCAST:
				return BROADCAST;

			case DIALOG:
			case MESBOX:
				return NPC_DIALOGUE;

			// Matches isMessageTypeEnabled: anything unlisted is a game message, which is where
			// GAMEMESSAGE, ENGINE, SPAM, WELCOME, CONSOLE and the notifications land.
			default:
				return GAME;
		}
	}
}
