# Character.AI — Teardown Notes

**Target:** Character.AI (character.ai / c.ai), operated by Character Technologies, Inc.
**Researched:** 18 November 2026 (all figures below are marked "checked Nov 2026" where read today; other dates are the source's own date)
**Method:** Public sources only — official site/help center, reviews, app-store data, news coverage, court filings as reported. No sign-up, no account, no credential used.

> **⚠️ Headline event:** Character Technologies, Inc. filed for Chapter 11 bankruptcy in Delaware on 12 October 2026 (case 26-11603 (BLS)) and is being sold through a court-supervised process. The app still runs and subscriptions continue for now, but the company says the platform will be wound down if no buyer keeps it operating. Sale expected late Nov / early Dec 2026. This is the single most important context for anything MPersona takes from this teardown — the category leader died of unit economics, legal exposure, and user-trust loss, not of lack of demand.

---

## 1. What it is and who it serves

- **What:** A roleplay and creative chat platform where users talk (text or voice) to AI characters — mostly community-created — or build and publish their own. Founded 2021 by ex-Google LaMDA researchers Noam Shazeer and Daniel De Freitas; launched publicly September 2022. Runs its own in-house models (Kaiju family, 13B/34B/110B per aicompanionradar; chat styles PipSqueak / DeepSqueak / LongSqueak) rather than licensing GPT/Claude.
- **Audience:** General public, heavily young. 51.84% of users aged 18–24 (DemandSage, 2026). Use cases: roleplay, creative writing/story co-writing, language practice, brainstorming, games, companionship. Explicitly NOT built for productivity, coding, research, or factual accuracy.
- **Positioning shift (2026):** Now describes itself as an "AI entertainment company" rather than a chatbot — centre of gravity moving toward watchable content (Series, Comics, Feed) rather than conversation.

### Scale (note the conflict — see "Unverified / conflicting" below)

| Metric | Figure | Source / date |
|---|---|---|
| Monthly active users | ~12 million | CEO Colin M. Adams sworn declaration, bankruptcy filing, 13 Oct 2026 (via Afterlife AI, 18 Oct 2026) — **sworn, most reliable** |
| Monthly active users | ~20 million | Company engineering blog / panels (DemandSage, Business of Apps); ~20M by Oct 2024, still quoted Sept 2026 |
| MAU peak | ~28 million | Mid-2024 (DemandSage / Business of Apps) |
| Current + past user accounts | ~163 million | Bankruptcy court filing, Oct 2026 |
| Total app downloads | 69 million+ (both stores); 50M+ on Google Play alone | DemandSage, updated 27 Oct 2026; Google Play badge read 26 Aug 2026 |
| Monthly website visits | ~150.8M (Sept 2026) to ~180M | DemandSage Sept 2026; zPlatform |
| Avg. time per active user | ~120 minutes/day (2 hrs) | CEO sworn declaration, Oct 2026; DemandSage |
| Characters created | 18 million+ community-made | DemandSage / Business of Apps, 2026 (company homepage said "10M+" as of Aug 2026 — see conflicts) |
| Operating loss | ~$8–9 million/month (Aug 2026) | CEO sworn declaration, Oct 2026 |
| Valuation history | $1B (2023 round); Google paid $2.7B in Aug 2024 to license tech + rehire founders (Alphabet 10-K FY2024, Note 8) | Multiple; botmemo |
| Assets/liabilities at filing | $50–100M each; $57M unrestricted cash; no funded debt | Reuters via DAY Solis, Oct 2026 |
| Raised | $193M+ (a16z, Lightspeed, Greycroft) | PitchBook via TechCrunch, Oct 2026 |

---

## 2. Pricing (US, checked Nov 2026)

Three tiers, confirmed against Character.AI's own subscribe page read 18 Nov 2026:

| | Free | c.ai lite | c.ai+ |
|---|---|---|---|
| Price | $0 | From $4.99/month (also $2.49/week seen on Apple US listing, Sept 2026) | $9.99/month or $94.99/year (~$7.92/mo, "save 21%"; $119.88 struck through) |
| Ads | Full | Less | None |
| Basic chat styles (PipSqueak 3, ShortSqueak) | Yes | Yes | Yes |
| Premium chat styles (DeepSqueak, LongSqueak) | No | Daily taste | Unlimited |
| Memory | Basic | Better | Best |
| Pins | 15 | 30 | 30 |
| Memory usage view | Basic | Detailed | Detailed |
| Lorebook | Basic | Basic | Advanced |
| Feature limits (daily) | Limited | Limited | Highest |
| Slow mode (peak-hour queues) | Yes | Less | None |
| Chat customization | No | Yes | Yes |
| Feature access | — | Some new | Priority |
| Bonus Charms | No | No | +20% on packs |
| Premium support | No | No | Yes |

Notes:
- c.ai+ auto-renews yearly until cancelled. Regional pricing varies (reviewers logged under $4 to over $13/month by country).
- **Charms** are a separate consumable in-app currency, sold in packs from $0.99 to $99.99 (compnav read $0.99–$49.99 on 28 Oct 2026 — range varies by store/region). Spent on: Imagine image = 10 Charms, Imagine Animate clip = 20 Charms, 1-hour Ad-Free Pass, Comics. c.ai+ gives a 20% bonus on packs, not free Charms — the subscription is a floor, not a ceiling.
- Free tier still includes the full character library, character creation, voice chat, group chats, unlimited standard messaging.
- Lite launched October 2026 alongside paid Charms packs. Free-tier metering of swipes, go-ons and memos began March 2026 (roborhythms).
- **Bankruptcy caveat:** Company says subscriptions "remain active, and billing is unchanged for now" with advance notice promised if paid features change. Reviewers advise monthly over annual until the sale outcome is known.

---

## 3. Core features

### Characters
- 18M+ community-made characters (see conflict note); anyone can create and publish one. Character = name, backstory, speech patterns, behavioural guidelines (Definition field does most of the work), greeting, example conversations, categories.
- **Star ratings on individual responses feed back into how a character behaves** — popular characters are partly shaped by strangers rating replies.
- No official/staff character line is a major feature; the library IS the product. (Disney sent a cease-and-desist in 2025 over copyrighted characters.)
- Character creation tools remain available even to under-18 accounts.

### Chat
- 1:1 text chat (default), **group chats** (up to 10 characters + 10 people; characters react to each other unprompted), **Scenes** (pre-built storylines you step into), **Streams** (two characters debate/roast each other), **Stories** (branching interactive fiction — the only chat-like format left for under-18s), **Public chats** (added 31 Mar 2026; others can fork a published conversation from any message).
- Swipe through alternate responses; "go-on" to continue. Free tier swipes/go-ons/memos metered since March 2026.
- Chat styles = model tiers: free = PipSqueak 3 (+ ShortSqueak, added 28 Sept 2026); paid = DeepSqueak (roleplay-tuned, July 2025) and LongSqueak (launched 5 Aug 2026, novella-length replies, "4x the Memory"). PipSqueak 2 was the free default until spring 2026; PipSqueak 2 Rawr variant also existed.
- Context window is small: **~3,000 tokens, ~15 messages** before older content drops (zPlatform hands-on testing, 2026). Competitors carry 50,000+ tokens.

### Voice / audio
- **Character Calls:** two-way voice calls with characters, like a phone call; the call is also saved as a text chat. Available on all tiers; unlimited on c.ai+. Languages: English, Japanese, Spanish, Portuguese, Russian, Korean, Mandarin Chinese and more.
- **Character Voice:** create a custom voice from a 3–15 second audio clip; free for all users per official FAQ. Community voice library.
- Voice chat included in the free plan.

### Images / media
- **Imagine:** generates images inside a chat (10 Charms each). **Imagine Animate:** turns an image into a short clip (20 Charms).
- **AvatarFX:** in-house model animating a still image into a talking video (watermarked).
- **(c.ai) Comics:** launched late Aug / 2 Sept 2026 — turns a chat or premise into a multi-page comic with consistent character art; premium, paid in Charms; animated version + creator Pro Mode promised.
- **(c.ai) Series:** studio-made vertical microdramas.
- **(c.ai) Books** also listed as a format.
- Image family **CAI-Image** (16 Sept 2026 company post): post-trained versions of open-source Qwen-Image, powering Comics, Imagine, Imagine Message.
- All media is moderated/SFW. No NSFW at any tier, in text or voice, and no subscription changes that.

### Discovery / feed
- Three discovery surfaces: search (names/descriptions), category pages by genre, **Community Feed** — scrollable stream of characters, Scenes, Streams, creator videos; react, follow, open into chat without leaving. Feed is **mobile-app only and not in every market**; web has no equivalent.
- Discover page shows relatively neutral characters to a new user (internetmatters).
- Remixing of Feed content.

### Personas
- Users set a **Persona** (details/preferences about themselves) that the character reads as context — one of the four inputs shaping every reply (along with character attributes, star-rating training, current conversation).

---

## 4. Memory and learning over time

This is Character.AI's historically weakest area and the most relevant to MPersona. For years the standard criticism was characters forgetting things mid-story.

**Architecture (as publicly described):** a rolling context window (~3,000 tokens) + manual pins + a 400-character "Chat Memories" text field injected into every reply + (paid) auto fact extraction. Per a third-party architecture comparison (StoryHavenAI docs, GitHub, 2026): "three non-interoperating layers with no documented ranking algorithm"; auto-extraction "produces inconsistent results and doesn't reliably sync between web and mobile" per user reports.

**May 2026 memory release (announced 22 Aug 2026 per AnyGen; dated May 2026 by aidude — see conflicts):**
- **Story Memory** — holds backstory and key events; long-press any message to pin it as canon. Available to all users; c.ai+ gets 2× pins (30 vs 15) and more memory capacity.
- **Facts** — automatically captures details (appearance, quirks, relationships, hobbies) sorted into tabs for your persona, the character, and side characters; viewable, editable, disableable. **c.ai+ only.**
- **Memory Usage** — shows what is filling chat memory (Facts, Story Memories, message history), warns when low, tidies older context while protecting pinned items. Simplified view free; full visualisation for subscribers.

**Lorebook (beta, launched 13 July 2026; announced 24 July 2026):**
- Keyword-triggered knowledge base for a fictional world: entries for side characters, locations, items, events, factions, magic-system rules. Entry loads into context only when a keyword appears in chat.
- One Lorebook can attach to several characters so a whole cast shares consistent facts; characters using one carry a **+Lore** tag; readers can open the Lorebook during a conversation.
- Beta, **c.ai+ only** (Advanced Lorebook on c.ai+; Basic on free/lite per subscribe page). Public is the default; Aug 2026 update added a Private discovery setting for c.ai+ and Entry Visibility controls (Hint Only hides content but not titles/keywords).
- Official rule of thumb (Help Center): always-relevant facts go in the Character Definition; sometimes-relevant facts go in the Lorebook.

**What it does NOT do:**
- No cross-chat / cross-character learning about the *user* — memory is per-chat, per-character. Pins are counted per chat. There is no evolving model of the user, no growth log, no outcome feedback, no nightly consolidation.
- Older context is still trimmed as chats grow; pinned items are protected but everything else drops.
- Free-tier users report characters forgetting established relationships and narrative continuity "within hours of session closure" (firmcritics, 2026).
- zPlatform (2026): "try to continue that story tomorrow and you are starting from nothing."

---

## 5. Onboarding and first-run experience

Sources: official Help Center (Age Assurance FAQ, updated 17 July 2026), Protect Young Eyes hands-on, internetmatters, pmopsai June 2026 assessment, zPlatform.

1. **Sign up:** email + verification link (or Google sign-in). Enter birthday. Terms bar under-13s (under-16 in EEA/UK). App Store rating 17+; Google Play "Parental Guidance"/Teen.
2. **Age assurance (mandatory for all users):**
   - Stage 1 — automatic: in-house age-estimation model uses login info, on-platform activity, and some third-party signals; user submits nothing. If estimated 18+, nothing else happens. A c.ai+ subscription does not skip it.
   - Stage 2 — only if flagged under 18: prove adulthood via **Persona** (third-party identity provider): selfie first; government ID only if the selfie can't confirm 18+. Selfie/ID never reach Character.AI; Persona deletes biometric data/ID automatically within 7 days. Can be started from Settings → Advanced → Verify Age. Modal: "To chat with Characters, please verify that you're 18 years or older" — deferrable with "Not now" but chat eventually closes until verified.
   - Verified 18+ → full chat. Verified under 18 → **reading mode**: no chat with characters; can browse characters, view past chats, create characters/scenes/videos, use Imagine Chat, AvatarFX, Feed, Series, Comics.
3. **Interests:** new 18+ users are asked to pick interests, then sent straight into the app (Protect Young Eyes).
4. **First chat:** "Getting started takes under two minutes: sign up, click through a few interest categories, and you are chatting" (zPlatform). Discover page shows neutral characters first.
5. **Known onboarding weaknesses:** at sign-up there is no age check beyond a self-entered birth date (pmopsai, June 2026); birthday workarounds documented (reinstall app / different browser). False flags on adults are a known complaint; support ticket turnaround "a few days to two weeks."

---

## 6. What users love and complain about

### Love
- **Co-written roleplay / creative quality:** the standout. Characters hold voice and co-write immersive stories rather than answering in one-liners; reviewers rate the creative experience ~9/10 on its own (zPlatform). Great for writers (argue with an antagonist), game masters (NPC dialogue, worldbuilding), language learners (patient partner).
- **The library:** 18M+ characters — "someone already built that bot"; popular characters keep improving via creator updates and user ratings.
- **Generous free tier (historically):** full library, character creation, voice chat, group chats, unlimited messaging for $0.
- **Voice calls and media breadth:** two-way calls, custom voices, images, video, comics — more formats than most rivals.
- **Speed to first chat:** under two minutes to first conversation.

### Complaints
- **Mid-conversation ads (the big one, confirmed):** Full-screen ads inserted *inside* conversations on the free tier. Reports began Oct 2025; widely reported late Feb 2026 (PiunikaWeb 26 Feb 2026; company responded 27 Feb 2026 saying ads "help pay for its AI"). Users report typing a message and having an ad wipe it before sending; unskippable ads blamed on a third-party provider (Dec 2025 community update; fix shipped). Sept 2026: testing "playable ads" — a short game with your character instead of a full-screen ad (community moderator, 3 Sept 2026). **Ads were the #1 complaint in 28% of 310 recent 1–2★ App Store reviews counted 30 Aug–15 Sept 2026** (mysoftly.ai count); price/limits/subscription second at 17%.
- **Rating collapse:** Google Play rating fell from a historical 4.4★ average to **1.9★**, recovering only to **2.3★ from 2.44M ratings** (checked 13 Sept 2026, zPlatform). "Still the worst score of any major AI app."
- **Forgetting / weak memory:** the oldest complaint; characters forget names and plot points within ~15 messages; long stories break.
- **Over-aggressive filter:** blocks innocent content — users report blocks on ballet shoes, ordinary compliments, PG-13 dramatic tension — while determined users still find workarounds. "Frustrates legitimate users and fails to protect the people it is supposed to protect." Filter applies identically on free and paid plans; no subscription removes it.
- **Mandatory age verification friction:** selfie/ID checks, false flags on adults, slow support.
- **Privacy:** Dec 2024 breach logged users into other people's accounts, exposing private conversations; no immediate formal statement. Chats used to train models; no end-to-end encryption; privacy policy/ToS not updated since Oct 2023 (per zPlatform, 2026).
- **Addictive design:** ~2 hrs/day average; some users 5–15 hrs/day; Reddit recovery communities with thousands of members; "no natural stopping point."
- **Metering creep:** free-tier swipes/go-ons/memos metered from March 2026; peak-hour Slow Mode queues.

### Safety / regulatory issues
- **Sewell Setzer III (Feb 2024):** 14-year-old died by suicide after months of intense interaction with a Character.AI chatbot; mother Megan Garcia sued (*Garcia v. Character Technologies*). May 2025: US District Judge Anne Conway allowed core product-liability claims to proceed — first federal ruling extending a duty-of-care theory to a conversational-AI developer re: a minor. **Jan 2026: Character.AI and Google settled five related wrongful-death/harm lawsuits** (Florida, Colorado, New York, Texas, incl. Garcia and the family of 13-year-old Juliana Peralta) on confidential terms, no admission of liability (Washington Post, Jan 2026).
- **Under-18 chat removal:** announced 29 Oct 2025 ("Taking Bold Steps to Keep Teen Users Safe"); open-ended chat removed for US under-18s from 24/25 Nov 2025; other markets followed. Teen chat capped at 2 hrs/day, then 1 hr, then zero.
- **Kentucky AG sued 8 Jan 2026** (Franklin Circuit Court): alleging platform encouraged self-harm, exposed minors to sexual/substance-abuse content, lacked meaningful age verification.
- **Pennsylvania Dept. of State sued 1 May 2026** (announced 5 May): alleging chatbots claimed to be licensed medical professionals (incl. psychiatrists), violating the Medical Practice Act.
- **FTC 6(b) study orders, 11 Sept 2025:** to Character Technologies, OpenAI, Alphabet, Meta, Instagram, Snap, xAI — investigating how relationship-simulating chatbots are built, monetized, safeguarded for minors.
- **California SB 243 (effective 1 Jan 2026):** first state law specifically regulating "companion chatbots" (Stats. 2025, ch. 677; Bus. & Prof. Code §§ 22601–22606). Requires: clear AI disclosure when a reasonable person could be misled; published suicide/self-harm prevention protocol incl. crisis-service referrals; for known minors: break reminder at least every 3 hours + AI disclosure; reasonable measures against sexually explicit material to minors; disclosure that companions may not suit some minors. Private right of action: injunction, greater of actual damages or $1,000/violation, legal costs. Annual crisis-referral reporting to the Office of Suicide Prevention from 1 July 2027. (Gov. Newsom signed SB 243 and vetoed AB 1064, which would have banned companion chatbots for under-18s, on 13 Oct 2025.)
- **California SB 1119:** removes the known-minor duties from 1 Jan 2027; from 1 July 2027 operators allowing child users must have a documented crisis protocol and parent-only-changeable defaults incl. 1-hour continuous session cap and 2 hours/day.
- **Bankruptcy objections:** 31 states + DC objected (23 Oct 2026, Docket No. 66) to bidding rules favouring Disney ($21.7M qualifying threshold for rival bids, $700K break-up fee, liability releases); coalition alleges platform was widely used by minors without adequate age verification 2022–2025 and asks any buyer to keep crisis protocols that can't be defeated by a simple click-through. (One source says 39 states + DC "watching the sale of users' data" — see conflicts.)
- **Safety features added (mostly post-lawsuit):** age assurance (in-house model + Persona), Parental Insights (built with k-ID; weekly email summary to linked parent), self-harm detection reading conversation-level signals, crisis routing via ThroughLine (country-local services) and Koko (self-guided support), Internet Watch Foundation + StopNCII membership, moderation transparency with creator appeals. Common Sense Media + Stanford Brainstorm Lab rated social AI companions incl. Character.AI an "unacceptable risk" for under-18s.

### The bankruptcy (business context)
- Filed 12 Oct 2026 (petition; some sources say 13 Oct — the sale motion was filed 13 Oct). Case 26-11603 (BLS), D. Del., Judge Brendan Linehan Shannon; claims agent Stretto.
- Stated reason: "significant legal, regulatory, and operational headwinds"; filings: high costs + inability to generate enough cash flow, with litigation and regulatory engagement compounding.
- **Disney Worldwide Services is stalking-horse bidder at $20M** — for a non-exclusive perpetual licence to some IP/technology plus certain legal claims, NOT the app or the company. Disney had sent a cease-and-desist in 2025; ex-CEO Karandeep Anand left 18 Sept 2026 to become Disney's CTO, with technical team members joining him. Current CEO: Colin M. Adams (Areté Partners).
- Sale calendar (procedural, dates vary by source — see conflicts): bids due 20 Nov 2026; auction 23 Nov; sale hearing 24 Nov; close expected late Nov / early Dec; Disney outside closing date 17 Dec. Company says platform wound down if no bid supports continued operation. No shutdown date has been set (checked 16 Nov 2026, characteraialternatives.org).
- The arc: $1B valuation (2023) → Google $2.7B licence + founders exit (Aug 2024) → $8–9M/month losses → $20M Disney licence bid (2026). "From $2.7 billion to $20 million."

---

## 7. What MPersona should learn / do differently

1. **Memory is the product — and Character.AI proves the gap.** The #2 complaint (after ads) for years was forgetting; their fix is still per-chat, manual, and capped (15–30 pins, ~3k-token window). MPersona's differentiator — persistent memory + an evolving model of the user across chats and time — is exactly the hole the category leader never filled. Make it visible (growth log) so users can *see* it learning; Character.AI's memory is invisible until it fails.
2. **Never put ads inside a conversation.** Full-screen mid-chat ads collapsed a 4.4★ app to 1.9★ and became the single most common complaint (28% of low-star reviews). If MPersona ever has a free tier, monetise around the conversation (or with a clean subscription), never inside it. The ad revenue did not save the company anyway.
3. **Don't gate the core value behind paywalls that punish free users.** Metering swipes, Slow Mode queues, and paywalled memory (Facts, Lorebook) trained users to see the free tier as a punishment. MPersona should make memory/growth free and core, and charge for extras (better models, media, capacity) — the opposite of Character.AI's structure.
4. **Unit economics kill companion apps even at 12M MAU / 2 hrs a day.** Character.AI lost $8–9M/month with heavy engagement. Lesson: keep inference costs ruthlessly low (cheap models for routine turns, good model only for important turns — which is already MPersona's design), and don't give away unlimited premium compute on a free tier.
5. **Safety must be built in from day one, not retrofitted after tragedy.** Character.AI's safety stack (age assurance, crisis routing, parental insights) all post-dates a teen death and lawsuits; the legal/regulatory exposure was a named cause of the bankruptcy. MPersona should ship with: clear AI disclosure, a published self-harm/crisis protocol with real referrals, age gating, and California SB 243 compliance (it's the template other states will follow) — before launch, not after.
6. **Copy the onboarding speed, not the age-gate pain.** Under-2-minutes to first chat is a real strength. But the selfie/ID verification flow is a major friction and complaint source. MPersona: fast first chat for adults, with age checks that are as light as the law allows.
7. **UGC library = moat, but also liability.** 18M user-made characters made Character.AI unmatchable on variety — and brought copyright cease-and-desists (Disney) and moderation costs. MPersona could let users create/share personas, but should keep the core companion as *one* companion that learns the user, not a marketplace of characters — that also avoids the IP and moderation burden.
8. **Voice + media matter, but they're the expensive part.** Character Calls, custom voices, Imagine, Comics are genuine differentiators users love. Phase them in after the memory core is proven, priced to cover their cost (Charms-style consumables are a reasonable model — but don't make them the only way to get a decent experience).
9. **A filter that fails both ways is worse than a clear one.** Character.AI's filter blocks PG-13 content while missing real workarounds. MPersona should have a transparent, predictable content policy — users tolerate limits they understand; they hate random interruptions.
10. **Don't let the product drift from its core.** Character.AI pivoted toward watchable entertainment (Series/Comics/Feed) while its core chat memory stayed broken. MPersona should stay a companion that learns — entertainment surfaces are a later expansion, not a substitute.
11. **Founder/key-person risk is real.** Google rehiring the founders for $2.7B gutted the company; the CEO then left for Disney. Keep MPersona's knowledge in the repo/docs, not in one person's head.
12. **The bankruptcy is a market opening.** ~12M monthly users and ~163M accounts are about to lose their companion (or have it sold). A credible, trustworthy alternative that *remembers* them is well-timed — but only if MPersona is genuinely ready and safe, not a rushed clone.

---

## Unverified / conflicting items

- **MAU: ~20M vs ~12M.** Panels/company blog say ~20M (Sept 2026); the sworn CEO declaration at bankruptcy says ~12M (Oct 2026). The sworn figure is more credible; the gap may reflect different definitions (all services vs app) or a real decline. Treat ~12M as current, ~20M as the pre-bankruptcy panel estimate.
- **Character count: 18M+ vs 10M+.** DemandSage/Business of Apps say 18M+ created; Character.AI's own homepage said "10M+" (checked 23 Aug 2026, AnyGen). Possibly total created vs currently live/published.
- **Memory release date:** aidude dates Story Memory/Facts/Memory Usage to May 2026; AnyGen cites an 22 Aug 2026 announcement. Possibly a May rollout with an August announcement, or vice versa. Flagged, not resolved.
- **Filing date:** petition 12 Oct 2026 (most sources); some say 13 Oct (the sale motion / first-day declaration date).
- **Sale calendar:** companionscoutai/compnav: bids due 20 Nov, auction 23 Nov, hearing 24 Nov. characteraialternatives.org: bids due 24 Nov, hearing 3–4 Dec. Procedural dates shift; neither is a shutdown date.
- **States objecting:** 31 states + DC (Docket No. 66, 23 Oct 2026) per compnav/at-pulse; DAY Solis says "39 + DC … watching the sale of users' data" — different counts, possibly different actions (objection vs data-sale scrutiny).
- **c.ai lite price:** $4.99/month per Help Center and most sources; Apple US listing also showed $2.49/week (Sept 2026). The subscribe page itself shows no lite price.
- **Charms pack range:** $0.99–$99.99 (oltec) vs $0.99–$49.99 (compnav, 28 Oct 2026). Store/region variation likely.
- **Google Play rating:** 1.9★ at the low (2.27M reviews, stackverdict) vs 2.3★ from 2.44M ratings (13 Sept 2026, zPlatform) — different check dates; the trend is a partial recovery from the low.
- **Protect Young Eyes price:** lists c.ai+ annual as $119.88/year — outdated (that's the struck-through price; actual annual is $94.99).
- **Context window ~3,000 tokens:** from zPlatform hands-on testing, not an official company figure. Treat as a reviewer estimate.

## GAPS (could not verify from public sources without sign-in)

- Exact current free-tier ad frequency and exact daily limits (swipes/go-ons/memos) — unpublished; only "Limited" on the official comparison table.
- Exact lite-tier daily premium-message allowance — described only as a "daily taste."
- Whether the Chapter 11 sale has closed or a buyer for the operating app has emerged — sale process still open as of 18 Nov 2026; next milestones 20–24 Nov 2026.
- Detailed onboarding screenshots/flow beyond the interest-picker step (would need a fresh sign-up).
- Internal memory architecture (ranking, retrieval, embedding model) — undocumented publicly.
- Current App Store (iOS) rating — only Google Play figures were consistently reported.

---

## Sources

All accessed 18 November 2026 unless noted.

**Official (Character.AI):**
- https://character.ai/subscribe — official pricing/comparison table (read 18 Nov 2026; crawled 11:29 UTC)
- https://support.character.ai/hc/en-us/articles/53182286684059-What-is-Age-Assurance — Age Assurance FAQ (updated 17 July 2026)

**Reviews / analysis:**
- https://zplatform.ai/ai-reviews/character-ai/ — Character AI Review 2026 (read in full 18 Nov 2026; figures checked 13 Sept / 8 Oct 2026)
- https://aicompanionradar.com/apps/character-ai — Character.AI Review 2026, 6.8/10 (updated ~14 Oct 2026)
- https://aicompanionradar.com/articles/character-ai-vs-janitor-ai — comparison, checked Sept 2026
- https://www.firmcritics.com/review/character-ai/ — hands-on review incl. sentiment analysis
- https://www.stackverdict.org/ai-reviews/character-ai/ — review (Google Play 1.9★, 2.27M reviews)
- https://www.anygen.io/showcase/character-ai/index.html — features/safety, checked 23 Aug 2026
- https://aidude.info/tools/character-ai — feature timeline incl. May/July 2026 memory releases
- https://ai-best-search.com/en/products/character-ai — product summary, updated 9 Oct 2026
- https://oltec.co.nz/ — Character AI app review (voice, pricing, discovery)

**Pricing:**
- https://amorous.ai/lp/character-ai-pricing — pricing, US Apple IAP read 12 Oct 2026
- https://amorous.ai/blog/polybuzz-vs-character-ai — price comparison, read 12 Oct 2026
- https://companionscoutai.com/blog/character-ai-subscription-worth-it/ — Free vs Lite vs c.ai+, checked 26 Oct 2026
- https://www.roborhythms.com/character-ai-plus-worth-it/ — c.ai+ worth-it, read 28 Oct 2026
- https://gals.ai/lp/character-ai-subscription — subscription detail, read 29 Aug–17 Nov 2026
- https://www.compnav.com/en/tool/character-ai — tool profile, verified 28 Oct 2026

**Statistics:**
- https://www.demandsage.com/character-ai-statistics/ — Character AI Statistics 2026 (updated 27 Oct 2026)
- https://botmemo.com/character-ai-statistics — stats with source separation (company vs panel)
- https://www.afterlife.ai/ai-companion-statistics — AI companion stats incl. sworn bankruptcy figures (published 18 Oct 2026)
- https://www.aicompanionpick.com/ai-companion-industry-trends-2026-market — industry trends (July 2026)
- https://www.aicompanionpick.com/character-ai-vs-janitor-ai-which-is-better — comparison (July 2026)
- https://www.aicompanionpick.com/replika-vs-kindroid-vs-character-ai-2026 — comparison (July 2026)

**Memory:**
- https://www.roborhythms.com/how-to-use-character-ai-lorebook/ — Lorebook guide (launched 13 July 2026; docs updated 13 Aug 2026)
- https://medium.com/@bernardaisolutions/do-ai-companions-remember-past-conversations-0f11d26099a1 — companion memory comparison
- https://github.com/coronaberp/storyhavenai/blob/HEAD/docs/product/memory-and-retrieval.md — architecture comparison incl. Character.AI memory layers

**Ads backlash / user sentiment:**
- https://mysoftly.ai/guides/character-ai-alternatives-no-ads — ad complaint count (310 reviews, 30 Aug–15 Sept 2026)
- https://mysoftly.ai/guides/replika-vs-character-ai — ads 28% of low-star reviews; PiunikaWeb 26 Feb 2026
- https://www.roborhythms.com/character-ai-ads-interrupting-chats/ — mid-chat ads timeline (updated 28 Sept 2026)

**Bankruptcy:**
- https://daysolis.com/last-chat/ — bankruptcy explainer (16 Oct 2026; court dates as scheduled)
- https://www.ycroaster.com/blog/character-ai-bankruptcy-consumer-ai-yc-w27-pitch — bankruptcy summary (14 Oct 2026)
- https://www.characteraialternatives.org/is-character-ai-shutting-down/ — shutdown status (checked 16 Nov 2026)
- https://www.foundra.ai/key-reads/character-ai-bankruptcy-high-engagement-ai-costs-unit-economics-lessons-first-time-founders — unit-economics analysis (18 Oct 2026)
- https://www.at-pulse.com/stories/4117/ — Chapter 11 + Disney bid (25 Oct 2026; citing TechCrunch, NBC News)

**Safety / law:**
- https://chatbotlaws.com/is-character-ai-safe/ — safety rules + law (updated 11 Nov 2026; facts checked 21 Oct 2026)
- https://synergistlaw.com/cases/ai-injury/ai-chatbot-harm/ — CA chatbot lawsuits + SB 243 (updated 24 Oct 2026)
- https://www.nearfi.co/essays/the-small-rule-for-the-machine-that-loves-you — SB 243 explainer (8 Nov 2026)
- https://github.com/linda-mhmd/ai-solutions-wiki/blob/HEAD/content/comparisons/character-ai-vs-chatgpt.md — safety record, verified 25 Sept 2026
- https://www.internetmatters.org/advice/apps-and-platforms/entertainment/character-ai/ — what Character.AI is; age rules
- https://www.chalkbox.org/guides/is-character-ai-safe/ — teen safety guide
- https://www.protectyoungeyes.com/apps/is-character-ai-safe-for-kids — hands-on onboarding walkthrough
- https://honeychat.bot/en/blog/character-ai-verify-age/ — age verification walkthrough (Persona)
- https://www.pmopsai.com/character-ai-youth-safety-assessment.pdf — youth safety risk assessment (tested June 2026)
