# Notes — Q2: Companion products' public memory handling
Read 2026-11-17 (index).

## Character.AI
- May 2026 memory release (three parts): (1) Story Memory — backstory/key events; long-press any message to pin it as canon; free users 15 pins/chat, c.ai+ 30 pins + more memory. (2) Facts — auto-captures details (appearance, quirks, relationships, hobbies) into tabs for persona/character/side characters, hand-editable; c.ai+ only. (3) Memory Usage — shows what fills chat memory, warns when low, tidies older context while protecting pinned items.
  - https://aidude.info/tools/character-ai
  - https://trymorse.ai/blog/character-ai-vs-replika
- Lorebook (beta, launched 13 Jul 2026 per roborhythms / 24 Jul per aicompanionguides; announced 14 Apr 2026): reusable collection of world entries (side characters, locations, items, events, rules); each entry has keywords (up to 8); entry activates only when a keyword is mentioned in chat; one Lorebook linkable to multiple characters for shared world consistency. c.ai+ ($9.99/mo) only during beta. Public by default at launch; Private setting added Aug 2026 (c.ai+). Must publish before it works in chat; drafts unusable. Official rule: "always relevant goes in the Definition, sometimes relevant goes in the Lorebook."
  - https://support.character.ai/hc/en-us/articles/52739596326811-Lorebooks (official help center)
  - https://www.roborhythms.com/how-to-use-character-ai-lorebook/
  - https://aicompanionguides.com/blog/character-ai-lorebook-guide/ (also notes company in Chapter 11 — single secondary source, unverified)
- Memory is per-chat, not cross-chat user memory (pins are per chat).
- Under-18 open-ended chat removed 25 Nov 2025.

## Replika (Luka, Inc.)
- Memory = layered: (1) Memory tab — user-visible/editable list of extracted facts (name, gender, job, interests, family/friends, important dates); (2) deeper learned layer drawing on patterns from overall conversation history; (3) Diary — journal-style entries where Replika reflects on chats.
  - https://www.aicompanionpick.com/replika-ai-long-term-memory-features-2026
  - https://mysoftly.ai/guides/replika-vs-nomi
- Paid tiers expand memory: Ultra adds "ability to save memories and view which ones are used during conversations"; paywall lists "perfect memory" in Plus (Sep 2026). Upvoting a reply that remembers correctly helps reinforce it.
- Visible chat history only goes back 4 months; older conversations "cannot be displayed or retrieved" — but Replika says this doesn't affect memory/personality ("retains everything it has learned since the beginning").
- Replika 2.0 (rebuild, rolled out Apr 2026): memory system leans harder on recent conversations; longtime users reported memory loss / blanking on old details.
- Privacy policy rewritten 28 Oct 2026: keeps text messages 24 months, photos/video/voice 12 months. Trains only its own systems on small anonymized portions of chats. Fined €5M in Italy (per trymorse).
  - https://trymorse.ai/blog/character-ai-vs-replika
  - https://medium.com/@bernardaisolutions/nomi-vs-replika-which-one-remembers-you-after-months-10d2ec15ccb5

## Nomi (for comparison)
- Short/medium/long-term memory built automatically; long-term "preserves important information and shared experiences over time"; claims recall 1,000+ messages ago / events years earlier; ~40 messages for something to filter into long-term memory; retrieval "more topical than temporal."
- Mind Map (since Oct 2025): graph/searchable table of people, places, topics, goals; editable. Identity Core lets each companion decide what's important.
  - https://mysoftly.ai/guides/replika-vs-nomi
  - https://www.adultnerds.com/comparisons/replika-vs-nomi

## ChatGPT memory (reference implementation at scale)
- Saved memories (Apr 2024): explicit list, stored separately from chats; paid plans can search/sort/mark "top of mind"/roll back a memory to an earlier version.
- Reference chat history (Apr 2025): draws themes/details from past conversations; derived info can change as system updates what's most useful.
- "Improved memory": continuously updated broader summary of relevant context (vs legacy explicit list).
- Dreaming (rolling out from 4 Jun 2026, Plus/Pro US): background process continuously synthesizes learnings across chats into editable summary page; OpenAI reports internal recall/freshness improvements, self-reported, not independently verified.
- Controls: turning off "Reference saved memories" also turns off "Reference chat history"; turning off chat history schedules derived info for deletion within 30 days; temporary chats leave memory unchanged.
  - https://universaldigitalassistant.com/guides/chatgpt-memory-explained/
  - https://www.bluehost.com/blog/chatgpt-memory/
  - https://www.toolbit.ai/blog/chatgpt-memory-vs-project-memory
  - https://docswatch.stevetoth.ai/openai/memory-faq/2026-10-30/before/ (mirror of OpenAI help center)
