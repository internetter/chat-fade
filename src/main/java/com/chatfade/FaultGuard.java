package com.chatfade;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;

/**
 * Runs event and render work so a fault inside it cannot take the rest of the plugin with it.
 *
 * <p>Every handler here used to run unguarded, which made a single bad message permanent: when
 * {@code onChatMessage} throws, nothing is added to the overlay ever again, so the plugin looks
 * dead while the client around it carries on. That is the shape of the long-standing report of
 * the overlay quitting partway through a session (#40), which nobody has been able to reproduce
 * on demand. Whether or not that is the cause, dropping one message beats losing the session.
 *
 * <p>Faults are logged per call site and then go quiet. A fault in {@code render} repeats about
 * fifty times a second, so logging every one would bury the first stack trace — the only part
 * worth reading — under megabytes of identical ones.
 */
@Slf4j
class FaultGuard
{
	/** Stack traces kept per call site before the site falls silent. */
	static final int LOG_LIMIT = 3;

	private final Map<String, AtomicInteger> logged = new ConcurrentHashMap<>();

	/** Runs {@code body}, swallowing and logging anything it throws. */
	void run(String site, Runnable body)
	{
		try
		{
			body.run();
		}
		catch (Exception | LinkageError | AssertionError e)
		{
			record(site, e);
		}
	}

	/**
	 * Runs {@code body}, returning {@code fallback} if it throws.
	 *
	 * @param fallback what the caller treats as "nothing to do" — a null Dimension for an
	 *     overlay, which draws nothing for that frame and tries again on the next one
	 */
	<T> T call(String site, Supplier<T> body, T fallback)
	{
		try
		{
			return body.get();
		}
		catch (Exception | LinkageError | AssertionError e)
		{
			record(site, e);
			return fallback;
		}
	}

	/**
	 * Whether a site that has already logged {@code alreadyLogged} traces should log another.
	 * Pure so the throttle can be tested without provoking a real fault.
	 */
	static boolean shouldLog(int alreadyLogged)
	{
		return alreadyLogged < LOG_LIMIT;
	}

	/** Whether this is the last trace a site logs, so the entry can say it is going quiet. */
	static boolean isFinalLog(int alreadyLogged)
	{
		return alreadyLogged == LOG_LIMIT - 1;
	}

	private void record(String site, Throwable e)
	{
		final int alreadyLogged = logged
			.computeIfAbsent(site, unused -> new AtomicInteger())
			.getAndIncrement();

		if (!shouldLog(alreadyLogged))
		{
			return;
		}

		if (isFinalLog(alreadyLogged))
		{
			log.error("Chat Fade: {} failed ({} of {}); further faults here will not be logged."
				+ " Toggle the plugin off and on to reset it.", site, alreadyLogged + 1,
				LOG_LIMIT, e);
		}
		else
		{
			log.error("Chat Fade: {} failed; the plugin kept running.", site, e);
		}
	}

	/** How many faults a site has recorded, for tests and for reading state in a debugger. */
	int faultCount(String site)
	{
		final AtomicInteger count = logged.get(site);
		return count == null ? 0 : count.get();
	}

	/** Forgets what has been logged, so a restarted plugin reports its faults afresh. */
	void reset()
	{
		logged.clear();
	}
}
