package com.chatfade;

/** Where the private message section sits relative to the rest of the overlay. */
public enum PrivateMessagePosition
{
	ABOVE("Above other messages"),
	BELOW("Below other messages");

	private final String name;

	PrivateMessagePosition(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
