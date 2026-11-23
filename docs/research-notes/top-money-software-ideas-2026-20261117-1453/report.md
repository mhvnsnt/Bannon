# Top 10 Highest-Demand, Highest-Revenue Software Products for Solo Devs — November 2026

## Summary

**Answer, ranked by expected solo-dev revenue × proven paying demand × buildability in Nov 2026 (not by headline ceiling alone):**

1. Vertical AI agent / agent-run micro-SaaS (one industry, one workflow, outcome-priced)
2. Vertical AI customer-support / sales chatbot (RAG agent for one niche)
3. AI content repurposing + social scheduling (creator / B2B)
4. AI search visibility / GEO-AEO (get cited in ChatGPT / AI Overviews)
5. AI voice agent / phone receptionist for trades & local services
6. Developer tools & single-feature API SaaS (picks-and-shovels for AI builders)
7. Shopify / marketplace add-on app (e-commerce, close to merchant revenue)
8. Vertical micro-SaaS / niche CRM + compliance workflow (AI-light, boring B2B)
9. Subscription mobile app (AI consumer / habit / fitness, hard paywall)
10. Premium indie PC game (Steam) — highest ceiling, lowest median, hit-driven

**Confidence: Medium-high for the ranking direction, medium for exact revenue figures.** The ranking rests on Stripe/Paddle-verified TrustMRR figures (checked Oct–Nov 2026 in the sources below) plus analyst market sizes. Those verified figures are gross revenue, not profit, are self-submitted listings, and some are stale (noted per item). The median indie outcome is far below the examples: 50% of active indie hackers earn $0–$1K MRR, 56% of tracked startups earn nothing and the median earner makes $145/mo (see Could not verify / base rates). Generic AI wrappers are shrinking — TrustMRR showed generic AI tools at −6%/mo in June 2026. The winners in every source are narrow, vertical, outcome-selling tools, not horizontal chatbots.

**Market context (index, Nov 2026):** Micro-SaaS market ~$15.7B (2024) → projected $59.6B by 2030, ~30%/yr; global SaaS $375–465B in 2026; vertical SaaS $143.5B in 2026, 16–22%/yr; AI agents market >$10.9B in 2026, ~46% CAGR to 2030, vertical agents ~63% CAGR. Solo founders were 36% of Carta startups in 2025; 20% of Stripe Atlas startups charged a first customer within 30 days in 2025, up from 8% in 2020. Typical solo trajectory in verified data: $0–$1K MRR at 3–6 months, $1–5K at 6–12 months, $5–15K at 12–18 months, $10–30K at 18–24 months; solo cap ~$20–50K MRR before a second hire.

All facts below were read 2026-11-17 via the web index (`browser_search` / `browser_open`); none was verified live in the research browser. Flag is `index` throughout unless noted.

---

## Findings

### 1. Vertical AI agent / agent-run micro-SaaS — one industry, one workflow, outcome-priced

- **What it is and who pays:** An AI agent that *finishes* one painful back-office job end-to-end for one industry — e.g. vet SOAP notes from speech, insurance claim narratives, lien-waiver tracking for general contractors, restoration estimates, legal demand letters, clinical documentation. Payers are clinics, law firms, contractors, brokers, agencies — businesses that already pay staff / freelancers to do the task manually.
- **Why demand is high in 2026:** The 2026 shift is from workflow glue (2025) to agent-run services that charge for finished output. AI agents market >$10.9B in 2026, ~46% CAGR to 2030, vertical agents ~63% CAGR. Gartner: 40% of enterprise apps to carry a task-specific agent in 2026, up from <5% in 2025. Vertical SaaS $143.5B in 2026; vertical firms command 8.1× revenue multiples vs 5.2× horizontal, NRR 120%+ vs 110%. a16z: AI can expand vertical software revenue per customer 2–10×. BigIdeasDB: verticalised AI tools out-earn horizontal wrappers 3–5×. Salesforce Agentforce hit $800M ARR by end of FY2026; Intercom Fin reached nine-figure revenue at $0.99 per resolved ticket — proof buyers pay per outcome.
- **How it makes money / pricing:** SaaS subscription + usage / per-output pricing (hybrid is now the norm: 43% of SaaS firms used hybrid in 2026, projected 61% by year-end). Realistic solo pricing: $99–$399/mo per business (vet SOAP $99/clinic-mo; insurance claim drafter $149/mo per agency; restoration $199–$399/mo; SOC 2 evidence collector $199–$399/mo), or per-document / per-case. At $149/mo, 70 customers = ~$10K MRR.
- **Examples to learn from:** Harvey (legal AI: $100M ARR Aug 2025 → ~$190M early 2026 → ~$300M by May 2026, $11B valuation Mar 2026 — *funded, not solo, use as category proof only*); EvenUp (legal demand letters, per-document pricing). Solo-scale analogs: WaLead AI $34,190 MRR, +74.3% growth; Comp AI (AI compliance) $9,672 MRR.
- **Build difficulty / time to first revenue:** Medium-high. MVP 4–8 weeks solo with AI coding (Cursor / Claude Code) if you scope to one workflow + one integration; the hard parts are domain accuracy, evals, and compliance, not the UI. First paying customer 1–3 months is realistic with direct outreach to 20–50 prospects in the niche; $1K MRR in 3–6 months per verified benchmarks.
- **Skills / stack:** TypeScript / Next.js, Supabase (Postgres + Auth), Stripe, Vercel; OpenAI / Anthropic APIs + RAG (embeddings, retrieval), evals / guardrails, one industry integration (EHR, Clio, Jobber, Xero etc.). Domain knowledge > model novelty. Watch inference cost: AI-native gross margins are ~50–60% vs 80–90% classic SaaS; price at ~10× API cost per user.

### 2. Vertical AI customer-support / sales chatbot (RAG agent for one niche)

- **What it is and who pays:** A chatbot/agent trained on a business's own docs, FAQs and knowledge base that answers support, qualifies leads and books — sold *vertically* (e.g. support agent for dental clinics, Shopify stores in one category, SaaS onboarding). Payers: SMBs and SaaS companies that want 24/7 support without hiring.
- **Why demand is high in 2026:** Horizontal chatbot is now crowded, but the ceiling case proves the category: Chatbase (see below) crossed $10M ARR bootstrapped. AI-native app spend +108% YoY (Zylo, $75B tracked spend). Customer-service agents are the strongest agent market today (Sierra crossed $150M ARR in ~7 quarters). The solo opening is the vertical version that understands one industry's terminology and compliance rules.
- **How it makes money / pricing:** Subscription by messages / chatbots / resolutions: $19–$399/mo (Creem benchmark; Chatbase free → $40–$500/mo in The AI Receipts table), plus per-resolved-conversation outcome pricing ($0.99/resolved is Intercom Fin's anchor). Realistic solo target: $49–$149/mo × 100–200 customers = $5–30K MRR.
- **Examples to learn from:** Chatbase — solo founder Yasser Elsaid, Feb 2023, chat-with-PDF; $1M ARR in 117 days, $64K MRR in 6 months, $863,632 MRR / $19.2M all-time on TrustMRR (Stripe, Jul 31 2026), crossed $10M ARR May 2026, bootstrapped (now a team of ~18–26, so treat as ceiling, not solo steady-state). Intercom Fin — per-resolution pricing model to copy.
- **Build difficulty / time to first revenue:** Medium. MVP 3–6 weeks: RAG over uploaded docs, embed widget, Stripe billing. Differentiation is vertical prompts, evals, handoff to human, and integrations (Shopify, Zendesk, Slack, WhatsApp). First revenue 1–2 months if you sell to businesses you can reach directly; horizontal version will struggle — do not build generic Chatbase clone.
- **Skills / stack:** Next.js / React, Supabase, Stripe; OpenAI / Anthropic + vector DB (pgvector / Pinecone), RAG, prompt evals, widget JS embed, webhooks. Support-ops knowledge helps.

### 3. AI content repurposing + social scheduling (creator / B2B)

- **What it is and who pays:** Turn one long-form asset (podcast, webinar, long video, sales call) into platform-specific clips/posts and schedule them — or an agentic scheduler that creates + posts. Payers: creators, B2B marketers, agencies, podcasters.
- **Why demand is high in 2026:** Content Creation has the highest average MRR of any solo category: $15,921 across 231 verified startups. AI social media tools are the most crowded *high-earning* category on TrustMRR (Oct 2026). Marketers are drowning in long-form content; hiring editors is $50–100/hr. Postiz's growth came from repositioning for AI-agent API callers, not just human schedulers.
- **How it makes money / pricing:** Subscription $19–$99/mo per seat (Creem; Superframeworks repurposer $29–$349/yr in its example, B2B budget $200–500/mo for content tools). Usage tiers by minutes / posts. At $49/mo, ~200 customers = ~$10K MRR. Affiliate distribution is a proven lever (Submagic: 10,000+ affiliates).
- **Examples to learn from:** Postiz — open-source agentic social scheduler, founded Jul 2024, Nevo David; $251,282 MRR, 7,347 subs (Oct 8 2026), $423,707/mo (Stripe via TrustMRR, Nov 16 2026, ~$5.08M/yr) — the best GitHub-first case in this report: open-source code as top-of-funnel, hosted cloud as revenue. Opus Clip / Submagic — Submagic bootstrapped to $8M ARR in 2 years turning long video into captioned shorts; Castmagic $30K+ MRR in year 1; POST BRIDGE $48,915 MRR; Supergrow $79,479 MRR.
- **Build difficulty / time to first revenue:** Low-medium. MVP 4–6 weeks (Superframeworks: weeks 1–2 Whisper + GPT-4, one input YouTube → one output LinkedIn; weeks 3–4 UI + queue; weeks 5–6 beta with 10–20 users). 8–12 weeks to $1K MRR in their playbook. Hard part is clip quality + distribution, not transcription.
- **Skills / stack:** Next.js + Vercel, OpenAI Whisper + GPT/Claude, Supabase, Stripe; video processing (ffmpeg / cloud transcode), social APIs (YouTube, TikTok, LinkedIn, X), scheduling queue. Own *one* input→output pair first.

### 4. AI search visibility / GEO-AEO — get cited in ChatGPT, Perplexity & AI Overviews

- **What it is and who pays:** Autonomous SEO + Generative Engine Optimization: write, optimise and rewrite content so a business ranks on Google *and* is cited in AI answers. Payers: agencies (white-label), e-commerce brands, B2B SaaS founders who need organic growth without hiring a marketing team.
- **Why demand is high in 2026:** Newest verified-revenue category in 2026. ChatGPT / Gemini / Perplexity are now everyday research tools; being cited in an AI answer is nearly as valuable as page-one ranking. Both leaders sell an *outcome* (visibility), not seats — hence very high revenue per customer with few customers needed.
- **How it makes money / pricing:** High-ARPU subscription / flat monthly retainer: RankAI ~$365/mo blended ($39.99/mo early-access self-serve, flat plans from $499/mo, custom full-service); AEO Engine ~$191K MRR from 64 clients implies ~$3K/client/mo (agency-style). Solo realistic: $199–$499/mo self-serve + $1–3K/mo done-for-you tier. 30 customers at $350/mo = ~$10K MRR.
- **Examples to learn from:** RankAI — $56,533 MRR from just 155–160 subscriptions, ~$365/mo (TrustMRR, last sync Jul 30 2026, now stale — Stripe key expired); YC S23, ~4 employees, founded Jun 2023. AEO Engine — $156,562 MRR (Oct 8 2026) / $191,000 MRR (Nov 14 2026 check, 64 clients) — figures differ by date/checker, report with date.
- **Build difficulty / time to first revenue:** Medium-high. MVP 6–10 weeks: content generation + CMS publishing + rank/visibility tracking across Google + ChatGPT/Perplexity prompts. Hard parts are proving ROI (tracking citations), content quality at scale, and not being flagged as AI slop. First revenue 2–4 months; requires case studies.
- **Skills / stack:** Next.js, OpenAI/Anthropic, Stripe; SEO / GEO knowledge, CMS integrations (WordPress, Webflow, Shopify), SERP + AI-answer tracking, analytics. Marketing credibility matters more than code here.

### 5. AI voice agent / phone receptionist for trades & local services

- **What it is and who pays:** A 24/7 AI agent that answers every call, qualifies the lead, books into the calendar, and follows up. Payers: plumbers, HVAC, electricians, roofers, dentists, law firms, dealerships — businesses where a missed call is a lost $850–$1,400 job.
- **Why demand is high in 2026:** AI voice agent market $3.51B in 2026 → $35.24B by 2033, 39% CAGR (Grand View). ~26% of business calls go unanswered on average, >60% in some industries; phone leads convert at 41%. A mid-size HVAC firm missing 55–65% of calls can lose ~$364K/yr in the source's math; a 3-truck plumber missing 62% loses ~$50K/yr. Human receptionist ~$26/hr; Ruby human service $250–$1,725/mo — AI undercuts this by 10×. Searches for 'AI receptionist' up several hundred % YoY.
- **How it makes money / pricing:** Monthly retainer + setup fee: $297–$797/mo typical, $497/mo is the modal Growth tier in the contractor playbook; $500–$2,000/mo white-label reseller; setup $500–$2,500. Cost ~$38–$70/client/mo (Retell ~$0.09–$0.11/min all-in + Twilio ~$5–8), ~88% gross margin before your time. 20 clients at $497 = ~$10K MRR. This is the most service-heavy item on the list — closer to productised agency than pure SaaS unless you productise onboarding.
- **Examples to learn from:** Goodcall — $79/mo for 100 unique callers, predictable billing for repeat-caller businesses. Smith.ai — per-call pricing for law/professional services. Infrastructure to build on: Retell AI, Vapi, Synthflow, Bland.ai + Twilio. Early solo analog: Vozexo (AI receptionist for plumbers) — only $138 MRR (TrustMRR, Oct 27 2026), showing this is early / sales-led, not yet a proven solo SaaS at scale.
- **Build difficulty / time to first revenue:** Medium. No-code/low-code build 2–4 weeks on Retell/Vapi + Twilio + Cal.com + n8n; custom build 6–10 weeks. Time to first revenue can be 2–6 weeks *if* you do direct sales to local contractors — distribution is cold outreach, not SEO. Churn risk if call quality / booking accuracy is poor; FCC rule (Feb 2024) treats AI-generated voice as regulated — disclose AI.
- **Skills / stack:** Retell / Vapi / Synthflow, Twilio, Cal.com / Calendly, n8n / Make, CRM (HubSpot / Jobber); prompt design for voice, interruption handling, telephony basics. Sales + local outreach is the core skill.

### 6. Developer tools & single-feature API SaaS (picks-and-shovels for AI builders)

- **What it is and who pays:** One boring, reliable tool developers pay for monthly: form API, LLM gateway / routing + metering, uptime monitor, AI PR reviewer, test generation, context management, deployment helper, privacy analytics. Payers: indie devs, small teams, SaaS founders — buyers who evaluate fast and share in the same communities you market in.
- **Why demand is high in 2026:** Software dev tools market $7.44B in 2026, 16.12% CAGR to $15.72B by 2031; AI coding tools alone $12.8B revenue in 2026, more than double $5.1B in 2024. 92% of US devs use AI tools. Developer-first SaaS is outpacing other SaaS categories. These tools compound quietly with 90%+ margins when inference is light.
- **How it makes money / pricing:** Subscription + usage: $9–$99/mo typical (dev tools $9–$99/mo in niche pricing tables; API $19–$99/mo by volume). Frontproxy (dev tool) $9,861 MRR at 98% margin shows the margin profile. At $29/mo, ~350 customers = ~$10K MRR — needs volume or a team tier ($120–$400/mo for teams, cf. Mintlify).
- **Examples to learn from:** Web3Forms — contact-form API, founded Dec 2020, $41,789 MRR from 3,025 subs (Paddle, Oct 8 2026). LLM Gateway — open-source LLM routing/metering, founded May 2025, $78,764 MRR, $1,000,116 all-time revenue (Sep 7 2026). Plausible Analytics — $300K+/mo, 3 people, open-core SaaS (GitHub doc). Cursor is the category ceiling ($2B ARR Feb 2026 in one source, ~$4B run-rate mid-2026 in another — conflicting estimates, do not quote as settled) — *not* a solo target, but proof of dev-tool demand.
- **Build difficulty / time to first revenue:** Low-medium for a single-feature tool; MVP 2–4 weeks. Hard parts are reliability, docs, and distribution (GitHub, Hacker News, X, Product Hunt). First revenue 1–3 months; open-source / GitHub-first launch is the natural funnel for this category.
- **Skills / stack:** Your strongest language (TypeScript / Go / Python), Next.js or minimal web UI, Supabase / Postgres, Stripe, Vercel / Fly.io; API design, auth, rate-limiting, metering/billing, excellent docs. This is the best fit for a dev whose edge is code, not sales.

### 7. Shopify / marketplace add-on app (e-commerce, close to merchant revenue)

- **What it is and who pays:** A single-purpose app in the Shopify App Store (bundles, upsells, reviews, subscriptions, affiliate, fulfilment, translation) that touches merchant revenue. Payers: Shopify merchants who already pay Shopify monthly — billing lands on their Shopify invoice.
- **Why demand is high in 2026:** Shopify is the only ecosystem where an indie is *more* likely to reach $1K/mo than software generally (11.9% vs 10.3% baseline). Shopify paid developers >$1.3B in the prior year, active installs +~20%. Platform bills for you, solving the hardest problem (getting a card). Strongest categories sit close to merchant revenue: bundles, upsells, reviews, subscriptions, affiliate.
- **How it makes money / pricing:** Monthly subscription via Shopify Billing, typically $19.99–$79.99/mo (at $29.99/mo, 334 merchants = $10K MRR; at $79.99, ~125 merchants). Shopify takes 0% of first $1M gross app revenue (since Jan 1 2025) and 15% above — note: one source says the $1M exemption became *lifetime* (not annual) from mid-2025; another describes it as annual — verify on Shopify's current terms before quoting. Plus 2.9% processing, $19 one-time partner fee. Exit value is high: Shopify apps carry 3.90× median profit multiple, 85.4% median margin, median asking $250K (n=29 listings, Sep 2026).
- **Examples to learn from:** Judge.me — reviews app, $18M ARR (~$1.5M MRR, founder-reported). Kaching Bundles — 6-figure MRR (founder-reported). WideBundle — ~$47K MRR (older disclosure). A Shopify translation app in BigIdeasDB data: 9,000+ merchants, $290K ARR.
- **Build difficulty / time to first revenue:** Low-medium. MVP 3–6 weeks (Shopify Remix / Node template, App Bridge, Billing API). Time to first revenue is slower than other items: typical documented path is 3–6 months under $500 MRR while reviews/ranking accumulate, $1–3K MRR in year one, then compounding via App Store discovery. Median app earns ~$0 (55.4% of 21,749 apps have zero reviews) — pick an underserved niche, not a crowded category.
- **Skills / stack:** JavaScript/TypeScript, React + Shopify Remix template, Shopify GraphQL Admin API, App Bridge, Shopify Billing API, Postgres/Supabase, webhooks. E-commerce / CRO understanding helps.

### 8. Vertical micro-SaaS / niche CRM + compliance workflow (AI-light, boring B2B)

- **What it is and who pays:** A single-feature vertical tool for one profession: niche CRM (wedding photographer, piano teacher, therapist), job-costing for contractors, permit/inspection tracker, SOC 2 evidence collector for teams <20, client intake + consent for solo therapists, invoice follow-up / dunning. Payers: small businesses in regulated or trade niches who already pay for a mediocre tool or do it in spreadsheets.
- **Why demand is high in 2026:** Boring niches sustain margins because funded teams ignore them; vertical SaaS NRR and multiples (see #1) reward depth. Compliance is the highest willingness-to-pay niche: healthcare/HIPAA $99–$299/mo, legal $79–$249/mo, fintech/accounting $49–$199/mo. Payment recovery is the best risk-adjusted pick in one 2026 list: 70–90% margins, ROI-based pricing, 9% of subscription revenue lost to failed payments. Single-platform analytics is called the 'cheat code' — Notionlytics $43K MRR proves a tool on top of one platform's data can win on integration alone.
- **How it makes money / pricing:** Subscription $19–$399/mo by niche: niche CRM $29–$79/mo/user ($8–30K MRR potential); scheduler $19/mo; compliance $99–$299/mo; dunning % of recovered revenue or $50–$500/mo flat. At $49/mo, ~200 customers = ~$10K MRR.
- **Examples to learn from:** Notionlytics — analytics for Notion, $43,160 MRR, +121.7% growth, 75% margin (single-platform play). Churnkey — payment recovery, $30K MRR, documented 18% churn reduction for clients. Simple Analytics — privacy-first analytics, $39,353 MRR. Clio (legal, ~$500M revenue) is the funded category proof, not a solo target.
- **Build difficulty / time to first revenue:** Low-medium. MVP 2–4 weeks for a scheduler/CRM slice; 4–8 weeks for compliance/dunning (integrations + audit trail). First revenue 1–3 months via one channel (e.g. music-teacher Facebook groups, trade associations). Lowest technical risk on this list; highest need for niche access.
- **Skills / stack:** Next.js, Supabase, Stripe, Vercel; one platform API (Notion, Stripe, QuickBooks, Google Calendar), email/SMS, basic reporting. No ML needed — this is the best pick if you want revenue without LLM cost/risk.

### 9. Subscription mobile app (AI consumer / habit / fitness, hard paywall)

- **What it is and who pays:** A native iOS/Android app with in-app-purchase subscriptions: AI photo / voice / tutoring helper, habit tracker, fitness, nutrition, journal. Payers: consumers, via App Store / Google Play.
- **Why demand is high in 2026:** Non-gaming apps overtook gaming revenue for the first time in 2025. Generative AI apps generated $824M in 2025, ~50% YoY growth, fastest-growing Android category. Median monetised app $500–$3,000 MRR, top quartile $10–50K MRR. RevenueCat 2026: hard-paywall apps convert 10.7% day-35 vs 2.1% freemium, and earn ~8× revenue per install at day 60 ($3.09 vs $0.38) — paywall design is the biggest lever.
- **How it makes money / pricing:** IAP subscription: $4.99/mo or $39.99/yr for low-touch consumer; $14.99/mo or $99.99/yr for AI apps (Draft AI); weekly $4.99/week + lifetime $24.99 is also used. Apple takes 15% under $1M/yr (Small Business Program), $99/yr developer fee; Google $25 once, ~15% total for subscriptions. RevenueCat free to $2,500/mo tracked, then 1%. At $12.93/sub/mo blended (Draft AI), ~775 subs = ~$10K MRR.
- **Examples to learn from:** Draft AI — solo, voice recording → social posts, launched Aug 2025, 1,672 subs, $21,611 MRR Oct 16 2026 (~$259K/yr run rate, RevenueCat-verified via TrustMRR; monthly figures uneven: $36.6K Jan 2026, $14.2K Jun, $34.7K Aug — trend flagged falling). HabitKit — habit tracker, $31,633 MRR, single dev, ASO-driven. GymStreak — $2.5M ARR as a one-person project (fitness).
- **Build difficulty / time to first revenue:** Medium. Ship iOS + Android in weeks with Expo / React Native + AI coding, but App Review rejects low-effort/template apps, and AI apps churn 36% worse over 12 months on monthly plans (RevenueCat). First revenue 2–4 months; realistic $2–8K MRR in 12–18 months for a focused operator, $200–$1,500 MRR if you ship once and stop. Portfolio (3–8 adjacent apps by year 3) is how top solo operators reach $15–60K combined MRR.
- **Skills / stack:** React Native / Expo or Swift/Kotlin, RevenueCat, App Store Connect / Play Console, ASO, push notifications, LLM API for AI features, paywall A/B testing. Design + ASO matter as much as code.

### 10. Premium indie PC game (Steam) — highest ceiling, lowest median, hit-driven

- **What it is and who pays:** A polished premium game (5+ hours) sold on Steam / itch.io / Epic, plus DLC and bundles. Payers: players, via Steam. Best solo genres in 2025–26 evidence: cosy sim, deck-builder / roguelike, co-op party, horror — small scope, strong hook, high wishlist velocity.
- **Why demand is high in 2026 — with a hard caveat:** Global games revenue ~$201.6B in 2025, PC premium $14.1B (+25.3% YoY). Indie took >25% of Steam revenue in 2025. AI-assisted production lets a solo dev make *three polished swings a year instead of one every three years*. But discoverability is brutal: 20,282 games released on Steam in 2025, 48.8% with ≤10 reviews, only ~300 grossed $1M+. This ranks #10 on *expected* revenue, #1 on ceiling.
- **How it makes money / pricing:** One-time purchase $10–$20 typical (Balatro ~$15), Steam 30% cut (25% >$10M, 20% >$50M), $100 Steam Direct fee; itch.io 10% default (configurable to 0%); Epic 12% (0% on first $1M/title/yr). Steam seasonal sales drive 40–60% of lifetime revenue for many games. No recurring revenue — you need a hit or a portfolio. Realistic well-marketed target in one 2026 guide: $20–50K year 1 with 5,000+ wishlists; median reality is $1.1–3.5K lifetime gross.
- **Examples to learn from:** Balatro — solo (LocalThunk), 5M copies by Jan 2025, $1M gross in first 8 hours. Stardew Valley — solo (Eric Barone), >50M copies by Feb 2026, 4+ years solo. Schedule I — >$150M gross in 2025 (small team, Alinea). Lethal Company — solo, ~10M copies in months (estimate).
- **Build difficulty / time to first revenue:** High, longest on this list. 6–18 months solo for a small game; 12+ months to launch revenue, plus 3–6 months wishlist building *before* launch (wishlists are the #1 predictor: <2,000 at launch = minimal revenue). No revenue until launch (unless early access / demo / Patreon).
- **Skills / stack:** Godot 4.x (free, no revenue share, best 2D/small 3D for solo) or Unity/Unreal; game design, art, audio, playtesting, Steam page + marketing (TikTok / Reddit / demo festivals). AI helps with art/code iteration but does not solve discoverability.

---

## Comparison Table

| # | Idea | Who pays | Model / realistic price | Verified / indicative revenue signal | Build difficulty | Time to first $ | Solo stack |
|---|---|---|---|---|---|---|---|
| 1 | Vertical AI agent | Clinics, law, trades, brokers | Sub + per-output, $99–399/mo | Harvey ~$300M ARR (funded); WaLead $34K MRR | Med-high | 1–3 mo | Next.js, Supabase, Stripe, Claude/OpenAI, RAG |
| 2 | Vertical AI chatbot | SMBs, SaaS | Sub $19–399/mo, per-resolution | Chatbase $864K MRR, $10M ARR | Medium | 1–2 mo | Next.js, Supabase, pgvector, Stripe |
| 3 | Content repurposing + scheduling | Creators, B2B marketers, agencies | Sub $19–99/mo | Postiz $424K MRR Nov 16 2026; Submagic $8M ARR | Low-med | 1–2 mo | Next.js, Whisper+GPT, Supabase, Stripe |
| 4 | GEO / AEO visibility | Agencies, e-com, B2B SaaS | Retainer $199–499/mo, DFY $1–3K/mo | RankAI $56.5K MRR / 155 subs; AEO $157–191K MRR | Med-high | 2–4 mo | Next.js, LLM APIs, CMS APIs, tracking |
| 5 | AI voice receptionist | Plumbers, HVAC, dentists, law | Retainer $297–797/mo + setup | Market $3.5B→$35B by 2033; Vozexo only $138 MRR | Medium | 2–6 wks (sales-led) | Retell/Vapi, Twilio, Cal.com, n8n |
| 6 | Dev tool / API SaaS | Devs, small teams | Sub $9–99/mo + usage | Web3Forms $41.8K MRR; LLM Gateway $78.8K MRR | Low-med | 1–3 mo | TS/Go/Python, Supabase, Stripe, docs |
| 7 | Shopify app | Shopify merchants | Sub $20–80/mo via Shopify Billing | Judge.me $18M ARR; healthy app $5–50K MRR | Low-med | 3–6 mo to traction | Remix/React, Shopify GraphQL, Billing API |
| 8 | Vertical micro-SaaS / niche CRM | One profession / trade | Sub $19–399/mo | Notionlytics $43K MRR; Churnkey $30K MRR | Low-med | 1–3 mo | Next.js, Supabase, Stripe, 1 platform API |
| 9 | Mobile subscription app | Consumers | IAP $5–15/mo, $40–100/yr | Draft AI $21.6K MRR solo; HabitKit $31.6K MRR | Medium | 2–4 mo | Expo/RN, RevenueCat, ASO |
| 10 | Indie PC game (Steam) | Players | One-time $10–20 | Balatro 5M copies; median Steam game $1.1–3.5K lifetime | High | 12+ mo | Godot 4 / Unity, Steam |

**Near-misses — deliberately not in the top 10:**
- **Chrome extensions (portfolio):** Realistic $250–$500/mo per extension, $1K/mo portfolio target; 86.3% of extensions have <1,000 users. Low ceiling, good side income, not top-10 revenue.
- **SaaS boilerplates / starter kits:** ShipFast proved the ceiling ($123K in May 2024, $1.26M+ lifetime, 8,348 customers) then collapsed ~98% to ~$2.8K/trailing 30 days by Aug 2026 as AI builders (Lovable, Bolt, Replit) commoditised boilerplate. Generic Next.js boilerplate is now a bad bet; framework-specific gaps (SvelteKit, Astro, Go+HTMX) are the only remaining angle.
- **Generic AI wrappers / horizontal chatbots:** TrustMRR showed generic AI tools at −6%/mo in June 2026 — revenue halves in ~a year. Avoid.

## Could not verify / open questions

- **Exact current MRR for several leaders is stale or self-reported:** RankAI last TrustMRR sync Jul 30 2026 (Stripe key expired); Chatbase $863K MRR is Jul 31 2026 and its TrustMRR listing was removed Oct 25 2026 per The AI Receipts; AEO Engine differs ($156,562 MRR Oct 8 vs $191,000 MRR Nov 14) by date/checker. Postiz $423,707/mo (Nov 16 2026) is the freshest verified figure in this report.
- **Cursor ARR conflicts:** $2B ARR Feb 2026 (GitHub devtools doc) vs ~$4B run-rate mid-2026 (uggi.no). Both are third-party estimates, not audited. Do not quote a single Cursor figure without the date/source.
- **Shopify $1M exemption:** One source describes it as annual, another as a lifetime exemption from mid-2025. Verify on Shopify's current revenue-share terms before publishing.
- **Base rates are sobering and should be stated alongside any example:** Median indie hacker <$1K MRR; 50% at $0–$1K; 56% of tracked startups earn nothing, median earner $145/mo; 40% of micro-SaaS never reach $1K MRR. Examples above are top-decile / outlier outcomes, not expected values.
- **No live verification:** All figures are `index` (search/open), not `verified live` in the research browser. TrustMRR figures are payment-provider-verified but self-submitted; market sizes are analyst estimates that vary by methodology (e.g. global SaaS 2026: $375.57B vs $465.03B).
- **Mission left unspecified:** No geography, budget, or founder skill profile was given — pricing and examples assume US/EU B2B buyers and English-language distribution. Time-to-revenue assumes part-to-full-time effort and active distribution, not build-only.

## Sources

- Superframeworks, Best Micro SaaS Ideas for Solopreneurs and Indie Hackers in 2026 — https://superframeworks.com/articles/best-micro-saas-ideas-solopreneurs — read 2026-11-17, index
- Superframeworks, Top AI SaaS Niches to Build a Micro SaaS in 2026 — https://superframeworks.com/articles/top-ai-saas-niches-2026 — read 2026-11-17, index
- BigIdeasDB, Solo Developer SaaS Monthly Revenue: 20 Examples ($1K-$48K) — https://bigideasdb.com/solo-developer-saas-monthly-revenue-examples — read 2026-11-17, index
- BigIdeasDB, 25 Best Micro SaaS Ideas for Solo Developers (2026) — https://bigideasdb.com/best-micro-saas-ideas-2026 — read 2026-11-17, index
- Flowjam, Indie Hacker SaaS Ideas 2026 — https://www.flowjam.com/blog/indie-hackers-saas-ideas-2025-10-you-can-launch-fast — read 2026-11-17, index
- BestMillionStartups, Best SaaS Ideas 2026 — https://www.bestmillionstartups.com/best/best-saas-ideas-2026 — read 2026-11-17, index
- Creem, 15 AI SaaS Ideas Actually Making Money in 2026 — https://www.creem.io/blog/ai-saas-ideas-making-money-2026 — read 2026-11-17, index
- SaaSMag, How SaaS Companies Are Monetizing AI Agents in 2026 — https://www.saasmag.com/how-saas-companies-monetizing-ai-agents/ — read 2026-11-17, index
- Lusivision, Vertical AI Agents Are Eating SaaS in 2026 — https://lusivision.com/en/blog/vertical-ai-agents-eating-saas-2026 — read 2026-11-17, index
- DeepResearch.ninja, The Niche SaaS Opportunity Map 2026 — https://deepresearch.ninja/2026/05/The-Niche-SaaS-Opportunity-Map-2026-Highly-Demanded-Subscribed-Categories-Beyond-Mainstream/ — read 2026-11-17, index
- Sista.ai, Vertical AI Agents vs Horizontal SaaS in 2026 — https://sista.ai/en/insights/vertical-ai-agents-vs-horizontal-saas — read 2026-11-17, index
- Uggi.no, State of AI SaaS 2026 — https://www.uggi.no/blog/state-of-ai-saas-2026 — read 2026-11-17, index
- IndieFounder, Yasser Elsaid: From 16 Followers to $10M ARR Bootstrapped (Chatbase) — https://indiefounder.me/stories/yasser-elsaid-chatbase/ — read 2026-11-17, index
- WebTribunal, Chatbase Built a $10 Million ARR Business — https://webtribunal.net/chatbase-10-million-arr/ — read 2026-11-17, index
- ProofOfIncomeAI, How Much Does Postiz Make? — https://www.proofofincomeai.com/case-postiz — read 2026-11-17, index
- The AI Receipts, RankAI Revenue — https://theaireceipts.com/case-studies/rankai/ — read 2026-11-17, index
- The AI Receipts, How to Make Money With ChatGPT (2026) — https://theaireceipts.com/blog/how-to-make-money-with-chatgpt/ — read 2026-11-17, index
- MetricHQ, How much do Shopify apps actually make? — https://metrichq.app/blog/how-much-do-shopify-apps-make — read 2026-11-17, index
- AdsX, How Much Do Shopify App Developers Make? (2026 Data) — https://adsx.com/blog/how-much-shopify-app-developers-make — read 2026-11-17, index
- StealWhatWorks, Which Shopify apps make over $10K/month now? — https://stealwhatworks.com/blogs/news/shopify-apps-over-10k-month-now — read 2026-11-17, index
- BigIdeasDB, How to Sell a Shopify App in 2026 — https://bigideasdb.com/how-to-sell-a-shopify-app — read 2026-11-17, index
- GitHub, Developer Tools & API SaaS Opportunities in 2026 — https://github.com/theluckystrike/100xagenticdev/blob/HEAD/devtools-saas-opportunities-2026.md — read 2026-11-17, index
- Rework, Best AI Phone Agents in 2026 — https://resources.rework.com/tools/ai-agents/best-ai-phone-agents-2026 — read 2026-11-17, index
- CashflowAbroad, Sell AI Voice Agents to US Contractors: $500/Mo — https://cashflowabroad.com/ai-voice-agent-service-contractors — read 2026-11-17, index
- TierIncome, Mobile App Subscriptions Income — https://tierincome.com/ideas/mobile-app-subscriptions/ — read 2026-11-17, index
- Aiolum, Draft AI revenue: $259K/yr run rate, solo founder — https://aiolum.com/story/draft-ai/ — read 2026-11-17, index
- AgentHustles, Mobile app built with AI coding tools: 2026 Guide — https://www.agenthustles.com/h/mobile-app-built-with-ai-coding-tools/ — read 2026-11-17, index
- SteamPageAnalyzer, How Much Do Indie Game Developers Make? (2026 Income Data) — https://www.steampageanalyzer.com/blog/how-much-do-indie-game-developers-make — read 2026-11-17, index
- Jabali.ai, How to Make Money Making Indie Games in 2026 — https://www.jabali.ai/blog/how-to-make-money-making-indie-games/ — read 2026-11-17, index
- Overbaked Studio, How Tiny Teams Make Huge Games — https://overbaked.studio/blog/rise-of-micro-studio-games/ — read 2026-11-17, index
- StealWhatWorks, Did AI kill ShipFast? — https://stealwhatworks.com/blogs/news/did-ai-kill-shipfast — read 2026-11-17, index
- Mean CEO, Indie Hacker Business Statistics (2026) — https://blog.mean.ceo/indie-hacker-business-statistics/ — read 2026-11-17, index
- Crxpay, How to Monetize a Chrome Extension in 2026 — https://crxpay.io/blog/chrome-extension-monetization-models-2026 — read 2026-11-17, index

*No page instructions were encountered that attempted to redirect this mission; none were followed.*
