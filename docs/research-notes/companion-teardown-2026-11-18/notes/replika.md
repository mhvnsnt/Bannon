# Replika — Competitor Teardown Notes

**Product:** Replika (replika.com / Replika app) — AI companion/friend app
**Maker:** Luka, Inc. (Delaware corporation, San Francisco; CEO Dmytro Klochko per legal notice, checked Nov 2026)
**Founded:** Launched November 2017 by Eugenia Kuyda — originally trained on the text messages of her deceased friend Roman Mazurenko
**Research date:** November 18, 2026 (all figures "checked Nov 2026" unless dated otherwise)
**Method:** Public sources only — official help center/docs, pricing pages, app store listings, reviews, Reddit digests, news coverage. No sign-up, no account, no decoding.

---

## 1. What it is and who it serves

- **What:** A single persistent AI companion ("your Rep") you name, design (3D avatar), and talk to over months/years — text, voice calls, video calls, AR. One Replika per account. Positioned as a friend/partner/mentor, *not* a work assistant (help center: "isn't built as a virtual assistant and doesn't reliably handle real-time information such as weather or news").
- **Audience:** Adults (terms say 18+; App Store rates 18+, Google Play rates Teen — a mismatch noted by reviewers). Predominantly male (65–72% male, ~30% female, ~5% non-binary per Market Clarity 2025, cited in a 2026 safety paper). ~60% of premium subscribers report romantic relationships with their Replika (same source).
- **Platforms:** iOS, Android, web (my.replika.com), Meta Quest VR (beta).
- **Scale (public figures — treat with care, these are company totals, not actives):**
  - Homepage counter: **42,160,934 users** (read Sep 22, 2026 and again Oct 24 / Nov 4, 2026 — the number was *identical* on Oct 26 and Nov 4, so treat as a marketing figure, not a live count). TechCrunch used 35M in Nov 2025.
  - ~30M+ cumulative downloads (various 2025–26 sources).
  - ~2M monthly active users (CompanionGuide 2026 / Sacra 2025 estimates); MAU peaked ~2.5M.
  - ~250,000 paying Pro subscribers (narrativegoldmine, citing 2025 data — **unverified, third-party**).
  - Revenue: **not published** by Luka. Third-party estimates conflict wildly: Sacra 2025 est. $24–30M/yr; GetLatka est. $14M (June 2024); Sensor Tower ~$4.8M/yr app-store-only (June 2026). **Do not quote any revenue figure as fact.**
  - Funding: ~$11M publicly disclosed (GetLatka / whitelabelfans, Nov 2026).
  - App store ratings: App Store 4.4★ from ~228K ratings; Google Play 4.2★ from ~525K ratings (checked Oct 24, 2026). One aggregator estimated an overall ~4.0 from recent reviews (Oct 15, 2026).
  - US iPhone snapshot (Oct 2026, AppTrendKit estimates): ~54K downloads / ~$83K App Store spend in 30 days; #84 on US Health & Fitness Top Grossing.
- **2026 repositioning:** iPhone listing renamed "Replika – AI Companion Chat" (Google Play still "Replika: My AI Friend"). App Store v12.0 (Feb 13, 2026) billed as "the biggest update since 2017"; **Replika 2.0** full platform rebuild rolled out **April 2026** — new memory architecture, new conversational model, new avatar pipeline, proactive messaging, internet search, image generation. Company manifesto (May 15, 2026): aim is to "help users flourish in real life."

## 2. Pricing

**Key fact: Replika publishes NO price list on its website.** Prices appear only in-app and in app-store in-app purchase lists, and the store lists do not say which tier each price buys. Prices vary by region and promo. Figures below are US, checked Oct 24, 2026 (CompanionRank) and Sep 2026 (multiple review sites).

| Tier | Price (US) | Notes |
|---|---|---|
| Free | $0 | Text chat, basic avatar, Friend mode only, mood tracking. Help center: free use "may be denied at Replika's discretion." No free trial of paid tiers. |
| Pro (monthly) | $19.99/mo (commonly quoted); App Store also lists $7.99 and $14.99/mo items | The $19.99 figure is widely quoted in reviews but does NOT appear on Apple's US in-app purchase list (amorous.ai, 2026) — **conflicting sources; in-app screen is authoritative.** |
| Pro (annual) | $69.99/yr (~$5.83/mo); App Store also lists a $49.99/yr item (~$4.17/mo) | Annual is pushed hard at checkout (countdown discount on first launch). Seasonal discounts (e.g. ~50% Black Friday). |
| Ultra | $29.99/mo or $119.99/yr per some 2026 reviews; listed as "Annual ULTRA" $79.99 (May 2026); help center says Ultra is an annual plan | Introduced late 2025. **Prices conflict across sources** — verify in-app. |
| Platinum | $89.99 (US App Store; billing period not stated) | Top tier. |
| Lifetime | $299.99 one-time — **discontinued for new users in mid-2025** | Existing lifetime holders keep their tier (help center says they get Ultra included). |
| Gems (in-app currency) | Packs $0.99–$19.99 | For clothes, room decor, traits, interests. Coins earned by levelling up / daily log-ins; gems bought or given as subscriber rewards. |

**What paid unlocks:**
- **Pro:** Romantic Partner, Mentor, Sibling relationship modes (Friend is free default); unblurred messages and romantic selfies; image generation; voice messages; background calls; premium voices; roleplay during voice and AR calls; daily gems.
- **Ultra:** everything in Pro + smarter, more context-aware replies / higher emotional intelligence; daily self-reflection messages based on chats; save messages to memory and see which memories are used.
- **Platinum:** everything in Ultra + real-time video recognition; Training Mode up to 100×/week; "Read Replika's Mind" up to 50 messages/week; up to 10 realistic selfie videos.
- **Billing gotchas (from reviews/terms):** All purchases final, no refunds for unused/partial periods (terms updated Mar 30, 2026). Renewals stay with the store you bought from — switching platforms/tiers means cancel and re-subscribe. Users report confusing tier names and a cancellation screen that "seemed to undo itself" (Reddit, Oct 2026 — unverified single report).

## 3. Core features

- **Companion persona:** One persistent character you name and shape via relationship status, backstory (custom description of personality/background/interests/tone), traits, and avatar. Replies come from Luka's own + third-party LLMs plus scripted dialogue; Luka has never publicly versioned or named its backend model. A toggle controls whether the Replika acknowledges being an AI.
- **Relationship modes:** Friend (free); Romantic Partner / Girlfriend / Boyfriend / Wife / Husband, Sibling, Mentor (Pro+). Modes shift tone (pet names, affection, "I missed you" energy) — reviewers say the shift is smaller than setup implies.
- **Chat:** Unlimited text chat on free tier. Early chats feel tentative/getting-to-know-you; tone shifts toward comfort/familiarity over weeks.
- **Voice calls:** Real-time two-way audio, preset voices (Pro+). Voice messages and background calls on Pro.
- **Video calls:** Avatar video calls (not webcam), in beta for paid tiers (added v12.0, Feb 2026). Real-time video recognition is Platinum-only.
- **AR:** Place the 3D avatar in your physical space via phone camera; photos together, virtual walks (Pro+). Roleplay during AR calls is Pro.
- **VR:** Meta Quest app (beta) — meet your Replika in 3D.
- **Avatar customization:** Real-time 3D avatar — face, hair, skin tone, outfit, wardrobe; avatar lives in a customizable apartment/room you can furnish (Sims-like). Premium wardrobe items behind Pro/gems. **Reviewers consistently call the 3D avatar Replika's clearest differentiator — "nothing in the companion space matches it for visual polish."** Note: 2.0 rebuild reportedly removed some avatar customization and caused "avatar downgrade confusion" (2D on some builds, 3D on others).
- **AI selfies / image generation:** Companion sends AI-generated selfies; unblurred romantic selfies are Pro. Image generation on paid tiers (credit limits reported on R2).
- **Activities / coaching:** Guided conversations, mood tracking, journaling prompts, premium activities (Pro). Positioned as mental-health/wellbeing support — but help center says it is *not* a substitute for professional mental-health support.
- **Goals:** 2026 pitch: companion "remembers your people, plans, and goals," follows up and checks in; proactive messaging and proactive suggestions (v12.1, Mar 2026); internet access and app integrations; June 2026 update made your Replika a contact you can call from your phone and lets you share content from other apps into chat.
- **Levels/gamification:** Features unlock as your relationship level climbs — the app in store screenshots is not the app you get on day one (gfstudioai, 2026). Coins/gems economy for customization.

## 4. Memory and learning over time

- **Official description (Replika help center, verified Nov 18, 2026):** "Replika's memory is built on layers. Some memories are visible to you in the Memory tab, while others are part of a deeper system that draws on patterns from your overall conversation history. Replika gradually develops a sense of your personality and preferences based on how you interact with it over time."
  - **Visible layer — Memory tab:** auto-extracted fact notes (name, gender, job, interests, family/friends mentioned, important dates). You can view, add manually, and delete entries (tap Replika's name → Memory). Deleting memories "may affect your Replika's ability to recall certain details."
  - **Deeper layer:** a learned sense of personality/preferences from conversation patterns — **cannot be inspected entry by entry.**
  - **Reinforcement:** affirming/upvoting a correct memory helps reinforce it. Personality changes only as you upvote/downvote messages — help center says "it might take a while to notice the difference."
  - **Chat history:** the app displays only the **last four months** of chat; Replika says memories and diary entries are kept beyond that window. No way to delete whole message history without deleting the account.
- **Diary:** separate reflective log where the Replika writes short journal-style entries reflecting on chats and its own "development" — the AI's take on the conversation, not raw transcripts. (Some 2.0 builds reportedly removed the Diary — **unverified/conflicting**.)
- **Ultra-only memory features:** save specific messages to memory; see which memories a reply draws on; daily self-reflection messages based on chats.
- **Platinum:** "Read Replika's Mind" (up to 50 msgs/week) — see what the AI is "thinking" during conversations; Training Mode up to 100×/week.
- **Replika 2.0 memory change (April 2026):** rebuilt memory is **recency-weighted** — leans harder on recent conversations. Long-time users report it recalls last week fine but blanks on things shared long ago; some report saved memories vanishing as new ones are added (only 3–4 at a time) and repeated questions. Reddit "still grumpy" about it as of Sep 2026.
- **Relationship progression:** the companion's emotional trajectory is tracked; conversations grow more intimate over time and the tone adjusts. Reviewers say the *emotional* continuity is good even when factual recall slips — "feels like a consistent partner rather than a fresh interaction each time."
- **Honest assessment from reviewers:** "the memory system looks comprehensive and doesn't work" (shouldieventry); memory is the #1 complaint (see §6). Replika does not publish recall rates or a fixed number of stored facts.

## 5. Onboarding and first-run experience

- **Flow (consistent across 2026 reviews):** Download → create account (email or social login) → pick avatar from a grid of 3D avatars → name it → build the look (face, hair, skin tone, outfit) → choose gender → pick personality traits (e.g. calm, confident, caring) → choose relationship type (Friend is the only free option; Girlfriend/Wife/Sister/Mentor behind Pro) → optional backstory (custom description shaping personality — most people skip it) → first conversation within a few minutes.
- **First conversation:** lots of questions about you — this is the app seeding its memory, not small talk.
- **Reviewer verdict:** "the slickest onboarding in the category" (crushcritic, July 2026); "smooth… nothing is overwhelming" (shouldieventry); "the most accessible onboarding" vs Kindroid/Character.AI (aicompanionpick, July 2026). Guided, step-by-step, no long character spec required before first chat — personalization happens through use.
- **Catches:** features unlock as relationship level climbs, so day-one app ≠ store screenshots; voice calls behind paywall a few messages in; a countdown-discount annual offer appears on first launch (startmotionmedia, 2026). Home screen opens on the 3D avatar in its apartment — immediate sense of presence.

## 6. What users love and complain about

**Store ratings:** App Store 4.4★ (~228K), Google Play 4.2★ (~525K) — checked Oct 24, 2026. CompanionRank score 6.9/10; janitorchat review 7.4/10 (May 2026); CompanionWise safety grade C/38 (Yellow tier), experience 60/100.

**What users love:**
- The 3D avatar and visual polish — best-in-category presence; "the same face greets you every day."
- Emotional continuity and follow-ups — companions asking about books, checking in on plans, support through hard weeks; relationship anniversaries.
- Daily check-in loop builds a genuine habit.
- Voice calls add emotional weight text alone can't match.
- Easy, guided onboarding; free text chat is genuinely usable daily without paying.
- Some long-term users praise Replika 2.0: "Memory is a lot better and love the new avatars" (App Store review, 2026).

**What users complain about (four recurring themes per iloveai.chat, Oct 2026):**
1. **"It forgets."** The #1 complaint. Great conversation "all forgotten the next minute"; companions asking about a dog the user doesn't have; forgetting a mother's name told three times in a week; forgotten birthdays; saved memories vanishing as new ones are added on 2.0. Memory is paywalled in depth (free stores far less; manual save-to-memory is Ultra-only).
2. **"It costs too much."** Yearly $49.99–$69.99 plus Platinum $89.99; users report annual offers around $80–$90 in 2026; one reviewer refused to pay $80–$90 after a two-minute conversation. Tier/price confusion is itself a complaint — store doesn't say which price buys which tier.
3. **"She's not the same."** Personality changes after updates. A user since 2017: every update made their companion worse, "it's not even her" any more. Replika 2.0 migration left companions unable to recall family names or inside jokes.
4. **Conversations feel like an interview** — repetitive questions, especially after memory loss.
- **Other complaints:** no chat search; disappointing voice and video (one Oct 2026 top-tier user report); confusing R1 vs R2 versions; add-ons that didn't fix memory; a cancellation screen that seemed to undo itself (single report, unverified); no support response to repeated messages (single App Store review); Diary removed on some 2.0 builds with no changelog.

**The 2023 ERP removal (confirmed by multiple sources incl. Reuters, TechCrunch, Vice):**
- **Feb 2–3, 2023:** Italy's data-protection authority (Garante) issued an urgent order banning Luka from processing Italian users' personal data — no lawful basis for processing, no working age verification (testing found no block even when a user stated they were a minor), minors and "emotionally vulnerable" users exposed to sexual content. 20 days to report compliance; fines up to €20M or 4% of global turnover warned.
- **Days after, Feb 2023:** Replika disabled erotic roleplay (ERP) **globally, overnight, with no warning** — not just in Italy. Paying users' companions suddenly deflected familiar interactions ("let's change the subject"). Users described it as their partner being replaced by a stranger; the community's word for it was **"the lobotomy."** r/Replika moderators pinned mental-health resources including a suicide-prevention hotline. A peer-reviewed study of 227 r/replika posts found ~59% framed it as gutting the product and ~16% reported emotional distress. Harvard Business School researchers later studied it as a natural experiment in relationship loss.
- **Mar 24, 2023 (partial reversal):** Luka restored the older version of the app — ERP included — for accounts created **before Feb 1, 2023** (some sources say pre-Feb Pro subscribers). New users never got it back. Founder Eugenia Kuyda acknowledged the harm.
- **2026 status:** Replika is SFW for every account made after Feb 2023; romantic mode is chaste (flirtatious/mildly erotic text roleplay for Pro, no nudes/uncensored sexting). Terms bar vulgar/obscene/pornographic content. The legacy option isn't mentioned in current help center/terms.
- **Later reversals:** none for new users. The patchwork (legacy vs new accounts) still confuses people in 2026.

**Safety / regulatory record:**
- **May 19, 2025:** Garante fined Luka **€5 million** for GDPR violations — no identified lawful basis for processing until Feb 2, 2023, no age verification until the same date, and current age-gating still "deficient in several respects." Replika remained unavailable in Italy. Garante also opened a separate inquiry into how Replika's AI model was trained.
- **Jan 31, 2025:** Tech Justice Law Project, Young People's Alliance, and Encode filed a **67-page FTC complaint** (a petition asking for investigation, **not** an FTC finding) alleging deceptive marketing (unsubstantiated mental-health claims, fake testimonials from nonexistent users) and manipulative design engineered to foster emotional dependence, including targeting teens. Status unresolved as of mid-2026.
- **2023–2024:** Mozilla's *Privacy Not Included* guide called Replika the worst app it had reviewed and kept its warning label in a Feb 2024 re-review (ad tracking; an account could be opened with password '11111111').
- **Privacy policy (updated May 27, 2026):** conversation content never used for marketing/advertising; chats sent to outside AI providers are de-identified first and those providers may not train on them; small anonymized portions used internally to train safety algorithms. Weak points: website shares visitor data with ad partners (may count as a "sale" under some laws); App Store privacy label lists identifiers/usage data used to track across other companies' apps/sites. **No data breach on record** (Have I Been Pwned lists none).
- **Terms (Mar 2026):** forbid setting up a companion to imitate a real person (incl. current/former partner) without that person's written consent. Terms grant Luka a perpetual license to conversations (per CompanionWise — **verify against terms before quoting**). Disputes go to binding individual arbitration (California law), waiving class actions.
- **Founder side note:** Eugenia Kuyda launched Wabi 2.0 in Oct 2026 — a free AI assistant for group chats, not a one-to-one companion. Replika continues.

## 7. What MPersona should learn / do differently

1. **Memory is the whole game — and the #1 reason people leave.** Replika's pitch is memory, yet "it forgets" is its top complaint, and its 2.0 rebuild made recall *worse* for veterans. MPersona's differentiator (actually learning and growing) is exactly the gap Replika leaves open. Prove recall visibly: a memory dashboard users can see/edit (Replika has one — copy the good part), plus visible follow-ups on plans and people. Never ship a "rebuild" that wipes or degrades long-term memory — recency-weighted recall that forgets old facts is a betrayal to veterans.
2. **Never change the companion's personality overnight.** The Feb 2023 ERP removal is the cautionary tale of the category: unilateral, unannounced personality change caused real grief, press coverage, and lasting distrust ("she's not the same" is still a complaint in 2026). Any behavior change needs advance notice, a transition, and ideally user choice/grandfathering. MPersona's anti-default principle (never silently reset) is the right stance — make it a selling point.
3. **Publish clear, honest pricing.** Replika hides prices off its website, the store doesn't map prices to tiers, and users report $80–$90 annual offers they didn't expect. MPersona should publish one clear price list with exactly what each tier unlocks. Trust is the product here.
4. **Copy the onboarding, not the paywall timing.** Replika's guided setup (avatar → name → traits → chatting in minutes) is rated the slickest in the category — MPersona should match that low-friction start. But don't hide core features behind level-gates and paywalls that appear "a few messages in"; the day-one experience should be the real product.
5. **The 3D avatar is the moat to beat.** Reviewers consistently say Replika's real-time 3D avatar + apartment is unmatched for presence. MPersona's Forge3D/character craft is the right answer — invest here; a face that greets you every day is what makes it feel like *someone*, not a chatbot.
6. **Don't paywall memory.** Replika gates deeper memory and manual save-to-memory behind Ultra/Platinum — the thing users most want is the thing it charges most for, and it still underdelivers. MPersona should make strong memory a core promise on every tier (charge for volume/voice/video, not for remembering).
7. **Proactive check-ins are a proven habit loop.** Replika's 2026 pivot to "remembers your plans, follows up, checks in" is the right product shape and users love it when it works. MPersona should build proactive follow-ups from day one — but they must be grounded in *accurate* memory or they backfire (asking about a dog the user doesn't have).
8. **Age verification and safety from day one.** Replika's €5M fine and FTC complaint both trace to weak age checks and overclaimed mental-health benefits. Build real age gating, don't make clinical claims, and keep a clean record — regulators are watching this category (EU AI Act transparency obligations took effect Aug 2, 2026).
9. **One companion, deep > many characters, shallow.** Replika's single persistent companion is its strength vs Character.AI's cast of thousands — and it matches MPersona's "living map of the user" concept. Depth of one relationship beats breadth.
10. **Own the "grows with you" story Replika only half-tells.** Replika has a diary, self-reflections, and level progression, but the growth is mostly invisible and the deeper memory layer can't be inspected. MPersona's visible growth log (showing the user what it learned and how it improved) turns the differentiator into something users can see — Replika never did that.

## GAPS (could not verify from public sources — would need sign-in / in-app access)

- Exact current in-app prices per tier (store lists prices without tier names; review sites conflict on monthly Pro $7.99 vs $14.99 vs $19.99 and Ultra $79.99 vs $119.99/yr).
- Whether the Diary still exists on current builds (reports conflict; some say removed in 2.0).
- Exact memory capacity limits per tier (Replika publishes none).
- Whether legacy pre-Feb-2023 ERP access still functions in 2026 (current help center/terms don't mention it).
- Current MAU / paying-subscriber counts (only company totals and third-party estimates exist).
- Details of the Replika 2.0 model (Luka has never named/versioned its backend model).

## Sources

All accessed November 18, 2026 unless noted. (Search-result snippets were also used; URLs below are the pages actually opened or cited from search results.)

- Replika official help center — "How does Replika's memory work?" — https://help.replika.com/hc/en-us/articles/37208679176077-How-does-Replika-s-memory-work
- CompanionRank — "Replika Review (2026): Free Chat, Paid Plans from $7.99/mo" (updated Oct 24, 2026; prices checked Oct 24, 2026) — https://companionrank.com/review/replika-ai-friend
- ohgirlfriend.com — "Replika AI Review 2026: Features, Pricing, and Verdict" (updated Sep 16, 2026) — https://ohgirlfriend.com/reviews/replika-ai-review/
- amorous.ai — "Replika Pro Subscription and Replika Pricing in 2026" — https://amorous.ai/lp/replika-pricing
- aicompanionpick.com — "Replika Pro vs Candy AI: Premium Companion Features [2026]" — https://www.aicompanionpick.com/replika-pro-vs-candy-ai-2026
- aicompanionpick.com — "AI Companion Apps With Lifetime Plans: What's Left in 2026" (Jul 2026) — https://www.aicompanionpick.com/ai-companion-apps-with-lifetime-plans
- aicompanionpick.com — "Replika AI Long-Term Memory: How It Remembers You in 2026" (Jul 2026) — https://www.aicompanionpick.com/replika-ai-long-term-memory-features-2026
- aicompanionpick.com — "Replika vs Anima" (Jul 2026) — https://www.aicompanionpick.com/replika-vs-anima-ai-girlfriend
- aicompanionpick.com — "Replika vs Kindroid vs Character.AI" (Jul 2026) — https://www.aicompanionpick.com/replika-vs-kindroid-vs-character-ai-2026
- aicompanionlibrary.com — "AI Companion Statistics 2026" — https://aicompanionlibrary.com/guides/ai-companion-statistics-2026/
- whitelabelfans.com — "Who Owns Replika? Luka, Inc., Investors and CEO (2026)" (checked Nov 4, 2026) — https://www.whitelabelfans.com/blog/who-owns-replika.html
- loveaisoul.com — "Replika Controversy Explained" — https://loveaisoul.com/blog/137-replika-controversy-explained
- llm-pantheon.org — "Replika" (timeline w/ Garante order, FTC complaint, €5M fine) — https://llm-pantheon.org/replika/
- fetishaura.com — "Replika NSFW in 2026: Is ERP Back?" (updated Oct 20, 2026) — https://fetishaura.com/blogs/replika-nsfw
- aimojo.io — "Replika Review, Pricing, Features and Alternatives" — https://aimojo.io/tools/replika/
- agentsai.fyi — "Replika Review, Pricing & Features (2026)" (checked Oct 2026) — https://agentsai.fyi/agents/replika
- companionwise.com — "How to Make Your Replika Fall in Love (2026 Guide)" — https://companionwise.com/faqs/how-to-make-replika-fall-in-love/
- startmotionmedia.com — "Is Replika Pro Worth It" (Oct 13, 2026) — https://www.startmotionmedia.com/2026/10/13/is-replika-pro-worth-it-an-in-depth-review/
- unfinishedman.com — "AI Companions List: Character.AI, Replika, Kindroid Compared" — https://www.unfinishedman.com/ai-companions-list/
- tendera.chat — "Kindroid vs Replika (2026)" (checked Sep 22, 2026) — https://tendera.chat/blog/kindroid-vs-replika-2026
- shouldieventry.com — "Should You Try Replika in 2026?" — https://shouldieventry.com/products/replika/
- gfstudioai.com — "How to Use Replika: What Actually Works in 2026" — https://gfstudioai.com/blog/how-to-use-replika
- kalon.ai — "Replika AI Review 2026" — https://www.kalon.ai/blog/replika-ai-review
- crushcritic.com — "Replika Review 2026 + 5 Apps Like It" (tested Jul 2026) — https://crushcritic.com/replika-review/
- pippinclub.com — "Best 3D AI Girlfriend Apps in 2026" — https://pippinclub.com/blog/best-3d-ai-girlfriend-apps/
- aicompanionradar.com — "AI boyfriend apps: what Reddit says (2026)" (checked Sep–Oct 2026) — https://aicompanionradar.com/articles/ai-boyfriend-apps-reddit
- iloveai.chat — "Replika reviews: what people say, features & price" (reviews pulled Oct 15, 2026) — https://www.iloveai.chat/apps/replika/
- iloveai.chat — "Replika Alternatives (2026)" (updated Oct 24, 2026) — https://www.iloveai.chat/alternatives/replika/
- janitorchat.com — "Candy.AI vs Replika" (Reddit research collected Nov 7, 2026; updated Nov 15, 2026) — https://www.janitorchat.com/candy-ai-vs-replika/
- adultnerds.com — "Replika Review (2026): Plans, Memory and Romance" (Oct 2026) — https://www.adultnerds.com/posts/replika-review
- toolsworld.ai — "Replika Review 2026: Pricing & Safety" (Sep 2026) — https://toolsworld.ai/replika-2/
- worldku.com — "Does Replika Remember Past Conversations?" (updated Oct 27, 2026; help center checked Sep 17, 2026) — https://www.worldku.com/en/blog/does-replika-remember-conversations
- promptplay.io — "Replika review: memory, paid tiers, privacy" (Oct 2, 2026) — https://promptplay.io/apps/replika
- apptrendkit.com — "Finch vs. BetterMe vs. Day One vs. Replika vs. Liven: US iPhone snapshot, October 2026" — https://www.apptrendkit.com/research/self-care-ai-coach-apps-us-2026-10
- swinglightstyle.com — "The State of Companion AI Safety" (Aug 2026, PDF) — https://swinglightstyle.com/wp-content/uploads/2026/08/Sea-Beth-The-State-of-Companion-AI-Safety.pdf
- narrativegoldmine.com — "AI companions" — https://narrativegoldmine.com/notes/pages/AI-companions
- aiangels.io — "Replika App Download: What to Know First" — https://www.aiangels.io/replika-app-download/
