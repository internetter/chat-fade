package com.chatfade;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * The guard around every event handler and the overlay's render (#40).
 *
 * <p>The property that matters is the last test here: work that faults must not stop the work
 * that comes after it. Unguarded, one bad message meant no message was ever added again, so the
 * overlay sat empty for the rest of the session while the client around it carried on.
 */
public class FaultGuardTest
{
	@Test
	public void runExecutesTheBody()
	{
		final List<String> ran = new ArrayList<>();
		new FaultGuard().run("site", () -> ran.add("yes"));
		assertEquals(1, ran.size());
	}

	@Test
	public void runSwallowsAThrownException()
	{
		new FaultGuard().run("site", () -> {
			throw new IllegalStateException("boom");
		});
		// Reaching here is the assertion: nothing propagated to RuneLite's event bus.
	}

	@Test
	public void callReturnsTheBodysValue()
	{
		assertEquals("drawn", new FaultGuard().call("render", () -> "drawn", "fallback"));
	}

	@Test
	public void callReturnsTheFallbackWhenTheBodyThrows()
	{
		final FaultGuard faults = new FaultGuard();
		assertNull(faults.call("render", () -> {
			throw new NullPointerException("half-drawn");
		}, null));
	}

	@Test
	public void aFaultDoesNotStopTheWorkThatFollowsIt()
	{
		final FaultGuard faults = new FaultGuard();
		final List<String> delivered = new ArrayList<>();

		faults.run("onChatMessage", () -> {
			throw new IllegalArgumentException("a message we parse badly");
		});
		faults.run("onChatMessage", () -> delivered.add("the next message"));

		assertEquals(1, delivered.size());
		assertEquals(1, faults.faultCount("onChatMessage"));
	}

	@Test
	public void faultsAreCountedPerSite()
	{
		final FaultGuard faults = new FaultGuard();
		faults.run("onChatMessage", () -> {
			throw new IllegalStateException();
		});

		assertEquals(1, faults.faultCount("onChatMessage"));
		assertEquals(0, faults.faultCount("render"));
	}

	@Test
	public void theLogFallsSilentOnceTheLimitIsReached()
	{
		// render faults repeat about fifty times a second, so the budget is what keeps the
		// first stack trace — the only one worth reading — findable in the log.
		assertTrue(FaultGuard.shouldLog(0));
		assertTrue(FaultGuard.shouldLog(FaultGuard.LOG_LIMIT - 1));
		assertFalse(FaultGuard.shouldLog(FaultGuard.LOG_LIMIT));
		assertFalse(FaultGuard.shouldLog(FaultGuard.LOG_LIMIT + 1_000));
	}

	@Test
	public void onlyTheLastPermittedEntryAnnouncesTheSilence()
	{
		assertFalse(FaultGuard.isFinalLog(0));
		assertTrue(FaultGuard.isFinalLog(FaultGuard.LOG_LIMIT - 1));
		assertFalse(FaultGuard.isFinalLog(FaultGuard.LOG_LIMIT));
	}

	@Test
	public void restartingClearsTheFaultBudget()
	{
		final FaultGuard faults = new FaultGuard();
		for (int i = 0; i < FaultGuard.LOG_LIMIT + 2; i++)
		{
			faults.run("render", () -> {
				throw new IllegalStateException();
			});
		}
		assertEquals(FaultGuard.LOG_LIMIT + 2, faults.faultCount("render"));

		faults.reset();

		assertEquals(0, faults.faultCount("render"));
	}

	@Test
	public void anErrorWeDoNotHandleStillPropagates()
	{
		// Swallowing these would hide a client that is genuinely out of resources behind an
		// overlay that merely looks idle.
		try
		{
			new FaultGuard().run("site", () -> {
				throw new OutOfMemoryError("not ours to absorb");
			});
			fail("OutOfMemoryError should not be swallowed");
		}
		catch (OutOfMemoryError expected)
		{
			assertEquals("not ours to absorb", expected.getMessage());
		}
	}
}
