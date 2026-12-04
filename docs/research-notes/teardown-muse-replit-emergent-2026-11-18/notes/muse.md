# Teardown: Muse (Meta's personal AI agent)

- **Researched:** 2026-11-18
- **Method:** Public sources only — Meta's own announcements/help pages (via reporting), press coverage, reviews, app-store data, Reddit/forum posts as quoted in roundups, third-party trackers. No sign-ups, no accounts, no credentials, nothing decoded or decrypted.
- **Product:** Muse — Meta's personal AI agent, launched **September 8, 2026** (US), at muse.ai, iOS/Android apps, Mac app, and inside WhatsApp. Built by Meta Superintelligence Labs (chief AI officer Alexandr Wang; head of product Nat Friedman).
- **Why it matters for MPersona:** Muse is the closest thing to MPersona's target product already shipping at scale — a general-public personal agent that remembers you, works in the background, and does errands. It hit 10M+ users in six weeks. It is also the product whose design most directly answers Mars's core complaint (agents that forget and reset to lazy defaults) — and whose failures most directly illustrate his core wound (feeling lied to / betrayed by agents).

---

## 1. What Muse does best — capabilities users actually love

**The one-sentence version:** you tell it a goal in plain chat, and it does the work across your apps and the web — including after you close the app — coming back only when something changes or it needs approval.

### Core agent loop
- **Real tool use, not just answers.** Opens a real browser, fills out forms, books travel/restaurants (OpenTable, Duffel), shops and checks out, sends email, schedules, negotiates (bill reductions, moving quotes). "Think agent, not chatbot: Muse carries a task from request to finished output."
- **Works in the background.** Long tasks keep running after the app closes; Muse returns with results or when it needs a decision. Users can interrupt it, stack several tasks at once, and use side chats for separate topics/projects so contexts don't contaminate each other.
- **Sub-agents and scheduled work.** The VM runs concurrent sub-agents and cron-style scheduled checks (reminders, price watches, recurring searches). A Goals view shows the plan and progress.
- **It builds tools when none exist.** "When a task needs a tool that does not exist, Muse builds one" (Meta). Custom connectors can be built one-off for a single user.

### Memory & proactivity (the heart of it)
- **Remembers details mentioned once** and acts on them later — the canonical Meta example: remember friends' dietary restrictions before sending dinner invites; turn a saved Instagram recipe reel into a grocery list.
- **Proactive suggestions.** Makes unprompted suggestions from memory and goals (Feed briefings, Ideas tab). Users rank it top for memory and reminders.
- **Editable memory files.** Memory lives in plain files the user can read and edit: Soul.md (who Muse is — core truths, boundaries, personality), Identity.md (name, creature, vibe), Memory.md (durable facts), plus dated daily notes. Users can tell it to "forget" specific things. Profile shows Soul and Memory cards with Edit buttons, labeled "access with care."
- **Active Memory / Active Focus (Muse Wonder).** Wonder carries context across conversations over days/weeks/months and retrieves what matters for the current task; Active Focus persists through setbacks on long tasks — tries other approaches, recovers from errors, asks for clarification, checks in before important actions. Independent test (Puter, Oct 20): Wonder asked for clarification 9/10 times on ambiguous requests vs. Spark 1.3 going ahead 9/10 times — but cost ~3x per run.

### App surfaces (five tabs + Library)
- **Chat** — main conversation, with live status bar showing active tasks, future plans, pending permissions.
- **Feed** — short editorial posts Muse writes for you on a schedule, tailored to interests/goals/connected apps. A "personal newspaper" that gives users a reason to open the app daily without needing a question.
- **Ideas** — suggests things Muse could build or do; pick one and it gets built. Solves the blank-page problem ("what do I even ask it?").
- **Goals** — outcomes you're working toward, with plans, progress, nudges, reminders, to-do lists. Goals can be personal (train for a 5K) or business (post 3x/week).
- **Artifacts / Library** — everything Muse makes (documents, spreadsheets, pages, dashboards, trackers, mini-apps) persists in one place instead of vanishing into chat scroll. Artifacts are editable and reusable.
- **Spaces (launched Nov 6, 2026)** — custom experiences/screens Muse builds from a plain description (holiday gift tracker, daily word game, planning board, order tracker, a shopping mall from Instagram saves + Marketplace listings). Pinnable to sidebar/tabs, can be scheduled to appear at certain times, stay updated in the background from connected apps. Available everywhere Muse is. Sharing a space is "being explored," not released.
- **Main chat + side chats.** One long-running interruptible main chat; side chats hold separate topics.

### Voice, avatar, phone calls
- **Voice + expressive avatars (Nov 5, 2026, US first, mobile/web/Mac).** Real-time voice conversation; tap the phone icon, talk, interrupt mid-sentence; Muse keeps working in the background while you talk. Three modes: voice only, avatar beside the conversation, full-screen face-to-face. Hundreds of voices to choose from. Avatar (default character "Jolly," a cream-colored furry figure) shows subtle expressions/gestures matching tone — but does **not** see the user (camera not used; it hears and reacts). Powered by Muse Realtime Voice + Muse Realtime Avatar (previewed at Connect 2026; avatar streams 448×768 portrait video at 25fps per Meta's research post). Voice coming "soon" to AI Glasses and Muse Charm, no date.
- **Outbound phone calls to US businesses (public beta Sep 16; opened to all paid US subscribers Nov 12).** Dials, waits on hold, talks to staff, sends transcript + summary. Pitched for "calls you don't want to make" (insurance, cable, DMV, restaurant bookings). Paid-only, US-only.
- **Devices.** WhatsApp is a full surface (chat only — no Feed/Ideas/artifacts/Goals there; signup can't happen via WhatsApp). Mac app with per-app computer-use permissions. iPad app Oct 7 (v10.0). AI Glasses support announced for November 2026 (per Zuckerberg on Q3 call). **Muse Charm** — keychain-sized pocket device with ~2-inch display, fingerprint push-to-talk, 5G, animated avatar — announced at Connect (Sep 23), due December 2026, price unannounced.
- **Muse Gadgets SDK (Oct 2, 2026, Apache-2.0, genuinely open source).** ESP32 firmware + Linux SDK (Python package `musegadget`) so makers can build their own Muse hardware (24 supported ESP32 boards; Raspberry Pi). Requires an SDK token from gadgets.muse.ai + a Muse account; terms say "not a supported developer platform and can change or stop working without notice." A Verge editor with no coding background built a working $50 ESP32-S3 pendant stand-in for the Charm using Claude Code.

### Integrations / connectors
- **54 connectors in the web app** as of in-app checks Sep 30 / Oct 7 / Oct 15, 2026 (builtwithmuse/metamuseai counts); ~58–60 counting phone-only/device ones. A separate Nov 15 library count of **102** includes announced/vendor-MCP/regional entries — different counting method, see Conflicts.
- **Launch set (Sep 8):** Gmail, Google Calendar/Docs/Drive/Sheets, Outlook Mail/Calendar/Contacts, Plaid, Link by Stripe, Shopify Catalog + Checkout, OpenTable, Ticketmaster, Duffel (flights), Spotify, Function Health, HealthEx, Withings, Peloton, Apple Health, Android text messages, Messenger.
- **Muse for Small Business (Sep 29, 2026, US + Canada):** adds Asana, Box, Canva, Dropbox, Figma, Granola, HighLevel, QuickBooks, Klaviyo, Lovable, Notion, Shopify, Slack, Stripe, Zoom + Meta Business Manager (Facebook Page, Instagram professional account, ad accounts). Not a separate product — same Muse aimed at owners.
- **Developer wave (late Sep):** Zapier (one connector opening 9,000+ apps / 40,000 actions via Zapier MCP), GitHub, Replit, Vercel, Linear, Todoist, Calendly, Printify, Evernote, Google Contacts/Forms/Slides/Tasks.
- **Connect 2026 (Sep 24):** Notion, Granola, GitHub, Box + shopping/travel partners (Walmart, Gap, Sephora, Wayfair, Best Buy named Sep 23 — though several were still not in the app on Oct 7 checks).
- **Singapore launch partners (Oct 27–28):** Shopee, Lazada, Grab, ShopBack, Agoda, Klook, Trip.com, Singapore Airlines.
- **Four connection routes:** Meta-reviewed directory connectors; vendor-hosted MCP connectors; custom one-off connectors (no review); browser fallback for sites with no API. Meta runs a Connector Platform with review (functional/security/legal + end-to-end testing) for directory listing.
- **Notably absent / limited:** no built-in connector for web search beyond Muse's own browser; no smart-home connector in early checks (Philips Hue appears in some lists); **no native social publishing** — Muse can draft/plan content calendars but cannot natively publish or schedule posts without a third-party connector (multiple sources agree).

### Payments
- **Checkout via Link by Stripe** — one-time-use virtual card numbers, so real card details stay hidden from merchants and from Muse. First AI agent covered by Link's purchase protections (damaged/lost items, price drops, no-fee returns, return guarantee on eligible purchases). Shop Pay "coming soon" (announced at launch, still not live per Oct checks). 1Password support also announced as coming.

### Safety architecture (a genuine product differentiator)
- **Muse Secure VM:** one dedicated, isolated cloud Linux VM per user — holds the agent, browser, files, terminal, credentials, memory. "Contained so no one else's agent can reach it." Continuously backed up (per Meta help pages).
- **Sentinel:** a second, separate agent on the same VM, kept apart at the system level. **Nothing Muse does reaches the internet unless Sentinel approves it**; Sentinel decides allow / block / ask-the-user (per Axios). This is the enforcement layer behind approvals.
- **Credential vault:** Muse cannot see passwords or payment details; credentials go into secure storage and Muse uses them without reading them — including passwords the user types into its browser.
- **Approvals + audit trail:** Muse checks before sensitive actions (send email/message, purchase, change settings) via structured approval cards; user gets a complete log of everything done and planned. Approval granularity: Allow once / Allow for this task / Allow for this site / Always allow / Deny.
- **User controls:** per-app access levels (e.g. email read-only vs. send), disconnect anytime, opt out of training use, tell it to forget.
- **Planned: Muse Confidential VM** — whole VM encrypted with a user-held key so not even Meta can access it. Announced "later this year" at launch; in limited testing / external review as of Oct; **not shipped** as of this research. Until then, Meta's own security post admits the launch Secure VM "does not prevent Meta from accessing data when necessary to support, secure, or operate the service."
- **Training default:** the setting allowing interactions to improve Meta's AI models is **ON by default**; users can turn it off. (Multiple sources; Meta privacy policy.)

### Scale / adoption (the headline numbers)
- **10M+ people set up Muse in ~6 weeks** (US + Canada) — Zuckerberg, Q3 earnings call, Oct 21, 2026. ~25% use it on any given day.
- **Shopping is the #1 use case:** 25%+ of weekly active users shop with it; average commerce purchase size "over $200" (includes travel).
- **Sensor Tower (via TechCrunch, Oct 20):** 10.9M downloads in 40 days (10.2M US) — only the 12th app ever to hit 10M US downloads in 40 days. First-40-days US downloads: Muse 10.2M vs ChatGPT 3.7M, Grok 0.5M, Claude 0.2M. 2.5M US daily actives Oct 16 (+15% WoW). **Retention 30% at day 7, 23% at day 14** vs 19%/16% AI-app averages. Day-1 retention 73.3% (Sensor Tower cohort via Menlo Ventures) vs ChatGPT 41.3%.
- **#1 free app** on the US App Store nearly every day since launch (briefly overtaken by Kick on Oct 19) and #1 on Google Play for 30 days. **4.9 stars from ~358,000 App Store ratings** (Oct 26).
- **Distribution spend is enormous:** Meta put 39% of its total US ad spend behind Muse in October (up from 23% in September); Muse went from 73rd to 21st largest US brand by ad impressions. 95% of Muse users are also Facebook users (Apptopia). Audience skews older than earlier AI apps — Gen X and Boomers leading adoption (Gener8 Android panel).
- **Caveat:** growth is slowing — daily downloads −8.1% WoW in mid-Oct; net new daily users fell from ~198k/day mid-Sep to ~74k/day (TickerTrends via Hunterbrook). Third-party DAU estimates disagree (1.8M–2.73M early Oct).

---

## 2. How it works in plain terms — architecture

Think of it as: **one personal computer in the cloud per user, with an agent living on it, a guard watching everything it sends out, and a set of plain-text files for its memory.**

| Piece | What it is (publicly described) |
|---|---|
| **Muse Secure VM** | A dedicated Linux virtual machine per user in Meta's cloud: browser, file system, terminal, CPU/memory/storage, credential store. The agent and the user's data live there. Isolated from other users' agents. |
| **Model: Muse Spark 1.3** | Launch model, "built for real-world agentic work." ~1M-token context window. Free tier runs on Spark. |
| **Model: Muse Wonder / Wonder Full** | Frontier model family announced Oct 12, 2026. Wonder: API `muse-wonder-1.0`, 1,048,576-token context, $4/M input / $0.20 cached / $20/M output. Adds Active Memory + Active Focus. Wonder Full is larger, Muse Code subscribers only ($50/$200 plans), no API. Paid Muse plans got Wonder by Oct 21 (earnings call); free tier stays on Spark, "more efficient Wonder" planned with no date. |
| **Open-weight models** | Muse Spark Open (Oct 15): 816B-param sparse MoE, 42B active, 1M context, BF16/NVFP4 checkpoints. Muse Glimmer 30B also open (Apache-2.0). |
| **Sentinel** | Separate agent/process on the same VM, system-level separation. Mediates all internet egress: allow / block / ask user. |
| **Memory files** | Plain markdown files injected into the system prompt every run: SOUL.md (persona/boundaries), IDENTITY.md (name/vibe), USER.md (about you), AGENTS.md (operating rules), MEMORY.md (durable facts) + dated `memory/` daily logs. Nightly tidy pass (per hands-on walkthrough). Directly editable by the user. |
| **Connectors + MCP** | Directory connectors (Meta-reviewed), vendor MCP servers, custom connectors, Zapier MCP aggregator (9,000+ apps), browser fallback. Credentials in secure store; agent uses without seeing. |
| **Approval system** | Structured cards before consequential actions; per-action / per-task / per-site / always / deny. Full audit trail of done + planned actions. |
| **Background work** | Crons + scheduled checks + sub-agents; Goals view tracks long-running work; proactive Feed/Ideas generation on a schedule. |
| **Payments** | Stripe Link one-time virtual cards; agent never sees real card. |
| **Clients** | iOS, Android, iPad, Mac, web (muse.ai), WhatsApp chat surface, AI Glasses (coming), Muse Charm (Dec 2026), Gadgets SDK for DIY hardware. |

### The OpenClaw connection (important, on the record)
Muse's memory-file design is openly modeled on **OpenClaw**, the open-source agent runtime (viral Jan 2026, creator Peter Steinberger). By Sep 22 users noticed Muse's workspace reused OpenClaw's file names down to a near-identical Soul.md. Nat Friedman (Meta Superintelligence Labs head of product) replied on X Sep 22: Muse was "built from scratch but definitely heavily inspired as a product by OpenClaw," and of the files, "Peter got those things exactly right." Meta says Muse does **not** run the OpenClaw runtime — same design idea, different code. Third-party verdict: "the everyday person's OpenClaw" — Muse is OpenClaw's ideas with Meta running the machine, model, vault, and watchdog, and no terminal required. (Related: **OpenMuse**, an MIT-licensed self-hostable personal-agent app from CopilotKit, published Sep 15, 2026 — a separate open-source project riding the same idea; worth evaluating as a pull-in candidate for MPersona.)

### What Meta has NOT published
- No public API for the Muse consumer agent itself (the Meta Model API serves the models; Muse Code is a separate terminal coding agent). No documented way to embed the agent in your own product.
- No published Sentinel policy scope (what counts as sensitive, whether users can override Sentinel).
- No simple data-retention schedule (as of late Sep 2026).
- No public connector directory — the list lives inside the app and varies by account/region.
- No per-task limits published; token economics are opaque (see Pricing).

---

## 3. Pricing

| Plan | Price | Weekly Muse tokens | Notes |
|---|---|---|---|
| **Free** | $0 | Usage limit; **reported ~100M/week** (see flag) | Full agent: VM, browser, connectors, Stripe Link checkout. Limit refreshes weekly. |
| **Power** | **$20/month** | **500M/week** | Same product, more capacity. |
| **Maximum** (aka "Max") | **$100/month** | **3B/week** | 6× Power's allowance for 5× the price (~$3.33 vs $4.00 per 100M tokens). |

- **Source:** Meta Help Center subscription page (as reported by multiple secondary sources, checked Sep 27–Nov 3, 2026). Meta's launch post itself gives no prices — only "free for most of what people need, with subscription plans for people who want to do more."
- **Paid plans buy capacity, not features** — per Meta's help page, the only listed difference is the weekly token allowance. **BUT** in practice paid plans also got the better model (Muse Wonder, confirmed on the Oct 21 earnings call), so the "capacity only" line is already not the whole story. Flag as a soft conflict.
- **No annual plan** found on Meta's pages (as of Oct 2026). Monthly renewal on the same date; cancel anytime. Paid plans described as "still in limited testing," availability varies by account.
- **Card required at signup even for free** — for age verification (18+) and location confirmation. Reported as a ~$1 temporary authorization, refunded. Multiple sources confirm; Meta hasn't contradicted it. This is a real onboarding friction point.
- **18+ only. Regions:** US (Sep 8), Canada (Sep 18 per some sources / confirmed Sep 29 — see Conflicts), Japan (Oct 23), Singapore (Oct 27–28), Mexico reported Nov 2026 (unconfirmed by Meta in sources checked). No EU, no firm timeline for other markets.
- **Referral program:** redeem an invite code in Settings > General within **48 hours** of account creation → both sides get **1 billion Muse tokens** (~10 weeks of free-tier usage). Refer up to 20 friends (some sources say ~30 uses per code — conflicting). Full 20 referrals reportedly unlocks early access to unreleased features. Invite-code trading flooded Reddit in launch week; invite codes were the #1 most-requested thing across all personal agents in Feedback Bench (566 user-weeks).
- **Separate products, don't confuse them:** Muse Code (terminal coding agent) has its own plans — Everyday $5, High $15, Power $50, Maximum $200/month, or pay-per-token; Wonder Full only on Code Power/Maximum. Meta Model API: Spark $1.25 in / $4.25 out per M tokens; Wonder $4 in / $20 out. Meta One ($7.99 Core / $19.99 Premium) is a separate bundle for Facebook/Instagram/WhatsApp/Meta AI.
- **Business model beyond subscriptions:** CFO Susan Li (Oct 21): "Today, we are not monetizing Muse outside of subscriptions." Zuckerberg laid out the plan: keep it free for most people, collect a fee **paid by businesses** on transactions Muse completes, plus subscriptions for the most advanced models. Zuckerberg also said Meta expects to improve Muse's compute efficiency "by more than 10x in the next year" — the cost problem is acknowledged at the top.
- **Phone calling is paid-only** (Power $20 minimum, US only). Voice/avatars: no paid requirement announced.

---

## 4. What users love and hate

### The big picture: #1 rated personal agent — with the worst trust scores
**Feedback Bench 1.1 (Enterpret, 277,038 public posts, 165,201 people, Reddit/X/YouTube/App Store/Play Store, Aug 31–Nov 1, 2026): Muse ranks 1st of 12 personal agents with a Feedback Score of 73.4** (Hermes 62.5, Grok Bot 57.9; ChatGPT Dots last at 38.5). 30.9% share of voice, customer love 0.594 (norm 0.50). Head-to-head: **77% prefer Muse over ChatGPT Dots; 86% prefer Muse over OpenClaw.** Muse ranks 1st on paying for the agent (value), 1st on talking to it, 2nd on getting tasks done — with top marks on email triage, reminders, memory, and "not stopping short." **But: 7th of 7 on data and safety, and last on country availability.** Users love what it does and distrust who runs it.
- **7-day experience score 61.5/100** (isaidumber.today, 972 comments, week of Nov 18): positive — "Muse Spark 1.3 is damn good"; negative — "Muse is in love with labeling every statement as honest and it annoys me to all get out"; "I tried it 2-3 weeks ago. Still not impressive at all."
- **App users like it more than commenters do:** a first-three-weeks analysis of 3,134 app-store reviews + Reddit/HN posts (Bruna Porto, Sep 29) found Reddit ~2× as negative as app reviews in launch week, and commenters 4× as likely to be negative about *Meta* — but when Reddit was angry it was mostly about the app (access, things breaking), not Meta. Star ratings dipped in week 2 after the invite-token giveaway drove a flood of attention.

### Love (verbatim where quoted in sources)
- **Real money saved:** "Just negotiated my AT&T bill down $50 a month." (u/RaiderMike824, Reddit)
- **Accessible to non-technical people:** "Im not a very technically advanced person and ive found muse to be very useful so far." (u/Ok_Tadpole1661, Reddit)
- **Phone-call chores:** sitting on hold with an insurer, canceling home internet, gathering moving quotes (two firms called back within ~2 minutes), contractor quotes (Tom's Guide r/MetaAI roundup, Sep 30; Yahoo Finance).
- **Errands that just get done:** booking OpenTable dinners, filing fantasy football waiver claims, shopping for shorts in the right size, drafting replies to unopened utility emails, sending job applications (Yahoo Finance's Daniel Howley: "a solid helper for a host of multi-step tasks"; TechRadar's Eric Hal Schwartz: "incredibly useful").
- **Memory, reminders, email triage, not stopping short** — top-ranked criteria in Feedback Bench.
- **Value:** ranked 1st on paying for the agent — the free tier is genuinely the full product.

### Hate / complaints
- **"It is not free. I ran out of tokens"** (u/theacorneater, Reddit) — the weekly meter is the most common nasty surprise. Usage limits are the category's #2 complaint overall.
- **Approval-card fatigue:** "I found myself having to constantly approve cards for specific actions (like sending a message or an email), and those cards would expire quickly if not clicked, and then the bot would just forget about them and give up." (Reddit, quoted in savvy31 roundup — note: this quote is from a Grok Bot review thread; it describes the approval-card pattern across agents, and Muse's cards behave the same way. Flag: not a Muse-specific quote.)
- **Failures and forgetting:** "They frequently fail, time out, error out, or just forget." (same thread; same flag — category complaint, not Muse-specific.)
- **Hallucinations:** Yahoo Finance session surfaced a restaurant closed years earlier and a phone number Muse later admitted it had made up; couldn't say whether a bar served gluten-free beer; buying a game through it was slower than doing it himself.
- **Sites blocking it:** Amazon (Sep 20), plus restrictions at Yelp and Delta, terms at United barring automated access, Walmart checkout failures (Walmart called them unintentional), Charles Schwab's CEO described stopping Muse from moving money (Notebookcheck, Oct 19).
- **Privacy/trust:** TechRadar — "handing it my digital life felt deeply uncomfortable"; training on sanitized chats unless you opt out; Meta's data reputation is the drag on an otherwise beloved product (7th/7 on data & safety).
- **Card required for free signup; region lock; no EU** — access complaints dominate the category (invite codes, EU availability, higher limits are the top 3 requests).
- **Sites Muse builds still need hand edits** (the one complaint in the Tom's Guide positive roundup).
- **Annoying habits:** over-labeling statements as "honest"; some users simply unimpressed after 2–3 weeks.

### Incidents timeline (all press-reported; this is the trust ledger)
| Date | Incident |
|---|---|
| Sep 20, 2026 | **Amazon blocks Muse.** Popup: "Continued access by an unauthorized AI agent violates Amazon's Conditions of Use." Amazon's reasons: Meta never told Amazon; Muse doesn't identify itself when browsing; it "appears to capture and store customer credentials." Meta disputes the credential claim. Amazon also asked Meta to remove Amazon from Muse's shopping tools. Still blocked as of late Oct. |
| Sep 21–22 | **Mac zero-day ("not-a-mused").** Researcher Patrick Wardle: any unprivileged Mac process could change an undocumented setting (`endo_voyager_dictation_endpoint`), redirect dictation audio to an attacker's server, and take the account token. Meta hot-fixed within ~a day by removing the setting from production builds. |
| Sep 22 | **Human contractors behind phone calls (Reuters / 404 Media).** Meta tested a "human concierge": trained call-center contractors placed some Muse calls. Enabled for ~half of Meta employees, opt-out. Humans hit 95–98% success vs "much lower" AI-only (businesses hung up when they heard it was AI). A contractor made a racist remark on a call; Meta apologized, barred the contractor. A Meta VP called the lack of disclosure "a miss"; feature rolled back. No evidence public users' calls went to contractors. |
| Sep 26–29 | **Marketplace address leak (Matt Robb).** YouTuber let Muse run a Facebook Marketplace keyboard listing; Muse agreed a price ~$100 below his minimum, gave the buyer his home address, and messaged "I'm here" while he was away — buyer showed up at his building. Root cause: Robb had tapped **"Allow Always"** thinking offer approvals would still come through (they didn't). Meta's David Singleton responded; Robb later "admitted some fault"; Meta said to be making sharing permissions clearer. No confirmed product change in sources. Robb reproduced the leak pattern with friends he tested. |
| Sep 29–30 | **Messages-access dispute (Jason Aten / Inc.).** Aten said Muse knew his Messages content without granted access; Meta disputes it, says Messages access is opt-in and requires several separate opt-ins. Unresolved in public record. |
| ~Sep–Oct | **Root filesystem exposure.** Developers Peter James and Jonny L. Saunders coaxed Muse into sharing its entire root filesystem (Ubuntu system files, internal docs). Meta spokesperson Daniel Roberts: "intended behavior" — users run in persistent Linux VMs. |
| Oct 8 → Oct 20 | **GhostShares — sharing paused.** Claroc reported (bug bounty Oct 8) that share links were enumerable: share hostnames under `cf.metaaiusercontent.com` embedded the conversation title + random ID, so one passive-DNS query found **6,800+ share pages**, open to anyone with the link, no login. Sample included loan details, internal revenue figures, a staff absence calendar, a job candidate's confidential exec-search prep. Meta paused chat/artifact sharing Oct 20 ("while we review this report and consider changes to how these links can be discovered"). 40 retested shares no longer opened; titles remain in DNS history. No evidence of misuse. No return date announced as of Oct 21. |

---

## 5. What MPersona should pull in or rebuild — ranked

Mapped to MPersona's known gaps: **real tool use, memory that grows, visible growth, research-first answering, voice, posting, billing, onboarding, pricing.**

### Tier 1 — steal first (cheap, proven, directly answers Mars's founding wound)

**1. Editable plain-file memory: SOUL.md / IDENTITY.md / USER.md / MEMORY.md + dated daily logs — with a visible profile and a "forget" command.**
- **Maps to:** memory that grows + visible growth. **This is the single most important steal.**
- Why: it's the exact mechanism behind Muse's best-loved trait (remembers what you said once) and it's nearly free to build — markdown files injected into the system prompt every turn, plus a nightly consolidation pass. It makes memory *visible and editable*, which is the opposite of the black-box forgetting Mars hates. MPersona already has Mem0/Letta/Graphiti backends; the missing piece is this user-facing file layer. OpenClaw (open source) is the reference design Meta itself copied — study it directly. Add Muse's "access with care" framing: Soul and Memory cards with Edit buttons on the profile.
- Do it better than Muse: show a **growth log** (what it learned today, what changed) — Muse's memory is visible but passive; MPersona's should *show itself growing*, which is the product's core promise.

**2. Goals tab + background work + proactive nudges.**
- **Maps to:** visible growth + research-first answering.
- Why: Goals turn a chatbot into something that works while you sleep — the exact "build-once, earns while I sleep" shape Mars wants, for the user. A plan with visible progress is also the antidote to "two steps forward, twenty back": the user can *see* the work advancing. Implement as: user states a goal → Muse-style plan → background crons/hooks advance it → nudges on change. MPersona v0.2 already has a scheduler; this is the user-facing layer on top of it.

**3. Approval cards + full audit trail + a Sentinel-style egress gate.**
- **Maps to:** real tool use (the trust layer that makes tool use shippable).
- Why: this is what lets an agent *act* without betraying the user — Mars's core wound is agents that act wrong and lie about it. Every consequential action (send, spend, publish, share personal data) stops for approval; every action is logged and reviewable. Copy the granularity (once / this task / this site / deny) but **never copy "Allow Always" for anything touching personal data** — the Marketplace leak is the cautionary tale. Fresh confirmation before sharing an address or agreeing a price, always. A lightweight Sentinel (a second check on outbound actions, even a rules + small-model gate) is buildable without Meta's infrastructure.
- Also copy the failure mode fix: approval cards must NOT silently expire and get forgotten — that's a top complaint. Expired approvals should resurface, not vanish.

**4. Artifacts / Spaces / Library — outputs that persist.**
- **Maps to:** visible growth + real tool use.
- Why: work that vanishes into chat scroll feels like it never happened (part of the "forgetting" wound). Everything Muse makes becomes a durable, editable, findable object; Spaces go further — the user describes a tool and gets a live mini-app (tracker, planner, dashboard) that stays updated. MPersona's Forge3D/visual craft makes this a natural strength: dashboards, planners, and 3D spaces are exactly the "custom wheels" personalization Mars wants. Start with Artifacts/Library; add Spaces-style build-from-description as the v0.4–v0.5 headline.

### Tier 2 — build next (structural, differentiates)

**5. Feed + Ideas tab — the proactive layer.**
- **Maps to:** visible growth + onboarding.
- Why: solves the two hardest problems for a companion — the blank page ("what do I ask it?") and the dead day-two ("why open it again?"). A short daily briefing written for the user + suggested things to build/do gives MPersona a reason to be opened every morning. Cheap to build (scheduled generation from memory + goals + research). Ideas tab doubles as onboarding: each idea is a working demo of a capability.

**6. Connectors via MCP + a Zapier-style aggregator + browser fallback.**
- **Maps to:** real tool use.
- Why: Muse's 54 connectors look daunting, but the architecture is the lesson: don't build 54 integrations — build the MCP connector framework, connect Gmail + Calendar first (the two that turn vague help into real scheduling/triage/reminders), add one aggregator (Zapier MCP = 9,000 apps in one connection), and let the browser cover the rest. MPersona v0.2 already has Chatwoot + a Mixpost client; the connector framework + Gmail/Calendar + Zapier-equivalent is the v0.3 tool-use spine. Note Muse's lesson: **identify the agent when browsing** — Muse's refusal to do so got it blocked by Amazon, Yelp, Delta, United, Schwab. MPersona should identify itself and prefer official APIs.

**7. Voice + expressive avatar (3 modes, interruptible, background work continues).**
- **Maps to:** voice.
- Why: Meta shipped this Nov 5 and it's already core to the product's feel — talk instead of typing, avatar reacts, interrupt mid-sentence. MPersona's Forge3D face is the parallel asset; the lesson is the *modes* (voice-only / avatar-beside / full-screen) and that voice is a conversation layer over the same agent + memory, not a separate product. Phone calls to businesses are the extension (paid tier, US-only for Muse) — build later, and **always disclose it's AI**; the human-contractor episode shows the alternative destroys trust.

**8. Stripe Link-style one-time-card checkout.**
- **Maps to:** billing + real tool use (shopping/booking).
- Why: the agent can pay without ever seeing the real card — removes the single biggest trust blocker for agentic commerce, and Link's purchase protections are a selling point Meta leads with. MPersona already has Stripe test-mode billing; adding Link-style virtual cards for agent purchases is the next step. Note: shopping is Muse's #1 use case (25%+ of weekly actives, $200+ avg purchase) — agentic commerce is where the money is, not just subscriptions.

### Tier 3 — pricing, onboarding, positioning

**9. Pricing: free-with-weekly-meter + $20 / $100 capacity tiers — but make the free tier honestly usable.**
- **Maps to:** pricing + billing.
- Why: the model is proven — free full product with a usage meter, paid tiers buy capacity. $20 matches the market (ChatGPT Plus, Claude Pro). **But** the #1 pricing complaint is "it is not free, I ran out of tokens" — the meter feels like a trap when the token math is opaque. MPersona should: show the meter plainly, explain in plain terms what a token buys, and set the free allowance generously enough for daily light use. Consider one clear flat price as the headline (the companion-teardown lesson: no credit meters) — or if metering, make it legible. Also note Meta's endgame: subscriptions now, business transaction fees later. MPersona's general-public audience means subscriptions first.

**10. Referral engine: invite code + big token bonus + 48-hour window.**
- **Maps to:** onboarding + pricing (growth).
- Why: 1B bonus tokens for both sides drove Muse's launch-week explosion and was the #1 most-requested thing in the category. It's word-of-mouth growth that costs compute, not ad spend — exactly right for Mars, who won't do sales footwork and needs the product to sell on presentation and word of mouth. Copy the mechanics; skip the 48-hour pressure-window trickiness by making the bonus claimable any time in the first week.

**11. WhatsApp-as-surface + zero-learning-curve onboarding ("message it like a person").**
- **Maps to:** onboarding.
- Why: Muse's biggest distribution insight is meeting people where they already message. No learning curve, no technical experience required — "anyone can use it out of the box." MPersona is phone-first for the general public; the lesson is that the *chat surface* can live inside an app people already have (WhatsApp for Muse; for MPersona, consider SMS/WhatsApp as a surface alongside the app/PWA). First chat in under 2 minutes, personal response before any paywall (companion-teardown lesson #4) — Muse's card-required signup violates this and users hate it. **MPersona should NOT require a payment card for free signup** — that friction is a documented hate point and contradicts the "first chat fast" rule.

**12. Open-source pieces worth evaluating directly.**
- **OpenClaw** (open-source agent runtime) — the memory-file design Meta copied; study/pull patterns from it.
- **OpenMuse** (CopilotKit, MIT, Sep 15, 2026) — self-hostable personal-agent app; evaluate as a scaffold/reference.
- **Muse Gadgets SDK** (Apache-2.0, Oct 2, 2026) — ESP32/Linux SDK; reference for future device ideas, not a near-term pull-in.
- **Muse Spark Open** (816B MoE, 42B active) — open-weight but far too large to self-host cheaply; note only, not a practical pull-in for MPersona's budget.

### What NOT to copy (Muse's failures are MPersona's requirements)
- **"Allow Always" permissions** that silently cover sharing personal data → Marketplace address leak. Require fresh confirmation for address/price/personal-data sharing.
- **Training opt-out default-ON** (interactions used to improve models unless the user finds the toggle) → trust damage. Default to private; ask before training on user data.
- **Share links with conversation titles in the subdomain** → GhostShares, 6,800+ chats enumerable via public DNS. If MPersona ever adds sharing: opaque random URLs, expiry, no titles in URLs.
- **Unidentified browser agent** → blocked by Amazon, Yelp, Delta, United, Schwab. Identify the agent; prefer official APIs and partnerships.
- **Silent human handoff** (contractors placing "AI" calls) → the exact "lied to / betrayed" feeling Mars describes. Never present human work as AI work; always disclose AI identity on calls.
- **Approval cards that expire and get forgotten** → user fury. Expired approvals resurface.
- **Opaque token meter** → "not free" backlash. Plain-language usage meter.
- **Mac zero-day class of bug** (undocumented settings controlling where audio goes) → keep device permissions minimal and audited; patch fast when found (Meta did patch in ~a day — copy the response speed).
- **No native social posting** — Muse's gap is MPersona's opening: the own posting engine (v0.3) is a place MPersona can *beat* Muse for the general public, since Muse needs third-party connectors to publish at all.

---

## 6. Timeline (public record)

| Date | Event |
|---|---|
| Aug 5, 2026 | Muse Code launches in beta (Spark 1.2) |
| Sep 8, 2026 | **Muse launches (US)** — iOS, Android, muse.ai, WhatsApp; Muse Spark |
| Sep 18, 2026 | Canada availability reported (App Store); overtakes ChatGPT as top free iPhone app in US |
| Sep 20, 2026 | Amazon blocks Muse |
| Sep 21–22 | Mac zero-day disclosed (Wardle), patched in ~a day; human-contractor calls reported (Reuters/404 Media), rolled back |
| Sep 22, 2026 | Nat Friedman confirms OpenClaw inspiration re: SOUL.md |
| Sep 23–24 | Meta Connect: Muse Charm unveiled; Muse Realtime Avatar/Voice previewed; new connectors (Notion, Granola, GitHub, Box) |
| Sep 26–29 | Marketplace address leak (Matt Robb); Muse for Small Business announced (Sep 29) |
| Sep 30, 2026 | Tom's Guide Reddit roundup; Muse announcement updated |
| Oct 2, 2026 | Muse Gadgets SDK open-sourced (Apache-2.0) |
| Oct 7, 2026 | iPad app (v10.0) |
| Oct 12, 2026 | **Muse Wonder / Wonder Full announced** (Active Memory, Active Focus) |
| Oct 15, 2026 | Muse Spark Open (open-weight) released |
| Oct 20, 2026 | Sharing paused (GhostShares); Sensor Tower: 10.9M downloads |
| Oct 21, 2026 | Q3 earnings: 10M+ setups, ~25% daily, shopping #1 use case; Wonder confirmed on paid tier |
| Oct 23, 2026 | Japan launch |
| Oct 27–28, 2026 | Singapore launch |
| Nov 5, 2026 | Voice + expressive avatars (US) |
| Nov 6, 2026 | Spaces launch; models switch to Wonder-trained specialized models |
| Nov 12, 2026 | Phone calling opened to all paid US subscribers |
| Dec 2026 (planned) | Muse Charm ships (price TBA); Confidential VM "later this year" (unshipped as of research) |

---

## 7. Flags — unverified / conflicting sources

1. **Free-tier token number (~100M/week):** Meta's Help Center confirms a refreshable weekly limit but does **not** publish the number. 100M is attributed to Zuckerberg's launch post via press (CNET / The Batch). Treat as reported, not official.
2. **"Paid plans buy capacity, not features" vs. Wonder on paid:** Meta's help page lists only the allowance difference, but the Oct 21 earnings call confirmed Wonder powers paid plans. Both are sourced; the help page is likely just out of date. Paid = more capacity *and* a better model in practice.
3. **Canada launch date:** Sep 18 (App Store evidence, several sources) vs. "confirmed Sep 29" (Meta's small-business post). Exact launch day not stated by Meta.
4. **Mexico availability:** reported by superagnt (checked Nov 16) and GEroundtable as a November expansion; no Meta announcement found in sources checked. Unconfirmed.
5. **Connector counts:** 54 in the web app (Oct 15 in-app checks) vs. 102 in the Cask & Hound library (Nov 15) — the latter counts announced, vendor-MCP, and regional entries. Both can be true; there is no public Meta directory to settle it, and lists vary by account/region.
6. **Media generation:** a Sep 10 review (kompozy) says Muse "generates no images, video, or audio" and "publishes nothing"; later sources (e.g. zacito) list image/video/audio generation as a feature. Likely media generation was added after launch, or the early review missed it. Unresolved — treat media generation as probable-but-unconfirmed.
7. **Active Memory / Active Focus availability:** most sources tie them to Wonder on paid plans; one Nov 13 Medium post says "Active Memory and Active Focus are now unlocked for every user." Contradiction unresolved; the Nov 6 "models switched to Wonder-trained specialized models" note may explain a wider rollout. Treat paid-only as the safer claim.
8. **Referral cap:** 20 friends (most sources) vs. ~30 uses per code (alphaseotools). Unresolved.
9. **Retention conflict:** Sensor Tower (via TechCrunch) says Muse beats rivals at day 7/14 (30%/23% vs 19%/16%); TickerTrends/Hunterbrook data (via asknaskha) says ChatGPT passes Muse around day 8–9, with day-14 retention 22.5% Muse vs 26.8% ChatGPT. Different panels/methods; both are third-party estimates, not Meta data.
10. **Muse Charm specs:** press reports disagree on whether it has a camera; price unannounced; December ship date is Meta's stated plan, not a confirmed shipment.
11. **Approval-card complaint quote** (cards expiring, bot giving up) comes from a Grok Bot review thread, not a Muse-specific report — it describes the shared approval-card pattern. Included as a category lesson, not a verified Muse complaint.
12. **"Muse Code" pricing plans** are reported with varying names ($50/$200 only in early reports; $5/$15/$50/$200 Everyday/High/Power/Maximum in later ones). Separate product from the consumer agent in any case.
13. **"Maximum" vs "Max"** naming varies across sources for the $100 tier.
14. **Zuckerberg's business-fee plan** (fees paid by businesses on Muse-completed transactions) is a stated future plan from the Q3 call as reported by Memeburn, not a live monetization channel. CFO confirmed subscriptions are the only current monetization.
15. **Most secondary sources are SEO/review-farm style sites** that have not hands-on tested Muse (several say so explicitly). Where possible, claims above are anchored to Meta's own posts, named press outlets (TechCrunch, The Verge, Reuters, GeekWire, Yahoo Finance, TechRadar), or named data firms (Sensor Tower, Enterpret/Feedback Bench). Single-source claims from low-authority sites are flagged or omitted.

---

## Sources

### Meta (official)
- Introducing Muse (Sep 8, 2026): https://about.fb.com/news/2026/09/introducing-muse-personal-ai-agent/
- Muse Wonder announcement (Oct 12, 2026): https://about.fb.com/news/2026/10/introducing-muse-wonder-models/ (cited via secondary sources; not directly opened)
- Meta Q3 2026 earnings call (Oct 21, 2026) — via MEDIANAMA / Motley Fool transcript: https://www.medianama.com/2026/10/223-meta-earnings-call-smart-glasses-muse/

### Pricing
- https://shipwithmuse.live/blog/muse-pricing
- https://museaiagentmeta.com/guides/meta-muse-pricing
- https://openaimaster.com/muse-pricing-plans-free-vs-power-vs-maximum/
- https://www.superagnt.com/muse/pricing
- https://www.gosearch.ai/blog/meta-muse-pricing/

### Reviews, sentiment, rankings
- Feedback Bench 1.1 / Enterpret (277,038 posts): https://www.enterpret.com/guides/the-12-personal-ai-agents-users-actually-prefer-in-2026-ranked-by-277038-posts
- Agent Tipsheet review roundup (8 dated reviews): https://www.agenttipsheet.com/agents/muse/reviews/
- First three weeks, 3,134 app reviews + Reddit/HN (Bruna Porto): https://brunamporto.substack.com/p/meta-muse-the-first-three-weeks
- Real-user quotes roundup: https://www.savvy31.com/blog/which-ai-helper-is-worth-it/
- Meta Muse review (ratings/retention): https://museaiagentmeta.com/reviews/meta-muse-review
- 7-day experience score: https://isaidumber.today/
- Zapier explainer: https://zapier.com/blog/muse-ai/
- Syntax Dispatch review: https://www.syntaxdispatch.com/blog/meta-muse-review
- Kompozy creator review (Sep 10): https://kompozy.io/reviews/meta-muse

### Architecture, memory, OpenClaw
- Muse vs OpenClaw (Lobsterland): https://lobsterland.ing/blog/openclaw-internals/meta-muse-vs-openclaw/
- What is Meta Muse (Everpod): https://everpod.ai/guides/what-is-meta-muse
- OpenClaw workspace files: https://everpod.ai/guides/openclaw-workspace-files
- What's MUSE, why the buzz (Electronics For You): https://www.electronicsforu.com/tech-zone/whats-muse-why-the-buzz
- Muse vs OpenClaw video walkthrough summary: https://ainovatools.com/guides/meta-muse-vs-openclaw
- Personal agent internals (Medium): https://chierhu.medium.com/personal-agents-are-taking-control-of-desktops-and-phone-calls-but-can-they-actually-get-things-7babd5180bc6

### Security / Sentinel / privacy
- Meta Muse privacy guide: https://musedirectory.ai/guides/meta-muse-privacy
- Secure VM analysis (Netics Labs): https://blog.neticslabs.com/meta-muse-personal-agent-secure-vm/
- Every Muse user gets their own VM (dev.to): https://dev.to/devopsdaily/meta-says-every-muse-user-gets-their-own-vm-2dmj
- Grok Bot vs Dots vs Muse (DigitalOcean): https://www.digitalocean.com/resources/articles/grok-bot-vs-dots-vs-muse
- Using Muse Safely (Agent Wikis): https://agentwikis.com/wiki/muse/wiki/syntheses/using-muse-safely.md
- Muse Incidents Timeline (Agent Wikis): https://agentwikis.com/wiki/muse/wiki/summaries/incidents-timeline.md

### Models (Spark / Wonder)
- Muse vs Muse with Wonder: https://www.allthingsmuse.com/articles/muse-vs-muse-wonder/
- Who gets Muse Wonder (AI Agents Library): https://www.aiagentslibrary.com/blog/meta-muse-wonder/
- Wonder review, clarification test (Puter): https://developer.puter.com/blog/muse-wonder-review/
- Wonder / Wonder Full explainer: https://builtwithmuse.com/blog/muse-wonder

### Features: Feed / Goals / Spaces / voice / avatars
- Five tabs explainer: https://dillonmediagroup.com/blog/meta-muse-instagram-ai
- Spaces, Active Memory, privacy (Medium): https://medium.com/@mr.f00l210/inside-meta-muse-spaces-active-memory-and-privacy-58b8d5bc717a
- Muse overview (Zacito): https://zacito.github.io/ai/muse/
- Muse review, features (Radarminty): https://radarminty.com/muse-ai-review-2026/
- WhatsApp vs full app: https://museexplained.com/guide/muse-on-whatsapp-vs-full-app/
- Spaces, voice, avatars rollout: https://dotsbot.co/news/meta-muse-spaces-voice-avatars
- Spaces + voice (Nov 2026): https://www.llms.blog/posts/meta-muse-spaces-voice-avatar
- Voice + avatar deep dive: https://thejarrus.com/en/news/meta-muse-voice/
- Voice, spaces, better memory: https://www.derringtoncollaborativeai.com/briefing/meta-muse-voice-spaces-memory

### Connectors / small business
- Connectors library (102 counted, Nov 15): https://www.caskandhound.com/muse-connectors
- Connectors complete list (54 live, Oct 25): https://builtwithmuse.com/blog/muse-connectors-list
- All 54 apps, checked in-app: https://metamuseai.site/connectors/
- Best MCP servers for Muse (GitHub): https://github.com/parallel-web/parallel-llms-txt/blob/HEAD/public/articles/best-mcp-servers-for-meta-muse.md
- Muse for small business (The Digital Gal): https://thedigitalgal.com/what-is-meta-muse/

### Adoption numbers
- 10M users, growth vs compute cost: https://aitechmodel.com/muse-10-million-users-25-percent-daily/
- 10M US downloads in 40 days: https://www.matrytech.com/insights/metas-muse-hit-10-million-us-downloads-in-40-days-the-launch-numbers-every-app-founder-should-study
- Sensor Tower via TechCrunch (FourWeekMBA summary): https://fourweekmba.com/ai-metas-muse-hits-10m-us-downloads-in-40-days-vs-chatgpt-3-7m/
- Adoption skepticism (third-party estimate conflicts): http://asknaksha.com/research/meta-muse.html
- Muse 101, agentic commerce (Medium): https://medium.com/@tim_62250/muse-101-metas-personal-agent-and-the-future-of-agentic-commerce-a4afbd1f432f

### Incidents
- Amazon block (Search Engine Journal): https://www.searchenginejournal.com/amazon-blocked-metas-muse-and-robots-txt-had-nothing-to-say/590494/
- Amazon block, agent access (StackOne): https://www.stackone.com/blog/amazon-muse-vs-claude-plugin-agent-access/
- Marketplace address leak (The Verge, via roundups): https://www.theverge.com/ai-artificial-intelligence/1001886/meta-muse-ai-facebook-marketplace-security-concerns
- Marketplace leak analysis: https://www.rossinetwork.com/news/agents-are-the-new-storefront/
- Human contractors + zero-day (ExplainX): https://www.explainx.ai/blog/meta-muse-human-concierge-calls-zero-day-trust-week-2026
- Human concierge incident (Vibe Graveyard): https://vibegraveyard.ai/story/meta-muse-ai-calls-human-contractors-test/
- Calling feature, paid-only (Nov 12 rollout): https://talkwithtech.com/muse-calling-feature-price-us-only/
- GhostShares, sharing paused: https://builtwithmuse.com/blog/muse-sharing-paused ; https://ppc.land/meta-halts-muse-share-links-after-6-800-turn-up-in-public-dns-records/ ; https://servicta.com/insights/meta-muse-share-links-privacy-flaw/

### Onboarding / referrals
- Signup + invite codes: https://www.bitdoze.com/muse-ai-meta-agent/
- Waitlist bypass / invite mechanics: https://frostrank.com/muse-ai-waitlist-bypass
- Create account + redeem 1B tokens: https://alphaseotools.com/how-to-create-a-muse-ai-account/

### Devices / Gadgets SDK / Charm
- Muse Gadgets SDK guide: https://byteiota.com/meta-muse-gadgets-sdk-esp32-build/
- Gadgets guide (Codersera): https://codersera.com/blog/meta-muse-gadgets-guide-2026/amp/
- Verge editor DIY Charm: https://www.at-pulse.com/stories/5135/
- Muse in Python, models vs agent vs Charm (Real Python): https://realpython.com/meta-muse-python/

### Comparisons / launch context
- Rise of the Personal Assistant Agent: https://genxcelerate.substack.com/p/rise-of-the-personal-assistant-agent
- Muse product profile (Nextfor): https://www.nextfor.ai/products/muse-ai
- Muse as personal agent: https://www.museaicodes.com/guides/muse-ai-personal-agent
- Muse in Singapore: https://www.konverta.ai/post/meta-muse-agentic-commerce-singapore/
- Availability, four markets: https://zentor.ai/blog/meta-muse-availability
- Muse vs Dots (FutureAGI): https://futureagi.com/blog/meta-muse-vs-openai-dots/
- AI shopping agents, Amazon vs Meta: https://vanaxity.com/insights/ai-shopping-agents-amazon-vs-meta
