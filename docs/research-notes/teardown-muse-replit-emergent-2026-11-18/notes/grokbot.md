# Grok Bot Teardown — xAI's Always-On Agent App

**Researched:** 2026-11-18 · **Sources:** public only (docs, pricing pages, reviews, news, forums). No sign-ups, no accounts, no decoding anything.
**Product:** Grok Bot ("Grokbot") — xAI's always-on agent app. **NOT** the same as Grok chat, the @grok account on X, Grok Build (coding agent), or Telegram/Discord Grok bots.

---

## 1. What it is, in one paragraph

Grok Bot is xAI's "AI teammates" product: you create named Bots, give each one a job (inbox triage, research, outreach, reporting), and each Bot works on a persistent cloud computer with a real browser, filesystem, and terminal. Bots sign in to your apps, keep working after you close your laptop, run Routines on a schedule or on events (Slack, GitHub, email, webhooks), message each other, and hand work off. Launched in beta **August 11, 2026**. Built by xAI with Cursor — you sign in with a Cursor account and the Bots' computers run in Cursor's cloud. (SpaceX acquired xAI in Feb 2026 and Cursor in Aug 2026; the company now publishes as SpaceXSI / SpaceXAI in some places — sources use xAI, SpaceXSI, and SpaceXAI interchangeably.)

**Growth:** ~418,000 weekly users by Sept 14, 2026 (Bloomberg, Sept 22, from a company presentation at a London event); 800,000 **paid** weekly users in early October per SpaceX president Gwynne Shotwell on the Oct 20 Q3 earnings call ("more than doubling over the last month"). Musk called it "the fastest growth of a product that I've ever seen in my life."

**Platforms:** desktop apps for macOS, Windows, Linux; iPhone (iOS 18+), iPad, Android (9+); web at grok.com/bot. Note: the web version is more limited — Routines there can only start on a schedule; the app adds email-triggered routines.

---

## 2. What Grok Bot does best (capabilities users actually love)

1. **Named teammates, not a chat window.** Each Bot has a name, one job, its own chat, and its own memory. You message it like a colleague. ~50 Bots per account (practical limit per docs); up to 6 Bots per group chat.
2. **Persistent cloud computer.** One always-on Linux machine per account with Chrome, a shared `/workspace`, and a terminal. Bots keep files, browser sessions, and logins between runs — work continues after you close the app. **Key correction to the brief:** it is ONE computer per account, shared by all Bots (each Bot gets its own screen), not one computer per Bot. xAI's FAQ: "The computer is assigned per user, not per Bot."
3. **Routines — scheduled + event-triggered work.** A routine tells one Bot when to run a job. Triggers: schedule (including hourly), Slack message/mention/reaction, GitHub PR events, Linear, Sentry, PagerDuty, email to the Bot's address, webhooks (POST to a per-routine URL with a key). Only new activity counts — events before the trigger existed don't fire it. Limits (v0.75.5, Oct 23): all routines together up to 300 runs/hour, each routine up to 200/hour.
4. **Email as an interface.** Since Oct 9, 2026 (changelog v0.70.2, Oct 11), each account can claim one address at **mail.grokbot.com** (`yourname@mail.grokbot.com`), shared by all Bots. Bots can receive, read, search, and send mail; sign up for services and grab verification codes; collect receipts; run a routine the moment mail lands (filter by sender or domain; plus-aliases like `+receipts` route to separate routines). No inbox view, no new-mail notifications — mail is read by asking a Bot or via a routine. Mail from routines waits as a draft until the user presses Send. On Cursor teams, Agent Email is off by default until an admin enables it.
5. **Skills + "Teach a task."** A skill is a saved recipe (steps, decision rules, output format, approval boundaries), shared across all your Bots from one private library; Marketplace offers packaged skills. "Teach a task" (desktop-only, gradual rollout): do a browser workflow once while the Bot watches (up to 10 min recorded screen activity, no mic), and it drafts a skill for review. Reviewers call this the most compelling part of the product.
6. **Plugins / MCP.** Connectors (Gmail, Google Calendar/Drive/Sheets/Docs/Slides, Slack, Notion, Zoom, X) installed from a Marketplace; plugins are account-wide — every Bot can use every installed plugin. OAuth tokens stay on Cursor's backend, never reach the computer. MCP servers supported (allowlist is Enterprise-only). Composio is available as a plugin (1,000+ apps).
7. **Bot-to-Bot coordination.** Bots message each other, share group chats, hand off tasks. Because they share the computer, a handoff carries files and browser sessions — the next Bot doesn't log in again. Team Bots (public beta Sept 28, 2026, Teams/Enterprise): one shared Bot for a whole team, shared files/apps/plugins/credentials/skills, each user keeps separate conversations and memories.
8. **Draft cards + approval cards + Auto Review.** Emails/Slack messages show up as draft cards (Send or Discard). Sensitive steps stop for an approval card (Allow once / Always allow / Deny). Auto Review is a separate review model that checks shell commands, plugin calls, computer use, automation writes, and subagent launches — but does NOT check memory writes or most settings changes. Approvals triggered by unattended work expire after ~10 minutes. Human-only steps (passwords, 2FA, CAPTCHAs, payments) come back to the user via a computer-takeover card. Since Oct 7, a Bot shows a reconnect card instead of guessing when signed out of an app.
9. **Per-Bot memory that compounds.** Each Bot keeps stable preferences, facts, and summaries of past work, kept separately per Bot. Docs warn memory is "not a substitute for an authoritative source." **Gap: no documented way to view, edit, or clear a Bot's memory.** Duplicating a Bot does not copy its memory or history.
10. **Model routing (no picker).** xAI routes each task to what it calls the best backend model — Musk said Oct 7 this includes Claude Opus 5.5 (and per one source, Midjourney, Suno, other APIs); a fast version of Grok 4.8 reportedly handles most routine Grok Bot requests. **There is no model picker** — users cannot choose or see which model is working. As of Oct 11, neither the docs nor the changelog named the third-party models.
11. **Voice.** Bots can be messaged by typing, dictation, or voice chat, and can send voice memos.
12. **@bot on X.** Tagging @bot on X forwards a post to the user's main Bot (not available in every region).

---

## 3. How it works, in plain terms (architecture as publicly described)

- **One persistent Linux computer per account** (runs in Cursor's cloud), with Chrome, a shared `/workspace` filesystem, and a terminal. Every Bot on the account shares it; each Bot gets its own screen; one Bot runs one computer-use task on its screen at a time.
- **Bots** are named agents with a job description, their own conversation, and their own memory. You create one by describing the job in chat.
- **Plugins/connectors** are the preferred path into apps (API-level, more reliable than clicking). Where no plugin exists, the Bot uses the computer's browser (computer use) — clicking and typing like a person.
- **Skills** are reusable how-to recipes; **Routines** are when-to-run rules (schedule or event trigger) attached to one Bot.
- **Approvals/Auto Review** sit between the Bot and consequential actions.
- **Sign-in:** Cursor account. Billing through Cursor. Download from x.ai/bot.
- **Limits:** ~50 Bots/account (practical), 6 Bots per group chat, routines 300/hr total / 200/hr each.
- **Not available** for accounts based in Australia, the UK, the EU, Iceland, Liechtenstein, or Norway (per one source citing docs — could not independently verify against the docs themselves).

---

## 4. Pricing (as of Nov 2026; prices changed several times — treat as a snapshot)

- **No standalone Grok Bot subscription.** It is bundled.
- **Launch (Aug 11, 2026):** beta for SuperGrok Heavy ($300/mo), Cursor Ultra ($200/mo), Cursor Teams Premium ($120/seat/mo). Expanded Aug 26 to SuperGrok, SuperGrok Plus, SuperGrok Heavy, Cursor Pro, Pro+, Ultra, Teams Standard/Premium. Enterprise launched Sept 3 with a free two-week trial. A limited free trial was announced Aug 21.
- **Current (since Oct 12, 2026):** new customers buy **The X Subscription** — one plan for Grok, Cursor, and X:

| Plan | Monthly | Annual | Usage vs Plus base | Grok Bot? |
|---|---|---|---|---|
| Free | $0 | — | — | No |
| Plus | $8 | — | 1x | No |
| **Premium** | **$30** | $300 (~$25/mo) | 4x | **Yes** |
| **Super** | **$100** | $1,000 (~$84/mo) | 15x | **Yes** |
| **Ultra** | **$200** | $2,000 (~$167/mo) | 50x | **Yes** |

Prices are USD list prices before tax. Team seats match the same per-seat prices. Legacy Cursor/SuperGrok subscribers keep Grok Bot on their old plans.

- **Usage model — the part users hate most:** one **weekly usage pool per paid seat, shared across Grok (Chat, Imagine, Voice, Bot) and Cursor** — Grok Bot gets no separate allowance. xAI publishes pool size only as a multiple of the Plus base (4x/15x/50x); **no absolute number (tokens, tasks, minutes) is published anywhere.** Different activities draw different amounts. When the pool empties, further use is paid from prepaid top-up credits ("additional usage credits"). Usage is shown only as a percentage on grok.com/dashboard.
- **Nov 1–2, 2026 throttling event:** Over Halloween weekend users woke to weekly usage jumping from ~50% to 100% overnight. Musk replied on X (Nov 1, 20:34 UTC): *"The cost of serving Grok Bot was unsustainably high relative to revenue."* TechCrunch headlined it "Elon Musk throttles Grok Bot limits" (Nov 2). No official announcement of what changed or by how much; no new limit figures published; no reset offered at the time. (Later, on ~Nov 16, the official @bot account posted "We've reset weekly limits for all Grok Bot users. Enjoy!" — a one-off reset, not a changed allowance.) Users called it a "bait and switch." This is the same unit-economics trap that killed Character.AI — and a warning for MPersona: **keep inference cheap or the business dies at scale.**
- **Cost reports from users:** "Burning through $30 in 1 day for normal usages is absurd" (r/grok); 42% of a week's pool consumed on day one by a six-Bot business; 23% in 3 hours in one report. xAI's own routines docs warn an hourly schedule or a Slack trigger on a busy channel "can use a week of usage in a day."

---

## 5. What users love and hate

### Love
- **Onboarding is the smoothest in the category.** One reviewer built ~12 working Bots in 8 hours on Aug 14 (chief-of-staff, research, Gmail, Slack, travel) and called it "the first consumer-grade multi-agent workspace he would hand to a nontechnical person." A Reddit user called setup "a breeze."
- **It actually does recurring work while you're away.** "Grok Bot is awesome! I get updates on the stock market, my to do list, waiting tasks, etc. TLDR: Get it, try it, its amazing." (r/grok)
- **Teach-a-task by demonstration** — reviewers single it out as the most compelling feature.
- **Desktop and mobile genuinely the same product.**
- "Grok Bot itself is excellent, and I use it every day to run my business." (Trustpilot)
- A YouTube walkthrough of 10 updates drew ~290,000 views; commenters rank it above Dots and Duet.

### Hate / complaints
- **Usage costs and opaque limits (the #1 complaint).** Weekly pool burns fast, no published allowance, meter was broken at launch (showed 48% as 0%), no spend cap, no dry-run mode. The Nov 1–2 tightening without explanation damaged trust.
- **Reliability (beta rough edges).** "Model provider is overloaded" errors, stuck agents, slow computer, daily Chrome profile resets, browser crashes, sites blocking cloud browsers / CAPTCHAs, Bots looping in conversation with each other, GitHub auth failing on iOS. One Cursor Ultra subscriber called it "nearly unusable."
- **Shared computer = no security boundary (structural, not a bug).** All Bots share one computer, its files, browser sessions, and logins. xAI's own docs say separate Bots are NOT a security boundary. A staff-confirmed incident: the shared computer got stuck and took every Bot down with it. One reported incident of an agent posting bank details to company Slack (Business Insider, via a comparison piece).
- **No model picker, undisclosed router.** Users can't choose or see which model backs a Bot. @DaveShapi (839 likes on X) said he deleted Grok Bot again, citing "the dumbest approach to tasks and refusal to say which model backs it."
- **Memory you can't manage.** No way to view, edit, or clear a Bot's memory; no way to prune ever-growing context; Auto Review doesn't check memory writes.
- **No real audit log.** No queryable org-wide audit view beyond per-Bot transcripts and the last ~20 routine records (reported by Daily Dose of Data Science, unconfirmed by xAI).
- **Trust in the vendor** was the loudest objection in the launch thread (Hacker News) — about the company, not the software.
- **Grok vs Grok Bot confusion in reviews:** Trustpilot's grok.com page mixes Grok chat complaints (censorship, $2,100 annual plan access loss, $50/day auto top-up) with Grok Bot reviews. Several "Grok Bot" complaints there are actually about Grok chat/video generation. Treat Trustpilot sentiment as contaminated unless the review names Grok Bot specifically.
- **Not for regulated work:** no published HIPAA coverage; unusable if the org runs Cursor Legacy Privacy Mode.

### Verdicts from reviewers
- superapp.dev: worth trying for recurring browser-heavy work if you start narrow/read-only and approve anything consequential.
- cellcog.ai (a competitor — disclosed): "worth trying on one valuable, reversible workflow, and much harder to justify subscribing to on its own."
- continuumcode.ai: "the smoothest onboarding in the always-on agent category" but "not yet worth buying a plan for."
- grokbotschool.com: "worth a small, careful trial."

---

## 6. What MPersona should pull in or rebuild (ranked)

MPersona's gaps: real tool use, memory that grows, visible growth, research-first answering, voice, posting, billing, onboarding, pricing. Grok Bot is a *work* agent for businesses; MPersona is a *personal companion* for the general public. The pieces below are ranked by fit for a personal companion, not by how impressive they are for office work.

### Tier 1 — pull in now (directly fills a gap)
1. **Routines: scheduled + event-triggered work.** The single biggest pull. A companion that *does things on its own* — morning briefings, bill reminders, weekly summaries, check-ins — is the difference between a chatbot and a companion. Rebuild: a routine engine (schedule + triggers: time, email, webhook, calendar) with per-routine run caps and a visible "what ran and what it did" log. Grok Bot's caps (300/hr total) and its warning that a busy trigger "can use a week of usage in a day" are the cost lesson: default routines to cheap, batched, and visible.
2. **Persistent workspace (one per user).** A durable place where the companion keeps files, notes, and state between sessions — the companion's "desk." MPersona already has SQLite + Mem0; the Grok Bot lesson is to make the workspace *visible and browsable* to the user, not a hidden backend. **Do NOT copy the shared-computer flaw:** MPersona is one companion per user, so per-user isolation is natural — but if MPersona ever adds sub-agents/personas, scope each one's credentials and files (Grok Bot's "all Bots share everything" is its worst design decision).
3. **Draft + approval cards for anything that leaves the machine.** Every outbound action (message, post, email, purchase) shows as a draft the user can Send/Discard, and sensitive steps stop for Allow/Deny. This is the trust mechanism that lets an always-on agent act without scaring people — and it directly answers Mars's core wound ("agents that lie, waste money, do things behind my back"). Auto Review (a second model checking tool calls before they run) is worth copying as a cheap safety layer.
4. **Skills: saved recipes, shareable across the companion.** "Save what we just did as a skill" turns one-off wins into permanent capability — this is literally MPersona's "gets smarter every day" promise made concrete. A visible skill library the user can see, name, and delete is also a *visible growth* mechanism (gap #3).

### Tier 2 — pull in soon (high value, needs adaptation)
5. **"Teach a task" by demonstration.** For a general-public product, showing beats typing. A phone-first version: the user does a task once in-app (or narrates it) and MPersona saves it as a skill. This is the onboarding superpower — Grok Bot reviewers call it the most compelling feature, and it fits MPersona's "first chat in under 2 minutes" lesson from the companion teardown.
6. **Email as an interface (give the companion its own address).** A MPersona address the companion can read lets users forward things to it ("forward me the receipt"), lets it sign up for things, and lets routines trigger on mail. Adapt for consumers: receipts, order tracking, appointment confirmations, school emails — the admin that eats 25–44s' time. Keep Grok Bot's guardrails: drafts wait for Send, filter by sender/alias, auth checks on senders.
7. **Named teammates / personas — adapted as "modes," not coworkers.** For a personal companion, don't clone the office roster. Instead: one companion with named modes/hats the user can summon ("Planner," "Writer," "Money Watcher") — each with its own memory slice and routines, sharing the one workspace. This borrows Grok Bot's naming/role clarity (people bond with named things) without the business framing. Each mode's memory must be *viewable and editable* — the thing Grok Bot fails at.
8. **Per-Bot-style memory with a visible, editable profile.** Grok Bot's memory (stable preferences, facts, summaries of past work, kept per Bot) is the right shape. MPersona should do it better: show the user what the companion remembers, let them edit/delete it, and show a growth log. This is the anti-default differentiator — Grok Bot hides memory; MPersona should display it.

### Tier 3 — learn from, don't copy
9. **Model routing without a picker — DON'T copy the secrecy; DO copy the routing.** Routing each task to the best/cheapest model is smart economics (small model for routine work, big model for important turns — already MPersona's plan). But hiding which model is working is a trust killer. MPersona should route *and say so* ("used the fast model for this, saved you $X").
10. **Pricing lesson: one clear flat price, published limits, no shared-pool surprises.** Grok Bot's bundled pricing ($30 entry) and opaque shared weekly pool produced its worst backlash — users burning a week's allowance in a day, a silent tightening, "bait and switch" accusations. MPersona should do the opposite: one flat price, limits stated in plain numbers (tasks/day or minutes), a visible meter, and a spend cap. The Character.AI lesson repeats here: **unit economics must work at $30/mo or the product dies.**
11. **Onboarding: first value in minutes, not setup screens.** Grok Bot's smoothest-in-category onboarding (12 working Bots in 8 hours for a reviewer; "a breeze" for a Reddit user) is the standard to beat. MPersona's onboarding should get the user to a first *done task* — not a first chat — in under 2 minutes.
12. **Bot-to-Bot handoffs — adapt as internal sub-agents, invisible to the user.** The general public doesn't want to manage a team; they want one companion that quietly delegates. Keep the handoff machinery internal.

### Explicitly do NOT pull in
- Shared computer with no boundary between agents (security flaw; also the single point of failure that took all Bots down).
- Undisclosed model router with no picker.
- Opaque usage pool with no published numbers and no spend cap.
- Memory with no view/edit/clear path.
- No audit log.

---

## 7. Timeline (verified dates)

| Date | Event |
|---|---|
| 2026-02 | SpaceX acquires xAI (~$250B valuation) |
| 2026-08-11 | Grok Bot beta launches (SuperGrok Heavy, Cursor Ultra, Cursor Teams) |
| 2026-08-14 | SpaceX completes $60B acquisition of Cursor |
| 2026-08-21 | Limited free trial announced; access expansion |
| 2026-08-26 | Access expanded to SuperGrok / Cursor Pro / Pro+ / Teams tiers |
| 2026-08-29 | X connector added |
| 2026-09-03 | Enterprise launch, free two-week trial |
| 2026-09-14 | ~418,000 weekly users (Bloomberg, Sept 22) |
| 2026-09-28 | Team Bots public beta (Teams/Enterprise) |
| 2026-10-07 | Musk names Claude Opus 5.5 among routed models; slide decks, X search/monitor, Shopify added |
| 2026-10-09 | Bot email addresses (mail.grokbot.com) launch (changelog v0.70.2, Oct 11) |
| 2026-10-12 | The X Subscription launches; Grok Bot included from Premium ($30) |
| 2026-10-20 | Shotwell: 800,000 paid weekly users (Q3 earnings call) |
| 2026-10-23 | v0.75.5: routines cap 300/hr total; saved logins/cards/contact info |
| 2026-11-01 | Musk: serving cost "unsustainably high relative to revenue" (X reply, 20:34 UTC) |
| 2026-11-02 | TechCrunch: "Elon Musk throttles Grok Bot limits" |
| ~2026-11-16 | @bot posts a one-off weekly-limit reset for all users |

---

## 8. Flags: unverified / conflicting / confused sources

- **"One computer per Bot" vs "one per account":** the brief said each Bot has its own computer. Docs and every careful reviewer say ONE computer per account, shared by all Bots, each Bot on its own screen. The brief's version is wrong; xAI's own FAQ settles it.
- **Company name:** sources call the maker xAI, SpaceXSI, SpaceXAI, and SpaceX interchangeably after the Feb 2026 SpaceX–xAI merger and Aug 2026 Cursor acquisition. The product site is x.ai/bot; docs are docs.x.ai/grok-bot. Don't treat the name variants as different companies.
- **Grok Bot vs Grok chat confusion is widespread.** Trustpilot's grok.com reviews mix Grok chat (censorship, video generation, annual-plan access loss) with Grok Bot; several "Grok Bot" complaints there are really about Grok chat. Also distinct: @grok on X, Grok Build (coding agent), Telegram/Discord Grok bots. Only claims tied to the Bot app / x.ai/bot / docs.x.ai/grok-bot are used above.
- **User numbers are company-fed.** Bloomberg's 418K came from a company presentation; the 800K paid-weekly figure is from SpaceX's own earnings call, with "paid weekly users" undefined. Treat as directional, not audited.
- **Nov 1–2 "throttling":** Musk's quote is confirmed; that limits were *cut* is an interpretation (TechCrunch headline + user reports of usage jumping 50%→100%). xAI published no announcement and no new figures. The claim "limits were cut by half" for legacy plans rests on one user's report of private Cursor support answers — unverified.
- **Third-party models (Claude Opus 5.5, Midjourney, Suno):** Musk named Claude Opus 5.5 on Oct 7; as of Oct 11 neither docs nor changelog named any third-party model. Midjourney/Suno appear in only one secondary source.
- **"Built with Cursor" vs "runs on Cursor":** docs say computers run in Cursor's cloud and sign-in/billing go through Cursor; whether Cursor co-built the product or hosts it is described both ways. Operationally it is Cursor infrastructure.
- **Availability exclusions** (AU/UK/EU etc.) come from one secondary source; not verified against official docs.
- **The @bot one-off limit reset (~Nov 16)** is reported by one source (aq.dev) citing an X post; not independently confirmed.
- **Several sources are AI-generated SEO pages** (some disclose it, e.g. x.yrzhe.top notes "no record shows a human reviewer checked them"). Where a claim appears in only one such page, it is flagged above or omitted. Core facts (launch date, pricing tiers, shared computer, email, routines, Nov 1 quote) are corroborated across multiple independent sources including Bloomberg, TechCrunch, earnings-call transcripts, and docs-derived references.

---

## Sources

- xAI / Cursor official (cited via secondary sources; docs at docs.x.ai/grok-bot/*, help at cursor.com/help/grok-bot/*, product page x.ai/bot, pricing docs.x.ai/x-subscription/pricing)
- https://superapp.dev/blog/grok-bot-review-vs-claude-codex
- https://everpod.ai/guides/what-is-grok-bot
- https://www.ayautomate.com/blog/grok-bot-xai-ai-agents-explained
- https://crosswalk.to/agents/grok-bot
- https://www.paralect.com/stack/grok-bot
- https://swanbase.co/en/blog/grok-bot-pricing-hermes-openclaw-comparison/
- https://goldie.agency/grok-bot-email/
- https://theagentoperators.com/blog/grok-bot-email/
- https://aisuccesslabjuliangoldie.com/blog/grok-bot-routines/
- https://primo.ai/wiki/Grok
- https://grokbotschool.com/grokbot-review/
- https://cellcog.ai/blog/is-grok-bot-worth-it/
- https://continuumcode.ai/guides/grok-bot-review/
- https://au.trustpilot.com/review/grok.com (contaminated: mixes Grok chat + Grok Bot)
- https://www.last30.ai/r/a7d4240c-7094-41ac-b27b-64dbd4046d77
- https://twitterapi.io/blog/grok-bot
- https://botplainly.com/2026/10/19/grok-bot-pricing/
- https://aq.dev/guides/grok-bot-usage-limits/
- https://www.molted.cloud/en/blog/grok-bot-credits-usage-limits
- https://www.learnvideoai.com/grok-bot
- https://www.swarchitect.net/en/grok-bot-usage-limits-cost-2026-11/
- https://theindependentai.com/hype-or-fact/grok-bot-usage-limits-musk-serving-costs
- https://aiinews.tech/en/technology/elon-musk-throttles-grok-bot-limits-due-to-unsustainably-high-costs-7a5f6383 (TechCrunch story syndicated)
- https://github.com/orionarchitekton/orion-skills/blob/HEAD/skills/grokbot/references/capabilities.md (docs-derived capability reference, read 2026-09-27)
- https://www.aimodelwaddle.com/grok-bot
- https://composio.dev/content/guide-to-frok-bot
- https://theagentlog.com/agent/grok-bot/
- https://www.unga.news/reports/grok-bot-topped-800-000-paid-weekly-users-two
- https://getairefs.com/blog/grok-statistics/
