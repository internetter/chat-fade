package com.chatfade;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Whether the fixed-mode game view follows the chatbox (#51).
 *
 * <p>Fixed Mode Hide Chat pins the view at its expanded height for as long as it is switched
 * on, so toggling the chatbox back lays it over the bottom of the scene instead of below it.
 * This option gives the unmodified layout back while the chatbox is up.
 */
public class ViewportShrinkTest
{
	@Test
	public void theViewShrinksOnlyWhenAskedAndOnlyWithTheChatboxUp()
	{
		assertTrue(ChatFadePlugin.viewportShouldShrink(true, true));

		// Chatbox away: the whole point of the feature is the expanded view, so it stays.
		assertFalse(ChatFadePlugin.viewportShouldShrink(true, false));

		// Option off: the view stays expanded whatever the chatbox is doing, which is how the
		// plugin has always behaved.
		assertFalse(ChatFadePlugin.viewportShouldShrink(false, true));
		assertFalse(ChatFadePlugin.viewportShouldShrink(false, false));
	}

	@Test
	public void theOptionDefaultsOffSoUpgradesLookUnchanged()
	{
		assertFalse(new ChatFadeConfig() {}.shrinkViewportWithChatbox());
	}
}
