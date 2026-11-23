# Chatbase (chatbase.co) — Teardown Notes

**Researched:** 2026-11-18 (all figures marked "checked Nov 2026" were read today or in sources dated within the last ~2 weeks; older figures carry their own dates).
**Research method:** Public sources only — official pricing page, founder interviews, Stripe/Supabase customer stories, independent reviews, G2/Capterra/Trustpilot/Reddit sentiment via review roundups. No sign-up, no account, no credential use, no decoding of any software.
**Important framing:** Chatbase is **business-facing** (companies building support/sales AI agents), NOT a consumer companion app. Teardown value for MPersona is in its onboarding speed, pricing shape, knowledge grounding, and how a solo founder scaled it.

---

## 1. What it is and who it serves

- **What:** A no-code platform for building custom AI chatbots/agents trained on a business's own content (website crawl, PDFs/docs, Notion, help-center articles, Q&A pairs), deployed as a website widget, WhatsApp, Messenger, Instagram DM, Slack, email, voice/phone, or via REST API. Under the hood it is retrieval-augmented generation (RAG): retrieve relevant passages from the customer's knowledge base, then pass them to a chosen LLM (GPT-4o, Claude, Grok, Llama, DeepSeek) to synthesize an answer.
- **Who:** Small-to-mid businesses and teams that want a support/sales agent without engineers; now moving upmarket toward enterprise. Also used by solo founders, schools/classrooms, and agencies.
- **Positioning shift:** 2023 = "chat with your PDF" toy; 2024 = website & custom chatbots; 2025–2026 = repositioned as a platform for "customer-facing AI agents" that follow procedures, take actions (order lookups, bookings, Stripe payments), and hand off to humans. Founder Yasser Elsaid calls the surrounding layer the "agentic harness."
- **Scale (company-reported, not audited):**
  - **$10M ARR** — reported by Stripe (its payment processor) in March 2026; TrustMRR showed $863,632 MRR, $19.2M cumulative revenue since 2023, 12,424 active subscriptions (WebTribunal, 2026).
  - **8,000+ paying customers** as of early 2026 (Supabase customer story); Chatbase's own site claims **10,000+ businesses** (Aug 2026, per Hyperleap; unverified).
  - **Team:** 18 people at $8M ARR (11 engineers, Dec 2025, ProductLed podcast); 26 employees at $10M ARR (Stripe, Mar 2026); some 2026 reviews say ~30-person Toronto-based team.
  - **Retention:** 92% (founder, ProductLed podcast, Dec 2025).
  - **Customers in 80 countries** (AIwithKay review, 2026).
- **Founder story:** Yasser Elsaid, final-year CS student in Toronto (moved from Egypt to Canada in 2019; interned at Tesla and Meta). Built the first version in ~2 months; posted a demo on X on Feb 2–4, 2023 to **16 followers**; **first paying customer within 30 minutes**; $3,000 MRR by end of Feb 2023; $64,000 MRR within 6 months; **$1M ARR in 117 days**; $3M ARR at year one; $5M ARR at year two (Feb 2025); $8M+ at year three; $10M ARR by March 2026 (37 months). **Bootstrapped, zero outside funding.** Solo employee until June 2023. In July 2026 he said he would stop posting revenue milestones.
- **Growth playbook (founder interviews):** $0 on marketing in the first 3 months — growth from building in public, posting daily on Twitter/LinkedIn/Reddit. Product-led growth: self-service activation aimed at the user's "aha moment in less than a minute" (upload content → ask a question → see a useful answer before paying). ~80% of outbound sales targets had already visited/registered/subscribed/churned before a rep contacted them. Infrastructure consolidated onto Supabase (DB, auth, storage, realtime, vector search) and Stripe (billing, failed-payment recovery — Stripe says it recovered **$870K** in otherwise-lost revenue over 3 years). Target now: $100M ARR.
- **Competitive squeeze (WebTribunal):** pressured from below by cheaper no-code tools (CustomGPT.ai, SiteGPT, DocsBot AI) and developer platforms (Botpress, Voiceflow), and from above by incumbents (Intercom, Zendesk, Gorgias, Salesforce) and funded AI-native specialists (Decagon, Ada, Sierra — Decagon raised $131M in June 2025).

## 2. Pricing (checked Nov 2026)

**⚠️ DISCREPANCY — read carefully.** The official pricing page fetched today (2026-11-18) shows **only three plans: Basic $150, Business $500, Enterprise custom** — no Hobby $40 tier and no free plan listed. But multiple independent sources that read the same page on **Nov 2 and Nov 7, 2026** still listed a **Hobby plan at $40/mo ($32/yr) with 700 credits** and a free plan of 50 credits. Either Chatbase dropped Hobby in mid-November 2026, or the page crawl missed it. Treat the Hobby/free tier as **unverified as of today**; the Basic/Business figures below are confirmed from the official page today.

### Official pricing page, fetched 2026-11-18 (chatbase.co/pricing)

| Plan | Monthly | Yearly (20% off) | Message credits/mo | Test credits/mo | Agents | AI Actions/agent | Procedures/agent | Training storage | Voice concurrent calls |
|---|---|---|---|---|---|---|---|---|---|
| Basic | $150 | $120 ($1,440/yr) | 4,000 | 500 | 1 | 8 | 4 | 40 MB | 10 |
| Business (Popular) | $500 | $400 ($4,800/yr) | 15,000 | 1,000 | 1 | 12 | 6 | 40 MB | 20 |
| Enterprise | Custom | — | Custom | Custom | Custom | Custom | Custom | Custom | Custom |

- **Workspace seats:** "Unlimited members, no seat fees" on all plans (official page, Nov 18, 2026). *Note: older third-party reads (Sept–Nov 2026) listed 2/3/5 members per tier — the official page now says unlimited; the seat limits appear to have been removed.*
- **Every self-serve plan includes exactly 1 AI agent**, even at $500/mo. Extra agents are a paid add-on (price not shown on the page fetched today; third-party sources cite **$300/year per extra agent**, Aug 2026).
- **Free plan:** Not listed on the pricing page as of Nov 18, 2026. Third-party reads (Sept–Nov 2026) describe a free plan of **50 message credits/mo, 1 agent, 1 seat, 1 MB training content, limited models**, with **agents deleted after 14 days of inactivity** (one source says account closed only after a year unused — conflicting; the 14-day agent-deletion wording is the one quoted from Chatbase's own docs). Chatbase's workspace docs reportedly say a cancelled plan drops to a free plan once the paid period ends. **Status: unverified from the official page today — GAP/flag.**
- **Hobby plan (per third-party reads Nov 2–7, 2026; NOT on the official page fetched today):** $40/mo monthly, $32/mo yearly ($384/yr), 700 credits/mo, 1 agent, 5 AI Actions, 40 MB, advanced models, integrations, basic analytics, attachments. 7-day trial.
- **7-day trial** on paid plans (per third-party reads; the official page fetched today shows "Start 7-day trial" buttons on Basic and Business).
- **How credits work (official FAQ, Nov 18, 2026):** Each request to the AI model costs credits depending on the chosen model; **1–6 credits per reply** depending on model (per Chatbase docs, cited by IrisAgent Aug 2026: Claude Sonnet ~3, Claude Opus ~5–6; older reviews documented GPT-4-class models eating 20–30 credits/reply; one Reddit report claims GPT-5 eats 20 credits/response — unverified). **Actions double the cost** (one request to decide to run the action + one to generate the reply = 2× credits). **"Missions"** (newer feature) are priced per step: each step (send email, make call) = 2 credits.
- **Credits renew at the start of every calendar month** regardless of subscribe date; **unused subscription credits do NOT roll over**. When credits run out, the agent **stops answering entirely** (hard stop) unless auto-recharge is on.
- **Auto-recharge add-on:** When balance falls below a set threshold, credits are auto-added at **$40 per 1,000 message credits**; auto-recharge credits **do not expire**.
- **Remove "Powered by Chatbase" branding:** add-on; third-party sources cite **$99/mo ($1,188/yr)** below Enterprise (Oct 2026).
- **Extra storage add-on:** up to 40 MB more in 10 MB increments (official FAQ). Price not shown on the page fetched today — GAP.
- **Enterprise:** custom pricing based on commitment to message credits, conversations, or resolutions; includes SSO, HIPAA-eligible (with BAA, zero data retention), audit logs, custom roles & permissions, white-labeling, SLAs, dedicated success manager, priority support, custom integrations built by Chatbase's team.
- **Pricing history (Strategy of Finance, Oct 2026, from archived pricing pages):** Jan 2025 — Free 20 credits, Hobby $19/2,000 credits, Standard $99/10,000, "Unlimited" $399/40,000. By ~Apr 2026 the meter was repriced without changing sticker prices: Hobby 500 credits, Standard 4,000, Pro 15,000, auto-recharge $40/1,000. By Sept 2026 Hobby was nudged back to 700 credits. Sticker prices $40/$150/$500 held while the credit allotments shrank — i.e., the real price increases happened through the meter.
- **Security/compliance (official page):** GDPR, SOC 2 Type II, HIPAA; data encrypted at rest and in transit; "Your data is only accessible to your AI agent and not used to train models" — FAQ explicitly: Chatbase does **not** use customer data to train/retrain/fine-tune any model, on any plan.

## 3. Core features

- **Training sources:** Website crawl (URL/sitemap), file uploads (PDF, DOCX, TXT, CSV), plain text, Q&A pairs, Notion pages, Google Drive/Dropbox, Confluence, Zendesk articles/tickets (tickets-as-a-source gated to Business/Pro tier), and "source suggestions." Content is chunked, embedded, and indexed into a searchable knowledge base. Ingestion typically takes ~2–5 minutes for a standard website.
- **Model choice:** GPT-4o, Claude (incl. Claude Sonnet 4.6 shown in the homepage builder, Aug 2026), Grok, Llama, DeepSeek — model selection on paid plans; heavier models cost more credits per reply.
- **Customization:** Custom system prompt/instructions, "procedures" (plain-language workflows the agent follows, e.g. `lookup_order`), guardrails, brand voice, widget appearance, lead-capture forms (name/email/phone). **No drag-and-drop visual flow builder** — no strict deterministic conversation paths (a repeated limitation vs. competitors).
- **AI Actions (tool use):** Agent can call APIs and integrations to do things, not just answer: order-status lookups (Shopify), Stripe payments/subscription updates, appointment booking (Calendly), ticket creation, lead collection, Zapier/Make workflows. 5–12 actions per agent depending on plan.
- **Channels / embed:** Website widget (single JS snippet or iframe; official WordPress plugin — install, activate, enter Agent ID; Wix setup guide), shareable public chat link, WhatsApp, Facebook Messenger, Instagram DM, Slack, email, voice/telephony (Twilio/SIP inbound phone calls — **inbound calls only, no native SMS** per docs, per Northstark), REST API + MCP server (Basic and up).
- **Human handoff / helpdesk:** Built-in helpdesk/inbox on Basic and up (the "Helpdesk"), confidence-based escalation to a human/lead form when uncertain, live-chat handoff. Older reviews (2025 and earlier) said there was no built-in live chat and Zapier was needed for handoff — the helpdesk layer appears to be a 2025–2026 addition.
- **Analytics:** Basic analytics on Hobby/Basic (conversations, etc.); advanced analytics on Business. Daily summary report feature praised by a Capterra reviewer.
- **Outbound campaigns:** On Basic and up.
- **Multi-language:** Auto-detects and responds in **95+ languages** (Tooliverse consensus) — upload English-only docs and it answers in Spanish, French, German, Japanese, etc. BUT multi-language quality is inconsistent in testing (fritz.ai: UK English spellings caused odd responses; switching languages mid-conversation didn't always work).
- **Voice:** Voice and telephony on Basic and up (10 concurrent calls Basic, 20 Business).
- **Integrations (official pricing page, Nov 18, 2026):** Stripe, Zendesk, Zendesk Messaging, Salesforce, Intercom, HubSpot, Zoho Desk, Freshdesk, Freshchat, Help Scout, Gorgias, Odoo, Sunshine, Zapier, Twilio, Shopify, Slack, WhatsApp, Messenger, Instagram, Calendly, WordPress.
- **Vendor claims:** "Resolves 80% of tickets" (homepage claim, cited by MyAskAI, Sept 2026 — **no independent verification**; treat as a vendor claim). G2 awards shown on pricing page: Momentum Leader, Easiest Setup, High Performer — Spring 2026.

## 4. Knowledge / memory handling

- **RAG pipeline, not learning:** The agent answers from the business's uploaded/crawled sources. It **does not learn from past customer conversations** (TomorrowDesk, 2026) — knowledge is the static source set plus procedures, not an evolving model of the user. Tickets-as-a-source (Business tier) is the closest thing to learning from real interactions.
- **Grounding controls:** Prompt-based restriction to trained sources ("answer only from sources," force "I do not know" when retrieval is empty); confidence-based escalation to human when uncertain; source citations (but citation behavior is "not rigorous by default" — URLs must be explicitly present in training content to be cited reliably, per Northstark).
- **No separate validation layer:** Answers are grounded in uploaded sources, with model choice and prompt instructions as the main accuracy controls. Competitors (e.g., IrisAgent) explicitly contrast this with their own hallucination-validation engines. Chatbase publishes **no independent hallucination rate**.
- **Freshness / retraining:** Automatic weekly re-crawl/auto-retrain for connected website, Notion, and remote-storage (Google Drive/Dropbox) sources on Standard/Basic tier and up, plus a manual "Retrain agent" button. **A crawl is a snapshot, not a live feed** — prices, stock, policies that change often need manual recrawl or API integration. Retraining takes ~5–30 minutes depending on content volume. **Auto-retrain is gated to paid tiers (Basic+) — free/Hobby users must retrain manually.**
- **Storage caps:** 40 MB of extracted text per agent on paid plans (1 MB or 400 KB on free, per conflicting third-party reads — flag). Extra storage purchasable in 10 MB increments.
- **Failure modes documented in reviews:** Hallucination (confidently wrong answers, including fabricated URLs on the customer's own domain); stale knowledge (old return windows still indexed); partial retrieval (finds one page, misses a buried clause). Answer quality "completely depends on your documentation" — messy sources → fabrication rather than admission of ignorance.
- **Data use:** Customer data is NOT used to train/fine-tune models (official FAQ). Data stays siloed per agent.

## 5. Onboarding and first-run experience

- **Sign-up:** Email only, no payment details needed to start (free plan / trial) — "dead simple," dashboard loads immediately (fritz.ai hands-on, early 2026).
- **Time to working chatbot: ~10–15 minutes, repeatedly verified:**
  - fritz.ai hands-on: uploaded a few PDFs + pasted URLs, ingestion ~2 minutes, testable in the dashboard immediately; **account creation → live bot on a page in ~12 minutes**.
  - G2 reviewer: "the fastest path I've found from 'pile of help docs' to a working website chatbot: genuinely live in under 15 minutes" (via Tooliverse).
  - School administrator (G2): "It took me about twenty minutes to have everything on our page set up."
  - Multiple reviews: "live in under ten minutes" (MyAskAI); "docs to live agent in an afternoon" (SetSmart scorecard: setup 9/10).
- **First-run flow:** Create agent → add sources (paste website URL to crawl, upload files, or connect Notion/Drive) → automatic crawl/index (~2 min) → tune the prompt/instructions → test in the in-dashboard playground → copy the embed snippet (or WordPress plugin) → live. No code, no intent-building, no flow wiring.
- **Founder's design target:** reach the user's "aha moment" (upload content → ask a question → see a useful answer) **in less than a minute** — the product demonstrates itself before asking for money.
- **G2 "Easiest Setup" award (Spring 2026)** and Capterra ease-of-use 4.6/5 back the onboarding strength.
- **Friction in first-run:** the free plan's 50 credits and 14-day agent deletion for inactivity mean a user who builds then pauses loses the agent; the credit meter is the main thing that interrupts the otherwise smooth onboarding.

## 6. What users love and complain about

### Review scores (snapshot, various dates — treat as approximate)
- **G2: 4.7–4.8/5** (4.7 from 14 reviews per MyAskAI Sept 2026; 4.7 from 79 reviews per eesel.ai Sept 2026; 4.8 per Chatbase pricing page FAQ and eesel.ai; 4.5 per some roundups — counts drift weekly). Small review base on G2.
- **Capterra: ~4.3/5** (~73 reviews, Oct 2026); ease of use 4.6/5 (highest sub-score); **customer service 3.8/5 (lowest sub-score)**.
- **Trustpilot: CONFLICTING — 2.1/5** (per Hyperleap Aug 2026 and GetChatAds Oct 2026, citing billing/support complaints) **vs. 4.0/5 across 35 reviews** (SetSmart, Aug 2026, praising fast human support). Flag: different samples/time windows; the low Trustpilot figure is the more frequently cited one in 2026 roundups.
- **Tooliverse consensus: 8.94/10** across 388 verified reviews (Sept 2026).
- **Reddit sentiment:** one aggregator (AIToolDiscovery, Feb 2026) scored Reddit discussion 20% positive / 10% neutral / **70% critical**, driven by the credit system, hallucinations, and support.

### Love
- **Setup speed above all** — the #1 praised thing across every source: 10–15 minutes, no code, "fastest path from pile of help docs to a working chatbot."
- **Ease of use** — clean dashboard, non-technical teams can manage it; Capterra ease-of-use 4.6/5.
- **Model flexibility** — choose/switch LLM providers to test responses (G2 quote: "Easy to use, and the ability to use different LM providers to test your responses").
- **Source-grounded answers with citations** when sources are clean; works well for simple FAQ/support questions.
- **Multilingual detection** (95+ languages) and AI Actions extending it past a basic FAQ bot.
- **Daily summary report** feature praised on Capterra.
- **Good value at the entry price** for the support job (when credits suffice).

### Complaints (recurring, in rough order of frequency)
1. **Opaque, unpredictable credit billing — the dominant complaint everywhere.** Replies cost 1–6 credits (up to 20–30 for top models in older reports), so the headline credit allowance buys far fewer replies than it looks like; credits don't roll over; the agent **stops dead** when credits run out unless auto-recharge is on; steep tier jumps ($40 → $150 → $500) with nothing in between; the $40 Hobby plan can cover as few as ~140 replies/mo on an expensive model. Multiple reviewers call it a "nightmare credit system." Older Reddit threads accused early pricing changes of bait-and-switch.
2. **Hallucinations / fabricated answers** — bot makes up answers not in the docs, including inventing URLs on the customer's own domain; "the bot WILL generate a totally wrong answer with that greatest of eloquence and confidence" (Reddit, via Northstark); "Mine kept hallucinating product specs… Can't fix specific errors easily; you just upload more docs and hope" (Reddit, Nov 2025). Answer quality depends entirely on source quality.
3. **Support and billing reputation** — Capterra customer-service sub-score 3.8/5 (lowest); slow/unresponsive support; billing disputes and refund refusals ("charged three months after canceling," Trustpilot; a reviewer "out $150 with 8 days of silence before a refused refund"); irony of reaching a chatbot when you need a human.
4. **One agent per plan** — even the $500/mo tier includes just 1 agent; extra agents $300/yr each.
5. **Add-on stack inflates the real price** — branding removal $99/mo, extra agents, extra storage, auto-recharge on top of the plan.
6. **No visual flow builder / weak on complex conversations** — "Works great for simple questions, but anything complex and it falls apart. No way to build proper conversation flows" (G2); light on ticketing/escalation (Reddit: "nail FAQs but don't really sell… great for support, not for driving revenue").
7. **Limited customization** and clunky lead capture (lead form pops up immediately and obstructs the chat view; data collection "bothersome" per Capterra).
8. **Multi-language inconsistency** — regional spellings (UK English) cause odd responses; mid-conversation language switching is unreliable (fritz.ai hands-on).
9. **Thin documentation** and slow support responses (fritz.ai).
10. **No way to test against past tickets before launch** (MyAskAI) — you can't validate accuracy on your real history before going live.
11. **Free plan traps** — 50 credits is a demo, and agents are deleted after 14 days of inactivity.

## 7. Lessons for MPersona

1. **The "aha in under a minute" onboarding is the whole growth engine.** Chatbase's founder explicitly targeted a sub-60-second aha moment (upload → ask → useful answer) and $0 marketing for 3 months. MPersona should copy the shape for consumers: a new user should get a visibly personal, useful response within the first minute — e.g., answer one real question about them or show the companion already "knowing" something — before any paywall or setup wall. Chatbase proves a product that demonstrates itself sells itself; this matters doubly for MPersona since Mars won't do sales footwork.
2. **Start with a dead-simple wedge, then grow into the platform.** Chatbase's first product ("chat with your PDF") was trivially copyable — and that was fine: it was a wedge that bought an audience and cash flow, and the real product (agents, actions, helpdesk, voice) was built around it with the revenue. MPersona's wedge should be one instantly-graspable thing ("a companion that remembers you and gets smarter every day"), with the deeper memory/learning platform built behind it. Don't try to launch the full platform on day one.
3. **Don't copy the credit meter — it's the #1 thing users hate.** Chatbase's 1–6 credits-per-reply metering, hard stop at exhaustion, no rollover, and steep tier jumps are the dominant complaint across G2, Capterra, Trustpilot, and Reddit, and the main reason people switch away. MPersona should price in plain, predictable terms a consumer can understand at a glance (flat monthly, or generous usage that never silently stops the companion mid-conversation). A companion that goes silent because credits ran out is the opposite of the product's promise.
4. **Grounding is a feature, not a setting — and MPersona's differentiator is the opposite failure mode.** Chatbase's bot fabricates when sources are thin, and users can't fix specific errors ("you just upload more docs and hope"). MPersona's whole pitch is that it learns and grows with the user — so visible, correctable memory is the moat: let users see what the companion remembers, correct it, and watch it improve (the growth log). Chatbase shows what happens when the knowledge layer is a black box: trust erodes.
5. **Charge from day one.** First paying customer 30 minutes after the demo tweet; $1M ARR in 117 days with no funding. The product was simple enough to charge for immediately. MPersona should have a paid path live at launch, even if small — free users who never convert don't fund the learning-and-growing work.
6. **Build in public, daily, on the channels where the audience lives.** $0 paid marketing for the first 3 months; growth came from daily posting on X/LinkedIn/Reddit plus a demo that explained itself in seconds. For MPersona's general-public/gamer audience, the equivalent is short demo clips showing the companion remembering and improving — the "it actually learns" moment is the viral hook, just as "chat with your PDF" was for Chatbase.
7. **Consolidate infrastructure; spend engineering on the product, not the backend.** Supabase (DB/auth/storage/vector) + Stripe (billing/recovery) let an 18-person team (11 engineers) run an $8M ARR product. MPersona is already on this track (LiteLLM routing, Mem0/Letta/Graphiti, Stripe test mode) — keep it that way and resist building commodity plumbing.
8. **Beware the mid-market squeeze.** Chatbase is now pressured from below (cheaper, simpler tools) and above (funded incumbents). MPersona should stay anchored to its one defensible thing — a companion that genuinely learns and grows with each user — rather than sprawling into a generic agent platform where bigger players win.
9. **Support quality is the trust floor.** Chatbase's lowest score is customer service (3.8/5), and billing/support complaints dominate its Trustpilot. For a consumer companion product, where the relationship IS the product, slow or bot-only support would be fatal. Keep a human reachable and refunds sane.
10. **Don't gate the "it stays current" feature behind a high tier.** Chatbase gates auto-retrain to Basic+ — free/Hobby users' bots go stale. For MPersona, continuous learning is the core promise, so it must work on every tier, including free; gate volume or premium features instead, never the learning itself.
11. **The 14-day agent deletion is a cautionary tale.** Deleting a user's agent after 14 days of inactivity on the free plan is widely cited as hostile. For MPersona, deleting a user's companion/memories for inactivity would destroy the exact trust the product is built on — never delete a user's learned profile for inactivity.

## Gaps / unverified items
- **Hobby $40 tier and free plan:** not shown on the official pricing page fetched 2026-11-18, though third-party sources read them there Nov 2–7, 2026. Either removed mid-November or missed by the page crawl. Needs a live check of chatbase.co/pricing.
- **Extra-agent and extra-storage add-on prices** not shown on the official page fetched today (third-party: extra agent $300/yr, branding removal $99/mo).
- **Free-plan training storage:** 1 MB vs 400 KB across sources — conflicting.
- **Free-plan inactivity policy:** agent deletion after 14 days vs account closure after a year — conflicting third-party reads.
- **Trustpilot score:** 2.1/5 vs 4.0/5 across sources — conflicting samples/time windows.
- **G2 review counts:** 14 vs 79 reviews cited in different Sept 2026 sources — counts drift; treat as approximate.
- **ARR/user counts:** company-reported via Stripe/founder/TrustMRR, not audited financials.
- **"Resolves 80% of tickets":** vendor claim, no independent verification.
- **Credit cost per model (GPT-5 = 20 credits):** single Reddit report, unverified.
- Anything behind sign-in (dashboard UX details, exact onboarding screens, playground behavior) was not observed firsthand — onboarding details above come from hands-on reviews, not direct use.

## Sources
(All accessed 2026-11-18 unless noted.)

- Official pricing page: https://www.chatbase.co/pricing (fetched 2026-11-18)
- WebTribunal — "Chatbase Built a $10 Million ARR Business on a Product It Had to Outgrow": https://webtribunal.net/chatbase-10-million-arr/ (accessed 2026-11-18)
- Aiolum — "Chatbase revenue: $10M ARR, solo founder (verified)": https://aiolum.com/story/chatbase/
- Supabase customer story — "Chatbase goes upmarket on Supabase": https://zone-www-dot-com-git-client-library-dotnet-feat-05ce33-supabase.vercel.app/customers/chatbase
- EOMAG interview — "I Hit $1M ARR in 117 Days. Bootstrapped to $10M. Here's My Playbook" (Mar 16, 2026): https://www.eomag.io/article/chatbase-yasser-elsaid
- AIwithKay — "Chatbase Review: From 16 Twitter Followers to $10M ARR": https://aiwithkay.com/blog/chatbase-review
- Northstark — "Chatbase Review — Pricing, Features & Scorecard": https://www.northstark.com/tools/chatbase
- Fabric — "Chatbase review" (updated Oct 2026): https://fabric.so/comparison/chatbase-review
- TomorrowDesk — "Chatbase: Chatbot Analytics Platform": https://tomorrowdesk.com/info/chatbase
- SwitchTools — "Chatbase - Custom AI Chatbot Builder Platform 2026" (updated Nov 14, 2026): https://www.switchtools.io/tool/chatbase
- MyAskAI — "Chatbase: Guide to Features, Pricing & Limitations (2026)" (updated Sept 11, 2026): https://myaskai.com/blog/chatbase-complete-guide-2026
- Hyperleap — "Best Chatbase Alternatives in 2026" (verified Aug 11, 2026): https://hyperleap.ai/comparison/best-chatbase-alternatives-2026
- WotNot — "Best AI Agents for Customer Service in 2026" (checked Sept 2026): https://wotnot.io/blog/ai-agent-customer-service
- GetChatAds — "Comparing 6 AI Chat Widgets to Boost Blog Engagement (2026)": https://www.getchatads.com/blog/comparing-six-ai-chat-widgets-to-boost-blog-engagement/
- LiveChatAI — "Chatbase Alternatives 2026" (older pricing figures — used only for sentiment, not prices): https://livechatai.com/blog/chatbase-alternatives
- Saavos — "Chatbase Pricing in 2026" (confirmed from chatbase.co/pricing May 19, 2026): https://www.saavos.com/blog/chatbase-pricing-explained-2026
- Strategy of Finance — "Chatbase pricing, reviewed" (Q3 2026 edition, captures through Oct 10, 2026): https://www.strategyoffinance.com/benchmarks/ai-credit-index/reviewed/chatbase/
- HelpJet — "8 Best Chatbase Alternatives in 2026": https://helpjet.com/blog/chatbase-alternatives
- Techpresso Academy — "Is Chatbase Worth It in 2026?" (checked Oct 12, 2026): https://academy.techpresso.co/reviews/is-chatbase-worth-it
- fritz.ai — "Chatbase Review 2026: A No-Code AI Chatbot Builder That Gets You Live Fast" (hands-on, early 2026): https://fritz.ai/chatbase-review/
- HeyDeacon — "Chatbase pricing plans and what a credit buys" (read Nov 2, 2026): https://heydeacon.com/resources/chatbase-pricing
- ToolsForDB — "Chatbase Pricing 2026" (read Sept 17, 2026): https://toolsfordb.com/chatbase-pricing/
- Best AI Agent Tools — "Chatbase Review 2026" (updated Nov 7, 2026): https://www.bestaiagenttools.com/reviews/chatbase/
- IrisAgent — "IrisAgent vs Chatbase" (updated Aug 17, 2026; competitor source — used for credit-per-model figures and grounding comparison only): https://v2.irisagent.com/irisagent-vs-chatbase/
- kapa.ai — "kapa.ai vs Chatbase (2026)" (competitor source — used for accuracy comparison only): https://www.kapa.ai/library/kapa.ai-vs-chatbase-(2026)-which-fits-technical-documentation
- Tooliverse — "Chatbase Review 2026 - AI Customer Support Agents": https://www.tooliverse.ai/tools/chatbase
- eesel.ai — "Chatbase vs Chatling 2026": https://www.eesel.ai/blog/chatbase-vs-chatling
- SetSmart — "Chatbase Review 2026: Features, Pricing, Pros & Cons" (Aug 2026): https://setsmart.io/blog/chatbase-review
- AIToolDiscovery — "Chatbase Reddit Reviews: Community Verdict & What Users Say (2026)" (updated Feb 26, 2026): https://www.aitooldiscovery.com/tools/aih_chatbase
- PagerGPT — "Chatbase Reviews 2026" (competitor source — used for review quotes only; some claims stale): https://pagergpt.ai/alternative/chatbase-review
