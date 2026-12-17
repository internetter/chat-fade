package com.chatfade;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.config.ChatColorConfig;
import net.runelite.client.ui.JagexColors;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;

public class ChatFadeOverlay extends Overlay
{
	private static final int PADDING_LEFT = 5;
	private static final int SHADOW_OFFSET = 1;
	private static final int ICON_SPACING = 2;

	/** The chatbox draws channel brackets in its plain text colour. */
	private static final Color CHANNEL_BRACKET_COLOR = Color.WHITE;

	private static final String ELLIPSIS = "...";

	// Placeholder shown in the chatbox input when Key Remapping's "Press Enter to Chat" is active.
	private static final String PRESS_ENTER_TO_CHAT = "Press Enter to Chat...";

	private final Client client;
	private final ChatFadePlugin plugin;
	private final ChatFadeConfig config;
	private final ChatColorConfig chatColorConfig;

	// Sticky: once we observe the "Press Enter to Chat" prompt we remember the user has it enabled,
	// because the prompt text disappears the moment they press Enter and can't be re-detected.
	private boolean keyRemapping = false;

	@Inject
	public ChatFadeOverlay(Client client, ChatFadePlugin plugin, ChatFadeConfig config,
		ChatColorConfig chatColorConfig)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.chatColorConfig = chatColorConfig;

		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(OverlayPriority.HIGH);
	}

	/**
	 * Chooses whether interfaces cover the overlay.
	 *
	 * <p>UNDER_WIDGETS draws under every interface but still above the game scene, so chat
	 * stays visible while playing and the bank, Grand Exchange and similar simply cover it.
	 *
	 * <p>The overlay manager reads the layer only when an overlay is registered, so the
	 * plugin re-adds this overlay after calling it.
	 */
	void setDrawUnderInterfaces(boolean underInterfaces)
	{
		setLayer(underInterfaces ? OverlayLayer.UNDER_WIDGETS : OverlayLayer.ABOVE_WIDGETS);
	}

	/**
	 * Chooses between positioning ourselves above the chatbox and letting RuneLite place us.
	 *
	 * <p>A DYNAMIC overlay reports no bounds, which is why overlays anchored bottom-left end
	 * up drawn on top of the chat text. Giving it a real anchor means the overlay manager
	 * knows our size, stacks other overlays around us, and lets the box be dragged.
	 */
	void setAnchored(boolean anchored)
	{
		setPosition(anchored ? OverlayPosition.BOTTOM_LEFT : OverlayPosition.DYNAMIC);

		if (!anchored)
		{
			// A DYNAMIC overlay is still translated by its bounds location before render is
			// called, so bounds left behind by anchored mode would offset the absolute
			// coordinates this overlay draws at and push the text off screen.
			getBounds().setLocation(0, 0);
			getBounds().setSize(0, 0);
		}
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final Composite entryComposite = graphics.getComposite();
		final Dimension drawn = plugin.faults().call("render", () -> draw(graphics), null);

		// draw() puts this back itself on the way out, but a fault partway through can leave
		// the overlay's fade composite installed on a Graphics2D the rest of the client goes
		// on drawing with, tinting overlays that have nothing to do with us.
		graphics.setComposite(entryComposite);
		return drawn;
	}

	private Dimension draw(Graphics2D graphics)
	{
		boolean chatboxHidden = isChatboxAway();

		if (config.onlyWhenHidden() && !chatboxHidden)
		{
			return null;
		}

		plugin.pruneExpiredMessages();

		// Dialogue borrows the chat area while the chatbox itself is away, so by every test we
		// have the chatbox is hidden — and we draw straight over the quest text (#38, reported
		// by @ollieatkinson). Pruning first so messages still age out behind the dialogue
		// instead of piling up for the moment it closes.
		if (config.hideWhenDialogOpen() && plugin.isChatDialogOpen())
		{
			return null;
		}

		String typedText = getTypedText(chatboxHidden);
		List<FadingMessage> messages = plugin.getMessages();
		List<FadingMessage> privateMessages = config.splitPrivateMessages()
			? plugin.getPrivateMessages()
			: Collections.emptyList();

		// Your own name is a standing marker, not a reaction to typing, so it keeps the
		// overlay alive on its own — the chatbox shows your name whether or not you are
		// saying anything, and this option exists to mirror that (#45).
		if (messages.isEmpty() && privateMessages.isEmpty() && typedText == null && !chatInputEnabled()
			&& !config.showOwnName())
		{
			return null;
		}

		Font font = config.fontType().getFont();
		graphics.setFont(font);
		graphics.setRenderingHint(
			RenderingHints.KEY_TEXT_ANTIALIASING,
			RenderingHints.VALUE_TEXT_ANTIALIAS_ON
		);

		FontMetrics fm = graphics.getFontMetrics();
		int lineHeight = fm.getHeight();

		// Both gaps are the player's to set: aelikh asked for a tighter stack and no indent, to
		// read more like the chatbox it stands in for (#36).
		int lineSpacing = config.lineSpacing();

		boolean hasTypingLine = (keyRemapping && chatInputEnabled()) || typedText != null
			|| config.showOwnName();

		// Anchored mode hands positioning to RuneLite: the graphics context is already
		// translated to our box, so everything is drawn relative to (0, 0) and the size is
		// reported back. That is what lets other overlays stack around us instead of on top.
		boolean anchored = config.anchoredOverlay();

		int baseX = anchored ? 0 : PADDING_LEFT + config.xOffset();
		int maxWidth = config.maxMessageWidth();
		int indent = config.wrapMessages() ? config.wrapIndent() : 0;

		// Lay messages out newest-first so the budget keeps the most recent ones, then draw
		// oldest-first. The budget counts *lines*, so a message that wraps costs two slots.
		List<FadingMessage> visible = new ArrayList<>();
		List<List<List<ColorSpan>>> layouts = new ArrayList<>();
		int totalLines = 0;
		for (int i = messages.size() - 1; i >= 0; i--)
		{
			FadingMessage msg = messages.get(i);
			List<List<ColorSpan>> lines = layout(msg, fm, maxWidth, indent);
			if (!visible.isEmpty() && totalLines + lines.size() > config.maxMessages())
			{
				break;
			}
			visible.add(0, msg);
			layouts.add(0, lines);
			totalLines += lines.size();
		}

		// The private section is already capped by message count when messages arrive, so
		// every one of them is laid out; it does not compete with the feed for line budget.
		List<FadingMessage> pmVisible = new ArrayList<>();
		List<List<List<ColorSpan>>> pmLayouts = new ArrayList<>();
		for (FadingMessage msg : privateMessages)
		{
			List<List<ColorSpan>> lines = layout(msg, fm, maxWidth, indent);
			pmVisible.add(msg);
			pmLayouts.add(lines);
			totalLines += lines.size();
		}

		// Reversing after selection rather than during it keeps the flag purely cosmetic: the
		// same messages are kept either way, they are just stacked the other direction.
		boolean newestFirst = config.newestFirst();
		if (newestFirst)
		{
			Collections.reverse(visible);
			Collections.reverse(layouts);
			Collections.reverse(pmVisible);
			Collections.reverse(pmLayouts);
		}

		boolean pmAbove = config.privateMessagePosition() == PrivateMessagePosition.ABOVE;
		// Matched by identity: FadingMessage is a Lombok @Data class, so two messages that
		// happen to read the same would otherwise be confused for one another.
		Set<FadingMessage> pinned = Collections.newSetFromMap(new IdentityHashMap<>());
		if (config.keepPrivateMessages())
		{
			pinned.addAll(pmVisible);
		}
		visible = stackSections(visible, pmVisible, pmAbove);
		layouts = stackSections(layouts, pmLayouts, pmAbove);

		boolean showTyping = config.showTypingInput() && hasTypingLine;

		// In anchored mode the typing line trails the messages. Reversed, it is the newest thing
		// on screen, so it takes the fixed top edge and the messages start a line below it.
		boolean typingFirst = anchored && showTyping && newestFirst;

		int renderedLines = totalLines + (showTyping ? 1 : 0);
		int blockHeight = renderedLines * (lineHeight + lineSpacing);

		// Split private chat draws in the same band a bottom-anchored overlay sits in, and an
		// anchored overlay cannot reposition itself around them the way the normal path does.
		// So it grows instead: the extra height is empty space at the bottom of the box, and
		// because a BOTTOM_LEFT overlay keeps its bottom edge fixed, a taller box lifts the
		// text clear of the messages (#34, reported by @hydroxiide).
		int pmPush = 0;
		if (anchored && getPreferredLocation() == null)
		{
			pmPush = splitPmPush(getBounds().y + getBounds().height,
				getSplitPmTopY(client.getCanvasHeight()), config.bottomPadding());
		}

		// Anchored to a corner, RuneLite translates the graphics context using the height we
		// returned last frame, then calls us. On the frame a message arrives the block is
		// taller than that, so it would draw one frame too low and snap up on the next.
		// Shifting by the growth cancels it out. Dragged overlays keep a preferred location
		// and are positioned from that instead, so there is nothing to correct. (#31, @cerkie)
		//
		// The push counts as part of that height, so the same correction carries the overlay
		// up when private messages arrive and back down when they go.
		int heightDelta = 0;
		if (anchored && getPreferredLocation() == null)
		{
			heightDelta = blockHeight + pmPush - getBounds().height;
		}

		int baseY = anchored
			? fm.getAscent() - heightDelta
			: calculateBaseY(lineHeight, lineSpacing, totalLines) + config.yOffset();

		long now = System.currentTimeMillis();
		long fadeMs = config.fadeDuration() * 1000L;

		Composite originalComposite = graphics.getComposite();

		int y = baseY + (typingFirst ? lineHeight + lineSpacing : 0);
		for (int m = 0; m < visible.size(); m++)
		{
			FadingMessage msg = visible.get(m);
			List<List<ColorSpan>> lines = layouts.get(m);
			long elapsed = now - msg.getTimestamp();
			// Read per message: a watched one may hold at full opacity far longer.
			long displayMs = pinned.contains(msg) ? Long.MAX_VALUE : plugin.displayMsFor(msg);

			float alpha;
			if (elapsed < displayMs)
			{
				alpha = 1.0f;
			}
			else
			{
				long fadeElapsed = elapsed - displayMs;
				alpha = Math.max(0.0f, 1.0f - ((float) fadeElapsed / fadeMs));
			}

			if (alpha <= 0.0f)
			{
				y += lines.size() * (lineHeight + lineSpacing);
				continue;
			}

			graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			for (int l = 0; l < lines.size(); l++)
			{
				drawWrappedLine(graphics, fm, lines.get(l), baseX + (l == 0 ? 0 : indent), y, alpha);
				y += lineHeight + lineSpacing;
			}
		}

		// Render typing input line
		if (hasTypingLine && config.showTypingInput())
		{
			graphics.setComposite(originalComposite);

			int inputY = anchored
				? (typingFirst ? baseY : y)
				: calculateTypingInputY(lineHeight) + config.yOffset();

			// Your own name stands in for the caret when it is turned on: the chatbox shows
			// one or the other, never both, and the name already marks the line as yours.
			String ownName = config.showOwnName() ? plugin.ownName() : null;
			int prefixWidth;

			if (ownName != null)
			{
				int x = baseX;

				java.awt.image.BufferedImage accountIcon = plugin.ownAccountIcon();
				if (accountIcon != null)
				{
					int drawn = drawIcon(graphics, accountIcon, x, inputY, fm, Integer.MAX_VALUE);
					x += Math.max(0, drawn);
				}

				x += drawPart(graphics, fm, ownName, x, inputY, config.usernameColor(), 1.0f);
				prefixWidth = x - baseX;
			}
			else
			{
				prefixWidth = fm.stringWidth("> ");

				// Blinking caret
				boolean showCaret = System.currentTimeMillis() % 1000 < 500;
				if (showCaret)
				{
					graphics.setColor(Color.BLACK);
					graphics.drawString(">", baseX + SHADOW_OFFSET, inputY + SHADOW_OFFSET);
					graphics.setColor(Color.WHITE);
					graphics.drawString(">", baseX, inputY);
				}
			}

			int textX = baseX + prefixWidth;

			// Truncate message text if needed
			String raw = typedText != null ? typedText : "";
			int inputWidth = config.maxMessageWidth() - prefixWidth;
			String inputDisplay = fm.stringWidth(raw) > inputWidth ? truncate(raw, fm, inputWidth) : raw;

			// Shadow
			graphics.setColor(Color.BLACK);
			graphics.drawString(inputDisplay, textX + SHADOW_OFFSET, inputY + SHADOW_OFFSET);

			// Main text, in the colour of whichever channel this message is headed for. The
			// caret stays white so the line is still recognisable as the input prompt.
			graphics.setColor(plugin.typingLineColor());
			graphics.drawString(inputDisplay, textX, inputY);
		}

		graphics.setComposite(originalComposite);

		if (!anchored)
		{
			return null;
		}

		// Width is the widest line actually drawn, so the box hugs the text rather than
		// always reserving the configured maximum.
		int width = 0;
		for (int m = 0; m < layouts.size(); m++)
		{
			List<List<ColorSpan>> lines = layouts.get(m);
			for (int l = 0; l < lines.size(); l++)
			{
				int lineWidth = (l == 0 ? 0 : indent);
				for (ColorSpan piece : lines.get(l))
				{
					lineWidth += pieceWidth(piece, fm);
				}
				width = Math.max(width, lineWidth);
			}
		}

		if (showTyping)
		{
			width = Math.max(width, config.maxMessageWidth());
		}
		if (renderedLines == 0)
		{
			return null;
		}

		return new Dimension(width, blockHeight + pmPush);
	}

	/**
	 * Puts the private section and the main feed together in drawing order, top to bottom.
	 *
	 * @param pmAbove whether the private section goes above the feed rather than below it
	 */
	static <T> List<T> stackSections(List<T> feed, List<T> privateSection, boolean pmAbove)
	{
		List<T> stacked = new ArrayList<>(feed.size() + privateSection.size());
		stacked.addAll(pmAbove ? privateSection : feed);
		stacked.addAll(pmAbove ? feed : privateSection);
		return stacked;
	}

	/**
	 * How much taller a bottom-anchored overlay must be to clear the split private messages.
	 *
	 * <p>The box keeps its bottom edge, so every pixel of height added lifts the text by one.
	 * The answer is therefore however far the messages reach up past that bottom edge, plus
	 * the configured gap.
	 *
	 * <p>Stable frame to frame, which matters because the result feeds the overlay's own
	 * height: the bottom edge of a BOTTOM_LEFT overlay does not move when its height changes,
	 * so growing it does not change the answer and the push cannot run away with itself.
	 *
	 * @param boxBottom the bottom edge of the overlay, in screen coordinates
	 * @param splitPmTopY top of the highest split private message, or -1 when none are showing
	 */
	static int splitPmPush(int boxBottom, int splitPmTopY, int bottomPadding)
	{
		if (splitPmTopY <= 0)
		{
			return 0;
		}

		return Math.max(0, boxBottom - splitPmTopY + bottomPadding);
	}

	/**
	 * Lays a message out into the lines it will occupy.
	 *
	 * <p>With wrapping off this still returns a list, just always of one line, clipped with
	 * an ellipsis — so the caller never has to care which mode is active.
	 */
	private List<List<ColorSpan>> layout(FadingMessage msg, FontMetrics fm, int maxWidth, int indent)
	{
		List<ColorSpan> pieces = buildPieces(msg);
		List<List<ColorSpan>> lines = wrapPieces(pieces, fm, maxWidth, maxWidth - indent);

		if (config.wrapMessages() || lines.size() <= 1)
		{
			return lines;
		}

		List<ColorSpan> first = new ArrayList<>(lines.get(0));

		// Make room for the ellipsis by shortening from the end of the line, so the result
		// still fits the configured width rather than overflowing it by three characters.
		int ellipsisWidth = fm.stringWidth(ELLIPSIS);
		int used = 0;
		for (ColorSpan piece : first)
		{
			used += pieceWidth(piece, fm);
		}

		while (used + ellipsisWidth > maxWidth && !first.isEmpty())
		{
			int lastIndex = first.size() - 1;
			ColorSpan last = first.get(lastIndex);
			if (last.isIcon() || last.getText().isEmpty())
			{
				used -= pieceWidth(last, fm);
				first.remove(lastIndex);
				continue;
			}

			String shortened = last.getText().substring(0, last.getText().length() - 1);
			used -= fm.charWidth(last.getText().charAt(last.getText().length() - 1));
			if (shortened.isEmpty())
			{
				first.remove(lastIndex);
			}
			else
			{
				first.set(lastIndex, new ColorSpan(shortened, last.getColor()));
			}
		}

		first.add(new ColorSpan(ELLIPSIS, msg.getColor()));
		return java.util.Collections.singletonList(first);
	}

	/**
	 * Flattens a message into the ordered pieces that make up its visual line: channel,
	 * sender badges, sender name, then the body.
	 *
	 * <p>Everything downstream — wrapping, measuring and drawing — works on this one list, so
	 * the colour rules live here and nowhere else.
	 */
	private List<ColorSpan> buildPieces(FadingMessage msg)
	{
		List<ColorSpan> pieces = new ArrayList<>();

		// With in-game colours preserved the channel matches the chatbox: plain brackets
		// around a name in the channel-name colour. Otherwise it takes the type's colour.
		String channel = msg.getChannelName();
		if (channel != null)
		{
			if (config.preserveInlineColors())
			{
				pieces.add(new ColorSpan("[", CHANNEL_BRACKET_COLOR));
				pieces.add(new ColorSpan(channel, channelNameColor(msg.getType())));
				pieces.add(new ColorSpan("] ", CHANNEL_BRACKET_COLOR));
			}
			else
			{
				pieces.add(new ColorSpan("[" + channel + "] ", msg.getColor()));
			}
		}

		List<BufferedImage> icons = msg.getSenderIcons();
		if (icons != null)
		{
			for (BufferedImage icon : icons)
			{
				pieces.add(ColorSpan.icon(icon));
			}
		}

		String senderName = msg.getSenderName();
		if (senderName != null && ChatFadePlugin.showsSenderPrefix(msg.getType(), senderName,
			msg.getText()))
		{
			boolean isNpcMessage = ChatFadePlugin.isNpcSpeech(msg.getType());
			Color nameColor = isNpcMessage && config.colorizeNpcNames() ? config.npcNameColor()
				: (!isNpcMessage && config.colorizeUsernames()) ? config.usernameColor()
				: msg.getColor();
			pieces.add(new ColorSpan(senderName + ": ", nameColor));
		}

		List<ColorSpan> spans = msg.getColorSpans();
		if (spans != null && !spans.isEmpty())
		{
			pieces.addAll(spans);
		}
		else
		{
			pieces.add(new ColorSpan(msg.getText(), msg.getColor()));
		}

		// Appended at render time rather than written into the text, so the character offsets
		// the highlighting was computed against stay valid.
		if (msg.getCount() > 1)
		{
			pieces.add(new ColorSpan(" (" + msg.getCount() + ")", msg.getColor()));
		}

		return pieces;
	}

	/**
	 * Breaks a message's pieces into visual lines.
	 *
	 * <p>Continuation lines are narrower by the indent, so a wrapped message sits visibly
	 * under the one it belongs to. Breaks happen at spaces; a single word too wide for a line
	 * is broken by character so an over-long word cannot loop forever.
	 */
	static List<List<ColorSpan>> wrapPieces(List<ColorSpan> pieces, FontMetrics fm,
		int firstWidth, int contWidth)
	{
		List<List<ColorSpan>> lines = new ArrayList<>();
		List<ColorSpan> current = new ArrayList<>();
		int used = 0;
		int limit = firstWidth;

		for (ColorSpan piece : pieces)
		{
			if (piece.isIcon())
			{
				int iconWidth = piece.getImage().getWidth() + ICON_SPACING;
				if (used + iconWidth > limit && !current.isEmpty())
				{
					lines.add(current);
					current = new ArrayList<>();
					used = 0;
					limit = contWidth;
				}
				current.add(piece);
				used += iconWidth;
				continue;
			}

			String text = piece.getText();
			StringBuilder buf = new StringBuilder();
			int i = 0;
			while (i < text.length())
			{
				int end = nextToken(text, i);
				String token = text.substring(i, end);
				int tokenWidth = fm.stringWidth(token);

				if (used + tokenWidth > limit)
				{
					if (buf.length() > 0 || !current.isEmpty())
					{
						if (buf.length() > 0)
						{
							current.add(new ColorSpan(buf.toString(), piece.getColor()));
							buf.setLength(0);
						}
						lines.add(current);
						current = new ArrayList<>();
						used = 0;
						limit = contWidth;

						// A line never starts with the space that caused the break.
						int lead = 0;
						while (lead < token.length() && token.charAt(lead) == ' ')
						{
							lead++;
						}
						token = token.substring(lead);
						tokenWidth = fm.stringWidth(token);
					}

					if (tokenWidth > limit)
					{
						for (int c = 0; c < token.length(); c++)
						{
							int charWidth = fm.charWidth(token.charAt(c));
							if (used + charWidth > limit && (buf.length() > 0 || !current.isEmpty()))
							{
								if (buf.length() > 0)
								{
									current.add(new ColorSpan(buf.toString(), piece.getColor()));
									buf.setLength(0);
								}
								lines.add(current);
								current = new ArrayList<>();
								used = 0;
								limit = contWidth;
							}
							buf.append(token.charAt(c));
							used += charWidth;
						}
						i = end;
						continue;
					}
				}

				buf.append(token);
				used += tokenWidth;
				i = end;
			}

			if (buf.length() > 0)
			{
				current.add(new ColorSpan(buf.toString(), piece.getColor()));
			}
		}

		if (!current.isEmpty() || lines.isEmpty())
		{
			lines.add(current);
		}
		return lines;
	}

	/** @return the width a piece occupies, text or icon */
	private static int pieceWidth(ColorSpan piece, FontMetrics fm)
	{
		return piece.isIcon()
			? piece.getImage().getWidth() + ICON_SPACING
			: fm.stringWidth(piece.getText());
	}

	/** @return index just past the next run of spaces plus the word that follows them */
	private static int nextToken(String text, int from)
	{
		int i = from;
		while (i < text.length() && text.charAt(i) == ' ')
		{
			i++;
		}
		while (i < text.length() && text.charAt(i) != ' ')
		{
			i++;
		}
		return i == from ? from + 1 : i;
	}

	/** Draws one already-wrapped line. */
	private void drawWrappedLine(Graphics2D graphics, FontMetrics fm, List<ColorSpan> line,
		int x, int y, float alpha)
	{
		int currentX = x;
		for (ColorSpan piece : line)
		{
			if (piece.isIcon())
			{
				int drawn = drawIcon(graphics, piece.getImage(), currentX, y, fm, Integer.MAX_VALUE);
				currentX += Math.max(0, drawn);
			}
			else
			{
				currentX += drawPart(graphics, fm, piece.getText(), currentX, y,
					piece.getColor(), alpha);
			}
		}
	}

	/** Draws a run of text with the overlay's shadow. @return the width drawn */
	private int drawPart(Graphics2D graphics, FontMetrics fm, String text, int x, int y,
		Color color, float alpha)
	{
		graphics.setColor(new Color(0, 0, 0, Math.round(alpha * 255)));
		graphics.drawString(text, x + SHADOW_OFFSET, y + SHADOW_OFFSET);
		graphics.setColor(withAlpha(color, alpha));
		graphics.drawString(text, x, y);
		return fm.stringWidth(text);
	}

	/**
	 * The colour the game gives a channel name, honouring RuneLite's Chat Color settings when
	 * they have been customised.
	 *
	 * <p>Uses the transparent-chatbox palette regardless of the player's chatbox mode: the
	 * overlay is drawn over the game world, where the opaque palette's dark blue on black
	 * brackets would be unreadable.
	 */
	private Color channelNameColor(net.runelite.api.ChatMessageType type)
	{
		Color custom;
		switch (type)
		{
			case FRIENDSCHAT:
				custom = chatColorConfig.transparentFriendsChatChannelName();
				break;
			case CLAN_GUEST_CHAT:
				custom = chatColorConfig.transparentClanChannelGuestName();
				break;
			default:
				custom = chatColorConfig.transparentClanChannelName();
				break;
		}
		return custom != null ? custom : JagexColors.CHAT_FC_NAME_TRANSPARENT_BACKGROUND;
	}

	/**
	 * Draws the badges that precede a sender's name.
	 *
	 * @return the total width consumed
	 */
	private int drawSenderIcons(Graphics2D graphics, List<BufferedImage> icons,
		int x, int y, FontMetrics fm, int maxWidth)
	{
		if (icons == null || icons.isEmpty())
		{
			return 0;
		}

		int used = 0;
		for (BufferedImage icon : icons)
		{
			int width = drawIcon(graphics, icon, x + used, y, fm, maxWidth - used);
			if (width < 0)
			{
				break;
			}
			used += width;
		}
		return used;
	}

	/**
	 * Draws an inline chat icon on the text baseline.
	 *
	 * <p>Icons are drawn at their natural size and sit slightly above the baseline so they
	 * line up with the text rather than hanging below it.
	 *
	 * @return the width consumed including trailing spacing, or -1 when it will not fit
	 */
	private int drawIcon(Graphics2D graphics, BufferedImage icon, int x, int y,
		FontMetrics fm, int remainingWidth)
	{
		if (icon == null)
		{
			return 0;
		}

		int width = icon.getWidth() + ICON_SPACING;
		if (width > remainingWidth)
		{
			return -1;
		}

		// Centre the icon on the text's x-height so it reads as part of the line.
		int top = y - fm.getAscent() + Math.max(0, (fm.getAscent() - icon.getHeight()) / 2);
		graphics.drawImage(icon, x, top, null);
		return width;
	}

	private String truncate(String text, FontMetrics fm, int maxWidth)
	{
		String ellipsis = "...";
		int availableWidth = maxWidth - fm.stringWidth(ellipsis);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < text.length(); i++)
		{
			if (fm.stringWidth(sb.toString() + text.charAt(i)) > availableWidth)
			{
				break;
			}
			sb.append(text.charAt(i));
		}
		return sb + ellipsis;
	}

	private String getTypedText(boolean collapsed)
	{
		if (!collapsed || !config.showTypingInput())
		{
			return null;
		}

		String typed = client.getVarcStrValue(VarClientID.CHATINPUT);
		if (typed == null || typed.isEmpty())
		{
			return null;
		}

		return typed;
	}

	/**
	 * The lowest line the overlay may occupy: the typing line when there is one, otherwise the
	 * bottom of the message stack.
	 *
	 * <p>Both the messages and the typing line are measured from here. They used to be worked
	 * out separately, from different reference points — the messages from the chat area, the
	 * typing line from a hardcoded offset off the bottom of the canvas — which agreed only
	 * when the chatbox happened to be collapsed and no split private messages were showing
	 * (#34).
	 */
	private int bottomAnchorY()
	{
		int canvasHeight = client.getCanvasHeight();
		int anchorY;

		if (!isChatboxCollapsed())
		{
			Widget chatArea = client.getWidget(InterfaceID.Chatbox.CHATAREA);
			if (chatArea != null)
			{
				Rectangle bounds = chatArea.getBounds();
				anchorY = (bounds != null) ? bounds.y : canvasHeight - 165;
			}
			else
			{
				anchorY = canvasHeight - 165;
			}
		}
		else
		{
			anchorY = canvasHeight - 22;
		}

		// If split private chat messages are visible, stay above them too.
		int splitPmY = getSplitPmTopY(canvasHeight);
		if (splitPmY > 0)
		{
			anchorY = Math.min(anchorY, splitPmY);
		}

		return anchorY - config.bottomPadding();
	}

	private int calculateTypingInputY(int lineHeight)
	{
		return bottomAnchorY();
	}

	private int calculateBaseY(int lineHeight, int lineSpacing, int messageCount)
	{
		return firstMessageBaseline(bottomAnchorY(), lineHeight, lineSpacing, messageCount);
	}

	/**
	 * Baseline of the first message line, measured up from the overlay's lowest point.
	 *
	 * <p>Deliberately takes no account of whether a typing line is showing. The stack already
	 * ends a full line-height clear of the anchor, and that is the room the typing line
	 * occupies — reserving a second line for it opened an empty gap roughly a line tall and
	 * made the whole stack jump the moment you started typing (#34).
	 */
	static int firstMessageBaseline(int bottomAnchor, int lineHeight, int lineSpacing,
		int messageCount)
	{
		int blockHeight = messageCount * (lineHeight + lineSpacing) - lineSpacing;
		return bottomAnchor - blockHeight;
	}

	/**
	 * Returns the top Y of the topmost visible split PM message, or -1 if none
	 * are on screen. Checks PM1–PM5 individually since the container widget's
	 * bounds may be unreliable (parked at y≈0 even when messages are showing).
	 */
	private static final int[] PM_WIDGET_IDS = {
		InterfaceID.PmChat.PM1,
		InterfaceID.PmChat.PM2,
		InterfaceID.PmChat.PM3,
		InterfaceID.PmChat.PM4,
		InterfaceID.PmChat.PM5
	};

	private int getSplitPmTopY(int canvasHeight)
	{
		int topY = -1;
		for (int id : PM_WIDGET_IDS)
		{
			Widget pm = client.getWidget(id);
			if (pm == null)
			{
				continue;
			}
			Rectangle bounds = pm.getBounds();
			if (bounds == null)
			{
				continue;
			}
			// Skip empty slots — inactive PM slots collapse to zero height
			if (bounds.height <= 0)
			{
				continue;
			}
			// Only count widgets positioned in the lower half of the screen
			if (bounds.y < canvasHeight / 2)
			{
				continue;
			}
			if (topY < 0 || bounds.y < topY)
			{
				topY = bounds.y;
			}
		}
		return topY;
	}

	private boolean isChatboxCollapsed()
	{
		Widget chatArea = client.getWidget(InterfaceID.Chatbox.CHATAREA);
		if (chatArea == null)
		{
			return true;
		}
		return chatArea.isHidden();
	}

	private boolean isChatboxInputHidden()
	{
		Widget chatboxInput = getChatboxInput();
		return chatboxInput == null || chatboxInput.isHidden();
	}

	/**
	 * Whether the chatbox is out of the way, so the overlay is what the player is reading.
	 *
	 * <p>A hidden input alone is not enough to decide this. Key Remapping hides it while the
	 * chat stays open, and the overlay should show — that is why the input was checked in the
	 * first place. But the game also hides it for a moment whenever a private message is sent,
	 * and treating that as a collapsed chatbox made the overlay flash back on top of an open
	 * chat, taking the split private messages with it (#34, reported by @hydroxiide).
	 *
	 * <p>So the chat area decides it, and a hidden input only counts when Key Remapping is
	 * what hid it.
	 */
	private boolean isChatboxAway()
	{
		// Resolved first and unconditionally: fetching the input widget is what detects Key
		// Remapping, so short-circuiting past it would leave that flag permanently false.
		boolean inputHidden = isChatboxInputHidden();

		return chatboxIsAway(isChatboxCollapsed(), plugin.isInputPromptActive(), keyRemapping,
			inputHidden);
	}

	/**
	 * The decision itself, with the widget lookups already resolved.
	 *
	 * @param chatAreaCollapsed whether the chat area is gone, which settles it on its own
	 * @param inputPromptActive whether a prompt is using the chat area — "enter message to
	 *     send to", a search, an amount. The prompt replaces the chat input, so the input
	 *     reads as hidden while the chatbox is plainly still on screen. Without this the
	 *     overlay drew itself over the open chatbox and its split private messages whenever a
	 *     private message was being composed (#34, reported by @hydroxiide)
	 * @param keyRemapping whether Key Remapping's "Press Enter to Chat" is on
	 * @param inputHidden whether the chat input widget is hidden
	 */
	static boolean chatboxIsAway(boolean chatAreaCollapsed, boolean inputPromptActive,
		boolean keyRemapping, boolean inputHidden)
	{
		if (chatAreaCollapsed)
		{
			return true;
		}

		if (inputPromptActive)
		{
			return false;
		}

		return keyRemapping && inputHidden;
	}

	private boolean chatInputEnabled()
	{
		Widget chatboxInput = getChatboxInput();
		return chatboxInput != null && !chatboxInput.getText().contains(PRESS_ENTER_TO_CHAT);
	}

	/**
	 * Fetches the chatbox input widget, recording whether the user has Key Remapping's
	 * "Press Enter to Chat" enabled as a side effect (see {@link #keyRemapping}).
	 */
	private Widget getChatboxInput()
	{
		Widget chatboxInput = client.getWidget(InterfaceID.Chatbox.INPUT);
		if (chatboxInput != null && chatboxInput.getText().contains(PRESS_ENTER_TO_CHAT))
		{
			keyRemapping = true;
		}
		return chatboxInput;
	}

	private static Color withAlpha(Color color, float alpha)
	{
		return new Color(
			color.getRed(),
			color.getGreen(),
			color.getBlue(),
			Math.round(alpha * 255)
		);
	}
}
