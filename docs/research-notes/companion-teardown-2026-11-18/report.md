# Companion Teardown — First Pass (No-Signup)

**Date:** 18 November 2026
**Targets:** Character.AI, Replika, Chatbase (in that order)
**Method:** Public sources only — official docs, pricing pages, help centers, app-store listings, reviews, news coverage, court filings as reported. No sign-ups, no accounts, no credentials, no decoding or decrypting of any software. Anything that needed a sign-in to see is listed under Gaps, not guessed.
**Per-target notes:** [notes/character-ai.md](notes/character-ai.md) · [notes/replika.md](notes/replika.md) · [notes/chatbase.md](notes/chatbase.md) — each with full source lists (30+ sources each, all accessed 18 Nov 2026).

> **Web-derived figures:** all numbers below come from public web sources read on 18 Nov 2026 unless dated otherwise. Vendor and third-party figures are flagged where they conflict or can't be verified. Verify quotes, numbers, and links before reusing them in public-facing material.

---

## The headline: the category leader is dying

**Character.AI — the biggest companion app in the world — filed for Chapter 11 bankruptcy on 12 October 2026** (Delaware, case 26-11603). Disney is the stalking-horse bidder at just **$20M — for an IP licence, not the app**. The company says the platform will be wound down if no buyer keeps it running; the sale is expected late Nov / early Dec 2026.

Per the CEO's sworn declaration: ~12M monthly users spending ~120 minutes a day each — and the company was losing **$8–9M a month**. It did not die from lack of demand. It died from unit economics (giving away expensive AI compute), legal exposure (teen-safety lawsuits), and user-trust loss (mid-conversation ads that collapsed its app-store rating from 4.4★ to 1.9★).

**What that means for MPersona:** ~12M monthly users and ~163M accounts may lose their companion in the next few weeks. That is a real market opening — but only if MPersona is genuinely ready and safe, not a rushed clone. And every mistake Character.AI made is a lesson written in public.

---

## At a glance

| | Character.AI | Replika | Chatbase |
|---|---|---|---|
| **What** | Roleplay/creative chat with 18M+ community characters | One persistent AI companion with a 3D avatar | No-code AI chatbot builder for businesses (RAG over company content) |
| **Audience** | General public, skews young (52% aged 18–24) | Adults, skews male (65–72%) | Small/mid businesses, now moving upmarket |
| **Scale** | ~12M MAU (sworn, Oct 2026); peak ~28M mid-2024 | ~42M registered claimed; ~2M MAU (est.) | $10M ARR (Mar 2026, Stripe-reported); 8,000+ paying customers |
| **Free tier** | Full library, voice, group chats — with ads + queues | Text chat, Friend mode only | 50 credits/mo per third-party reads — **not on official page today; unverified** |
| **Paid (monthly)** | lite from $4.99; c.ai+ $9.99 | Pro ~$19.99; Ultra ~$29.99 (sources conflict) | Basic $150; Business $500 |
| **Paid (annual)** | c.ai+ $94.99/yr | Pro ~$69.99/yr; Ultra ~$79.99–$119.99/yr | Basic $1,440/yr; Business $4,800/yr |
| **Memory** | ~3,000-token window (~15 msgs); pins; Facts + Lorebook paywalled | Visible Memory tab + hidden layer; 4-month chat history; save-to-memory paywalled | None from conversations — static RAG over uploaded sources only |
| **Onboarding** | <2 min to first chat | Slickest in category — avatar → name → traits → chatting in minutes | 10–15 min to a live bot; "aha in under a minute" |
| **App-store rating** | Google Play ~2.3★ (was 4.4★) | App Store 4.4★; Google Play 4.2★ | G2 ~4.7–4.8/5; Capterra ~4.3/5 |
| **#1 complaint** | Mid-conversation ads | "It forgets" | Opaque credit billing |
| **Status** | **In Chapter 11; being sold** | Active; Replika 2.0 rebuild Apr 2026 | Active; moving upmarket |

---

## 1. Character.AI

**What it is:** A roleplay and creative chat platform where users talk (text or voice) to AI characters — mostly community-created — or build and publish their own. Founded 2021 by ex-Google LaMDA researchers; launched Sept 2022. Runs its own in-house models (Kaiju family) rather than licensing GPT/Claude. Now repositioning as an "AI entertainment company" (Series microdramas, Comics, Feed) rather than a chatbot.

**Scale (checked Nov 2026):** ~12M MAU per the CEO's sworn bankruptcy declaration (Oct 2026) — panel estimates still quote ~20M (conflict flagged in notes). Peak ~28M mid-2024. 163M current+past accounts. 69M+ total downloads. ~120 min/day per active user. 18M+ user-made characters (company homepage said "10M+" in Aug 2026 — conflict). Google paid $2.7B in Aug 2024 to license the tech and rehire the founders.

**Pricing (verified against character.ai/subscribe, 18 Nov 2026):**
- Free: full library, creation, voice, group chats — with full ads, Slow Mode peak-hour queues, basic memory.
- c.ai lite: from $4.99/mo — fewer ads, daily "taste" of premium chat styles, better memory.
- c.ai+: $9.99/mo or $94.99/yr — no ads, unlimited premium styles, best memory, 30 pins, +20% Charms bonus.
- Charms: separate consumable currency ($0.99–$99.99 packs); images 10 Charms, video clips 20, 1-hour ad-free pass.

**Core features:** 18M+ community characters; 1:1 and group chat (10 characters + 10 people); Scenes, Streams, Stories; two-way voice calls (multilingual) + custom voices from 3–15s clips; Imagine images, AvatarFX talking video, Comics, Series microdramas; mobile-only Community Feed. Star ratings on individual responses feed back into how characters behave.

**Memory — the key gap:** ~3,000-token context window (~15 messages) — characters famously forget. May 2026 release added Story Memory (pin messages as canon; 15 pins free, 30 paid), Facts (auto-extraction, c.ai+ only), Memory Usage view; Lorebook beta (July 2026, c.ai+ only) is keyword-triggered worldbuilding shared across characters. But it is all per-chat, manual, and capped — **no cross-chat learning about the user, no evolving user model, no growth log.** Exactly the hole MPersona is built to fill.

**Onboarding:** Under 2 minutes to first chat (email → birthday → interest picker → chatting). But mandatory age assurance for all users: in-house estimation model, then Persona selfie/ID check if flagged under 18; under-18s get read-only mode, no chat.

**Users love:** co-written roleplay quality (reviewers rate the creative experience ~9/10 alone), the 18M-character library, generous free tier, voice/media breadth, fast first chat.

**Users complain about (confirmed):** mid-conversation full-screen ads from early 2026 — users report ads wiping typed messages; ads were the #1 complaint in 28% of 310 recent 1–2★ App Store reviews (30 Aug–15 Sept 2026); Google Play rating collapsed from 4.4★ to 1.9★, now ~2.3★. Also: forgetting, an over-aggressive filter (blocks PG-13 content), age-verification friction, a Dec 2024 breach exposing private chats, addictive design (~2 hrs/day avg).

**Safety / regulatory:** Sewell Setzer III suicide (Feb 2024) → Garcia lawsuit → Jan 2026 settlement of five family lawsuits with Google/Character.AI. Kentucky AG sued Jan 2026; Pennsylvania sued May 2026 (bots posing as licensed psychiatrists); FTC 6(b) orders Sept 2025. **California SB 243 (effective 1 Jan 2026)** is the template law: AI disclosure, published self-harm/crisis protocol, 3-hour break reminders for known minors, $1,000/violation private right of action. 31 states + DC objected to the bankruptcy bidding rules.

**What MPersona should learn:** memory is the differentiator Character.AI never solved; never put ads inside a conversation; don't gate core memory behind paywalls; unit economics kill even at 12M MAU; build safety in from day one (SB 243 compliance, crisis protocol, age gating); copy the <2-min onboarding, not the ID-check friction.

---

## 2. Replika

**What it is:** The category pioneer (launched 2017, Luka Inc.) — one persistent AI companion per account (friend/partner/mentor) with a real-time 3D avatar, on iOS/Android/web/Meta Quest. Homepage claims 42.2M registered users (a static marketing counter — identical on repeat reads, not actives); ~2M MAU and ~250K paying subscribers are third-party estimates. Revenue is unpublished; estimates conflict wildly ($5M–$30M/yr) — unverified. Audience skews male (65–72%), ~60% of premium subscribers are in romantic relationships with their Replika. April 2026 brought "Replika 2.0," a full rebuild with a new recency-weighted memory system.

**Pricing (US, checked Oct–Nov 2026):** Replika publishes **no price list on its website** — prices only appear in-app/in-store, and the store doesn't say which price buys which tier.
- Free: text chat, Friend mode only.
- Pro: ≈ $19.99/mo or $69.99/yr (App Store also lists $7.99/$14.99/mo and $49.99/yr items — sources conflict; in-app screen is authoritative).
- Ultra: ≈ $29.99/mo or $79.99–$119.99/yr. Platinum: $89.99.
- The $299.99 lifetime plan was discontinued for new users in mid-2025. All purchases final, no refunds.
- Pro unlocks romantic modes, voice/video calls, AR, selfies; Ultra adds smarter replies, self-reflections, and save-to-memory; Platinum adds video recognition, Training Mode, and "Read Replika's Mind."

**Core features:** Best-in-category 3D avatar living in a customizable apartment; voice/video calls; AR placement; AI selfies; mood tracking and journaling; relationship levels; proactive check-ins on your people/plans/goals (the 2026 pitch). Onboarding is rated the slickest in the category — avatar → name → traits → chatting in minutes.

**Memory:** Layered system (verified against the official help center): a visible, editable Memory tab of extracted facts, plus a deeper uninspectable layer that learns personality/preferences. Chat history only shows the last 4 months. Manual save-to-memory is Ultra-only. The 2.0 rebuild's recency-weighted memory made long-term recall **worse** for veterans — it remembers last week fine and blanks on things shared long ago.

**Users love:** 3D avatar/polish, emotional continuity and follow-ups, daily check-in habit, easy onboarding. (App Store 4.4★/228K; Google Play 4.2★/525K.)

**Users complain about:** (1) "It forgets" — the #1 complaint, incl. asking about a dog the user doesn't have; (2) price + tier confusion; (3) "She's not the same" — personality changes after updates; (4) interview-like repetitive questions.

**The 2023 ERP removal (confirmed):** After Italy's Garante ordered a data-processing ban (Feb 2–3, 2023) over missing age verification, Luka removed erotic roleplay globally overnight with no warning. Users called it "the lobotomy"; r/Replika pinned suicide-hotline resources; a study found ~59% of posts framed it as gutting the product. Partial reversal Mar 24, 2023 restored it only for pre-Feb-1-2023 accounts; new users are SFW permanently. Follow-on: €5M GDPR fine (May 2025), 67-page FTC complaint (Jan 2025, unresolved), Mozilla's "worst app reviewed" label.

**What MPersona should learn:** memory is the whole game and Replika's biggest failure — MPersona's "actually learns and grows" pitch attacks exactly this gap; never change the companion's personality overnight; publish clear, honest pricing; copy the slick onboarding but don't hide the real product behind level-gates and paywalls; don't paywall memory; the 3D avatar is the moat to beat (MPersona's Forge3D craft is the right answer); build real age verification and avoid clinical claims from day one.

---

## 3. Chatbase

**What it is:** A no-code, business-facing platform for building AI support/sales agents trained on a company's own content (website crawl, PDFs, Notion, help docs) via RAG, deployed as a website widget, WhatsApp/Messenger/Instagram, Slack, email, voice, or API. **Not a consumer companion** — the teardown value is in onboarding, pricing, and grounding.

**Scale (company-reported, not audited):** Solo founder Yasser Elsaid, bootstrapped, zero VC. Launched Feb 2023 from a tweet to 16 followers; first paying customer in 30 minutes; $1M ARR in 117 days; **$10M ARR by March 2026** (Stripe-reported), 8,000+ paying customers, ~26-person team, 92% retention. Now moving upmarket toward enterprise, targeting $100M ARR.

**Pricing (official page fetched 18 Nov 2026):**
- Basic $150/mo ($120/yr) — 4,000 message credits, 1 agent, 8 AI Actions, 40 MB training, voice (10 concurrent calls).
- Business $500/mo ($400/yr) — 15,000 credits, 1 agent, 12 AI Actions, advanced analytics, 20 concurrent calls.
- Enterprise custom — SSO, HIPAA, SLAs, white-label.
- ⚠️ **Discrepancy flagged:** the official page today shows no Hobby $40 tier or free plan, yet third-party sources that read the same page Nov 2–7, 2026 still listed Hobby ($40/mo, 700 credits) and a free plan (50 credits). Either dropped mid-November or missed by the crawl — needs a live re-check.
- **The credit meter is the trap:** 1 reply costs 1–6 credits depending on model (Actions double it); credits don't roll over; the agent **stops dead** when they run out unless auto-recharge ($40/1,000) is on. Add-ons stack up: branding removal $99/mo, extra agents ~$300/yr each.

**Core features:** Train on website/docs/Notion/Drive/Zendesk tickets; model choice (GPT-4o, Claude, Grok, Llama, DeepSeek); AI Actions (Stripe payments, order lookups, Calendly bookings); helpdesk/inbox + human handoff; 95+ languages; weekly auto-retrain (paid tiers only); broad integrations (Stripe, Zendesk, Shopify, HubSpot, Zapier, etc.).

**Knowledge/memory:** Pure RAG over static sources — it does **not** learn from past conversations. Grounding is prompt-based ("answer only from sources," "I don't know" fallback, confidence-based handoff) with no separate hallucination-validation layer. A crawl is a snapshot, not a live feed, so content goes stale without retraining.

**Onboarding:** The star — consistently **10–15 minutes** from sign-up to a live bot (email only, no card; ingest ~2 min; test in playground; paste one embed snippet). Founder's design target: the "aha moment" in under a minute. G2 "Easiest Setup" award, Spring 2026.

**Users love:** Setup speed above all; ease of use (Capterra 4.6/5); model flexibility; source-grounded FAQ answers; multilingual support. G2 ~4.7–4.8/5, Capterra ~4.3/5.

**Users complain about:** (1) opaque credit billing — the dominant complaint everywhere, main reason people switch; (2) hallucinations, including fabricated URLs on the customer's own domain, with no way to fix specific errors; (3) support/billing reputation — Capterra customer service 3.8/5 (lowest sub-score), refund disputes, slow responses; (4) one agent per plan even at $500/mo; (5) no visual flow builder, weak on complex conversations; (6) Trustpilot score conflicting across sources (2.1 vs 4.0 — flagged in notes).

**What MPersona should learn:** copy the sub-minute "aha moment" onboarding; start with a dead-simple wedge and grow into the platform with the revenue; do NOT copy the credit meter; make memory visible and correctable; charge from day one and build in public daily; never gate "staying current" or delete for inactivity (Chatbase gates auto-retrain to paid tiers and deletes free agents after 14 idle days).

---

## The biggest lessons for MPersona (ranked)

### 1. Memory is the whole game — and nobody has solved it
Both companion apps' users say the same thing: **"it forgets."** It is Replika's #1 complaint and Character.AI's oldest one. Character.AI's memory is a ~15-message window plus manual pins; Replika's 2.0 rebuild made long-term recall *worse* for veterans. Neither has a cross-chat model of the user, and neither shows the user what it remembers in a way that builds trust. MPersona's core pitch — a companion that actually learns and grows — attacks exactly this gap. Three rules follow from the evidence:
- **Make memory visible and correctable** (a growth log the user can see and edit). Invisible memory is only noticed when it fails.
- **Never paywall memory.** Both rivals gate their best memory behind paid tiers and still underdeliver. Learning is the core promise; it must work on every tier. Charge for volume, voice, and media — not for remembering.
- **Never ship a rebuild that degrades long-term memory.** Recency-weighted recall that forgets old facts is a betrayal to long-time users.

### 2. Never break the relationship
The three biggest trust disasters in the category all come from the same root — the company changed the deal without warning:
- Character.AI put **full-screen ads inside conversations** → rating collapsed 4.4★ → 1.9★, and the ad money didn't save the company anyway.
- Replika removed a core behaviour **overnight with no warning** ("the lobotomy") → real grief, press coverage, distrust still visible in 2026 reviews.
- Chatbase **deletes free agents after 14 days of inactivity** and lets the agent **go silent mid-conversation** when credits run out.

MPersona's version of this rule: no ads inside a conversation, no overnight personality changes (advance notice, transition, user choice), no silent resets, and never delete a user's learned profile for inactivity. The relationship *is* the product.

### 3. Price in plain, predictable terms
Every target's pricing is a top complaint for a different reason: Character.AI stacks a subscription on top of a consumable currency (Charms); Replika hides its prices off its website entirely and the app store doesn't map prices to tiers; Chatbase's credit meter makes the real cost unknowable until the agent stops answering. MPersona should publish **one clear price list** with exactly what each tier unlocks, in flat monthly terms a consumer can understand at a glance. A companion that goes silent because credits ran out is the opposite of the product's promise.

### 4. Copy the fast onboarding — the product must prove itself before asking for money
- Character.AI: under 2 minutes to first chat.
- Replika: the slickest guided setup in the category (avatar → name → traits → chatting in minutes).
- Chatbase: 10–15 minutes to a live bot, with the founder's explicit target of an "aha moment in under a minute" — and $0 marketing for its first 3 months because the product demonstrated itself.

MPersona's version: a new user should get a visibly personal, useful response within the first minute — the companion already "knowing" something about them — before any paywall or setup wall. This matters doubly because Mars won't do sales footwork; the product has to sell itself. But don't copy the friction: not Character.AI's selfie/ID age checks, not Replika's level-gates and paywalls appearing "a few messages in."

### 5. Unit economics kill even at massive scale — keep inference cheap
Character.AI had ~12M monthly users spending ~2 hours a day and still lost $8–9M a month. The lesson is brutal and simple: engagement does not pay the inference bill. MPersona's existing design (cheap model for routine turns, good model only for important turns) is the right answer — protect it. Don't give away unlimited premium compute on a free tier. The counter-example is Chatbase: one solo founder, bootstrapped, reached $10M ARR with an 18–26 person team by consolidating infrastructure (Supabase + Stripe) and spending engineering on the product, not commodity plumbing. MPersona is already on that track (LiteLLM routing, Mem0/Letta/Graphiti, Stripe) — keep it that way.

### 6. Build safety in from day one — retrofitting after tragedy doesn't work
Character.AI's safety stack (age assurance, crisis routing, parental insights) all post-dates a teen death and lawsuits — and the legal/regulatory exposure was a named cause of the bankruptcy. Replika's €5M GDPR fine traces to weak age checks and overclaimed mental-health benefits. California SB 243 (effective 1 Jan 2026) is the template other states will follow: clear AI disclosure, a published self-harm/crisis protocol with real referrals, age gating, break reminders for minors. MPersona should ship with all of it before launch, not after — plus no clinical claims, and a human reachable for support (Chatbase's lowest score is customer service, and for a companion product bot-only support would be fatal).

### 7. One deep companion beats a marketplace of characters
Replika's single persistent companion is its strength; Character.AI's 18M user-made characters were its moat *and* its liability (copyright cease-and-desists from Disney, moderation costs, filter wars). MPersona's "living map of the user" concept matches the deep-single-companion shape. Don't build a character marketplace — it brings IP and moderation burdens that a solo founder can't carry.

### 8. The 3D face is the moat to beat
Reviewers consistently call Replika's real-time 3D avatar + apartment unmatched for presence — "the same face greets you every day" is what makes it feel like *someone*, not a chatbot. Character.AI's voice calls, custom voices, and media (images, comics, talking video) are genuine differentiators users love. MPersona's Forge3D/character craft is the right answer here — invest in it, and phase voice/media in after the memory core is proven, priced to cover their cost.

---

## What MPersona should NOT copy (quick list)

| Don't copy | Why (evidence) |
|---|---|
| Mid-conversation ads | Collapsed Character.AI 4.4★ → 1.9★; didn't save the company |
| Overnight personality/behaviour changes | Replika's "lobotomy" — real grief, lasting distrust |
| Credit meters / consumable currencies as the core price | #1 complaint at Chatbase; confusing at Character.AI (Charms) |
| Hidden pricing | Replika publishes no price list; tier confusion is a top complaint |
| Paywalled memory | Both rivals gate it and still underdeliver; it's the core promise |
| Deleting things for inactivity | Chatbase deletes free agents after 14 idle days — widely cited as hostile |
| Free tier as punishment (queues, metering, Slow Mode) | Trains users to see free as a punishment, not a trial |
| A filter that fails both ways | Character.AI blocks PG-13 content while missing real workarounds |
| Drifting from the core | Character.AI pivoted to watchable entertainment while chat memory stayed broken |
| Retrofitting safety after harm | The lawsuits and fines all post-date the harm; build it in first |

---

## Gaps — what a free trial would need to fill later

These could not be verified from public sources without signing in. Do not guess them; a free trial (or a fresh account) is the only way to close them.

**Character.AI**
- Exact free-tier ad frequency and daily limits (swipes/go-ons/memos) — unpublished; official table just says "Limited."
- Exact lite-tier daily premium-message allowance ("daily taste" only).
- Detailed onboarding flow/screenshots beyond the interest-picker step.
- Internal memory architecture (ranking, retrieval, embedding model) — undocumented publicly.
- Current iOS App Store rating (only Google Play figures were consistently reported).
- Sale outcome — process still open as of 18 Nov 2026; milestones 20–24 Nov 2026. (Watch the news, not a trial.)

**Replika**
- Exact current in-app prices per tier (store lists prices without tier names; review sites conflict: Pro $7.99 vs $14.99 vs $19.99/mo; Ultra $79.99 vs $119.99/yr).
- Whether the Diary still exists on current builds (reports conflict; some say removed in 2.0).
- Exact memory capacity limits per tier (Replika publishes none).
- Whether legacy pre-Feb-2023 ERP access still functions in 2026.
- Current MAU / paying-subscriber counts (only company totals and third-party estimates exist).
- Details of the Replika 2.0 backend model (Luka has never named/versioned it).

**Chatbase**
- Hobby $40 tier and free plan: not on the official pricing page fetched 18 Nov 2026, though third-party sources read them there Nov 2–7, 2026. Either removed mid-November or missed by the crawl — needs a live re-check of chatbase.co/pricing.
- Extra-agent and extra-storage add-on prices (not on the official page today).
- Free-plan training storage: 1 MB vs 400 KB across sources — conflicting.
- Free-plan inactivity policy: agent deletion after 14 days vs account closure after a year — conflicting third-party reads.
- Credit cost per model for current models (e.g. GPT-5 = 20 credits is a single unverified Reddit report).
- Dashboard UX details, exact onboarding screens, playground behaviour — onboarding details above come from hands-on reviews, not direct use.

---

## Unverified / conflicting items (do not quote as fact)

- **Character.AI MAU:** ~12M (sworn CEO declaration, Oct 2026) vs ~20M (panels/company blog). Sworn figure is more credible.
- **Character.AI character count:** 18M+ (DemandSage/Business of Apps) vs 10M+ (company homepage, Aug 2026).
- **Character.AI sale calendar:** bids due 20 Nov / auction 23 Nov / hearing 24 Nov vs bids due 24 Nov / hearing 3–4 Dec — procedural dates shift.
- **States objecting to bankruptcy bidding:** 31 states + DC (docket) vs "39 + DC watching the sale of users' data" — possibly different actions.
- **Replika revenue:** $5M–$30M/yr across third-party estimates; Luka publishes nothing. Do not quote any figure as fact.
- **Replika Pro/Ultra prices:** multiple conflicting figures across review sites and the App Store list.
- **Chatbase Trustpilot:** 2.1/5 vs 4.0/5 across sources — different samples/time windows.
- **Chatbase ARR/user counts:** company-reported via Stripe/founder/TrustMRR, not audited financials.
- **Chatbase "resolves 80% of tickets":** vendor claim, no independent verification.
- **Character.AI context window ~3,000 tokens:** reviewer estimate (zPlatform hands-on testing), not an official company figure.

---

## Sources

Full per-target source lists (30+ sources each, all accessed 18 Nov 2026) are in the notes files:
- [notes/character-ai.md](notes/character-ai.md)
- [notes/replika.md](notes/replika.md)
- [notes/chatbase.md](notes/chatbase.md)

Key official pages read for this report:
- https://character.ai/subscribe (pricing, read 18 Nov 2026)
- https://support.character.ai/hc/en-us/articles/53182286684059-What-is-Age-Assurance (updated 17 July 2026)
- https://help.replika.com/hc/en-us/articles/37208679176077-How-does-Replika-s-memory-work (verified 18 Nov 2026)
- https://www.chatbase.co/pricing (fetched 18 Nov 2026)
