# Chat Fade

A RuneLite plugin that displays chat messages as floating, fading text above the chatbox when it's collapsed — so you never miss important messages while keeping your screen clean. Built in compatibility to hide chat when playing on fixed mode.

## Features

- Floating text overlay that fades out after a configurable duration
- Works when the chatbox is collapsed (or always, if preferred)
- **Typing input overlay** — see what you're typing with a blinking `>` cursor when the chatbox is collapsed, or optionally your own name and account icon in its place, the way the chatbox shows them
- **Command response display** — `!task`, `!kc`, and other commands show their actual response instead of raw command text
- Per-message-type color coding (game, public, private, clan, friends chat, etc.)
- **Username colorization** — player names render in a separate configurable color for easier readability
- **NPC dialogue formatting** — NPC names split from dialogue text and rendered in their own configurable color
- **Custom colors** — override default colors with per-type color pickers
- **Font picker** — choose any font (RuneScape, system fonts), with size, bold, and italic options
- **Respects chat tab filters** — messages hidden by the game's tab states are also hidden from Chat Fade, including the Public tab's Hide and Friends modes
- **Above-chatbox positioning** — when chatbox is open, messages appear above it instead of overlapping
- **Avoids split private chat** — overlay repositions above any split PM messages currently on screen, including when anchored, where it grows upward to stay clear of them
- **Dialog awareness** — when a game dialog requires a response (e.g. High Alchemy warning), messages pin at full opacity and a prompt appears to open the chatbox
- **Message wrapping** — long messages continue on an indented line instead of being cut off
- **Anchored / draggable overlay** — optionally position the overlay through RuneLite's overlay system so it can be dragged and other overlays stack around it
- **Inline chat icons** — emoji, clan and friends chat rank badges, ironman icons and mod crowns render in the overlay instead of being dropped, and a message whose icon cannot be drawn keeps the text that was typed rather than losing it
- **Channel names** — optionally prefix clan and friends chat with the channel, e.g. `[Valence] Bob: hi`
- **Loot value tiers** — clan drop broadcasts and your own "Valuable drop" notifications colour the item and value by GE value, like the Ground Items plugin
- **Collection log highlighting** — clan collection log broadcasts colour the item name
- **Separate private messages** — optionally give PMs their own section above or below the rest of the feed, holding up to 8 at once until a newer one pushes the oldest out or you clear them, so the overlay can stand in for the game's split private chat. They no longer appear in the main feed while the section is on, and "Clear history" on the Private or All tab empties it
- **PM direction** — private messages are prefixed `From`/`To` so incoming and outgoing are distinguishable
- **In-game colour preservation** — messages keep the colours the game gave them, including the older `@name@` palette syntax
- **Chat Filter integration** — messages the Chat Filter plugin blocks or censors are blocked or censored here too
- **Per-message ignore lists** — hide messages by text fragment or regular expression, independently of any other plugin
- **Built-in message filter** — word, regex and player-name filtering with censor or remove modes, equivalent to the Chat Filter plugin but applied at ingest so it does not depend on that plugin reporting anything. Censors overhead text too, so a filtered word is not left readable above the player's head
- **Duplicate collapsing** — a repeated message shows once with a `(3)` counter instead of stacking up, moving to the newest position and restarting its fade, counted internally rather than read from another plugin
- **Channel-coloured typing line** — the message you are typing is coloured for the channel it will be sent to, so a clan message looks like clan chat before you send it
- **Hide during dialogue** — optionally hide the overlay while NPC or quest dialogue, a "how many?" prompt or a chat-area search is using the chat area
- **Message allowlist** — watch for specific words, regular expressions or player names, optionally hiding everything else, with their own display duration and their own colour applied to the matched words themselves
- **NPC overhead speech** — lines an NPC says over their head are split from the speaker name and coloured as dialogue, like the dialogue box
- **Adjustable layout** — line spacing and wrapped-line indent are configurable, so the overlay can be made to match the chatbox; line spacing accepts negative values to tighten the stack past the font's own leading
- Configurable display duration, fade speed, and max width
- Filter which message types are shown

## Configuration

| Setting | Description | Default |
|---|---|---|
| Display Duration | How long a message stays at full opacity | 3s |
| Fade Duration | How long the fade-out animation takes | 2s |
| Max Visible Messages | Maximum lines shown at once (a wrapped message costs two) | 8 |
| Font | Font family, size, bold, italic | RuneScape Small |
| Max Message Width | Maximum width before truncation | 500px |
| Colorize Usernames | Show player names in a separate color | On |
| Username Color | Color used for player names | White |
| Colorize NPC Names | Show NPC names in a separate color | On |
| NPC Name Color | Color used for NPC names | Golden yellow |
| Wrap Long Messages | Continue long messages on an indented line | On |
| Line Spacing | Pixels between one message and the next; negative tightens the stack | 1px |
| Wrap Indent | Indent of a wrapped continuation line | 12px |
| Bottom Padding | Gap between the overlay and the chatbox (non-anchored only) | 4px |
| Anchored / Draggable Overlay | Position via RuneLite's overlay system; draggable | Off |
| Newest Message First | Reverse the order so new messages stack downward from the top | Off |
| Draw Behind Interfaces | Let the bank and similar cover the overlay | On |
| Show Chat Icons | Draw emoji, rank badges, crowns and ironman icons | On |
| Show Channel Name | Prefix clan/friends chat with the channel in brackets | Off |
| Preserve In-Game Colors | Keep the colours the game gave a message | On |
| Only When Chatbox Collapsed | Only show overlay when chatbox is hidden | On |
| Show Typing Input | Show typed text overlay when chatbox is collapsed | On |
| Show PM Direction | Prefix private messages with From/To | On |
| Separate Private Messages | Show PMs in their own section instead of the main feed | Off |
| Max Private Messages | PMs shown in the section at once (0–8); a new one pushes out the oldest | 5 |
| Keep Until Cleared | PMs in the section stay until pushed out or cleared with Clear history | On |
| Section Position | Private section above or below the other messages | Above |
| Respect Chat Filter Plugin | Hide messages the Chat Filter plugin removed | On |
| Ignored Messages | Comma-separated text fragments to hide | — |
| Ignored Regex | One regular expression per line to hide | — |
| Color Typing By Channel | Colour the typing line for its destination channel | On |
| Collapse Duplicate Game Messages | Fold repeated game messages into one line with a counter | Off |
| Collapse Duplicate Player Messages | Fold a player repeating themselves into one line | Off |
| Hide During Dialogue | Hide the overlay while something is using the chat area | Off |
| Only Show Matching | Hide every message that does not match the watch list | Off |
| Watched Message Duration | Display duration for watched messages (0 uses the normal one) | 0s |
| Watched Words | Comma-separated words to watch for | — |
| Watched Regex | One regular expression per line | — |
| Watched Names | One regular expression per line, matched against the sender | — |
| Show Your Name | Show your character name and account icon instead of the `>` caret | Off |
| Colour Watched Words | Colour the matched words inside the message | On |
| Watched Word Colour | Colour applied to matched words | #FF69B4 |
| Filtered Words | Comma-separated words to filter | — |
| Filtered Regex | One regular expression per line, matched against the message | — |
| Filtered Names | One regular expression per line, matched against the sender | — |
| Filter Type | Censor words, censor message, or remove message | Censor words |
| Filter Game Chat | Also filter game messages and broadcasts | Off |
| Filter Friends | Apply the filter to friends | Off |
| Filter Friends Chat Members | Apply the filter to friends chat members | Off |
| Filter Clan Members | Apply the filter to clan members | Off |
| Filter Overhead Text | Also censor text floating above a player's head | On |
| Strip Accents | Match accented characters as their plain equivalent | Off |
| Colour Loot Drops By Value | Tier drop broadcasts by GE value | On |
| Highlight Collection Log Items | Colour the item name in collection log broadcasts | On |

**Message Filter** — Self-contained word, regex and player-name filtering. Unlike *Respect Chat Filter Plugin*, which can only react when the Chat Filter plugin reports a block during a chatbox redraw, this runs as each message arrives and works with the chatbox collapsed. *Ignored Messages* and *Ignored Regex* under Behavior remain a shortcut for "never show this"; the Message Filter section adds censoring, name matching and per-group exemptions.

**Message Allowlist** — The inverse of the Message Filter. Watched words, regular expressions and names mark messages you care about; *Watched Message Duration* holds those on screen longer than the rest, and *Only Show Matching* additionally hides everything that does not match. Matching and hiding are independent, so a watch list can be used purely to make certain messages linger. *Colour Watched Words* additionally paints the matched words themselves, overriding a colour the game chose so a watched word still stands out on a line the game coloured end to end — except where item highlighting has already coloured that text, which keeps its value tier. Affects this overlay only — the real chatbox still shows everything.

**Timer Exceptions** — Display Duration covers every message type. Any type given a non-zero value here becomes an exception to it, lasting longer or shorter than the rest; anything left at 0 keeps using Display Duration. Where more than one setting could apply, the most specific wins: a watched message uses *Watched Message Duration*, otherwise a type uses its exception, otherwise Display Duration.

**Custom Colors** — *Use Built-In Colors* sits at the top of this section and is on by default; while it is on, the pickers below it are ignored. Turn it off to set your own colour per type: Game Messages, Notifications, Public Chat, Private Messages, Clan Chat, GIM Chat, Guest Clan Chat, Friends Chat, Trade, Broadcast, Examine, and NPC Dialogue. Each picker starts at the built-in colour for that type, so turning the switch off changes nothing until you pick something.

**Item Highlighting** — Loot drops are coloured by value using four configurable tiers, defaulting to 20k / 500k / 5m / 50m. Collection log items use their own colour.

**Message type filters** (Game, Public, Private, Clan, Guest Clan, Group Ironman, Friends, Trade, Examine, Broadcast, NPC Dialogue) can be individually toggled in the config panel.

## Installation

Available on the [RuneLite Plugin Hub](https://runelite.net/plugin-hub/). Search for **Chat Fade** in the Plugin Hub panel within RuneLite.
