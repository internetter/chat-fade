package com.chatfade;

import net.runelite.api.IconID;
import net.runelite.api.vars.AccountType;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Showing your own name, and your account-type badge, in front of what you are typing (#45).
 *
 * <p>Both halves are kept out of the client so they can be tested: the badge is a mapping from
 * {@link AccountType} to an {@link IconID}, and the prefix is a pure string decision.
 */
public class OwnNameTest
{
	@Test
	public void eachIronmanTypeGetsItsOwnBadge()
	{
		assertEquals(IconID.IRONMAN, ChatFadePlugin.accountIcon(AccountType.IRONMAN));
		assertEquals(IconID.ULTIMATE_IRONMAN,
			ChatFadePlugin.accountIcon(AccountType.ULTIMATE_IRONMAN));
		assertEquals(IconID.HARDCORE_IRONMAN,
			ChatFadePlugin.accountIcon(AccountType.HARDCORE_IRONMAN));
		assertEquals(IconID.GROUP_IRONMAN, ChatFadePlugin.accountIcon(AccountType.GROUP_IRONMAN));
		assertEquals(IconID.HARDCORE_GROUP_IRONMAN,
			ChatFadePlugin.accountIcon(AccountType.HARDCORE_GROUP_IRONMAN));
	}

	@Test
	public void aNormalAccountHasNoBadge()
	{
		assertNull(ChatFadePlugin.accountIcon(AccountType.NORMAL));
	}

	@Test
	public void noAccountTypeYetMeansNoBadge()
	{
		// Before login the client has no account type to report.
		assertNull(ChatFadePlugin.accountIcon(null));
	}

	@Test
	public void everyAccountTypeIsAccountedFor()
	{
		// A new account type added upstream should fall through to no badge rather than
		// throwing in the render path.
		for (AccountType type : AccountType.values())
		{
			ChatFadePlugin.accountIcon(type);
		}
	}

	@Test
	public void theNameIsFollowedByTheChatboxSeparator()
	{
		assertEquals("Danky: ", ChatFadePlugin.ownNamePrefix("Danky"));
	}

	@Test
	public void aNameWithASpaceIsKeptAsItIs()
	{
		// Display names can contain spaces; the game sends them with a non-breaking space,
		// which is dealt with elsewhere and must not be mangled here.
		assertEquals("Lynx Titan: ", ChatFadePlugin.ownNamePrefix("Lynx Titan"));
	}

	@Test
	public void noNameMeansNothingIsDrawn()
	{
		// At the login screen there is no local player, so the caret stays instead.
		assertNull(ChatFadePlugin.ownNamePrefix(null));
		assertNull(ChatFadePlugin.ownNamePrefix(""));
	}
}
