# Oracle Cloud $300 Free Trial — Best Uses for an Independent Builder (November 2026)

**Scope:** New Oracle Cloud account, $300 trial credit, 30 days, builder will **not** upgrade to Pay As You Go. All prices/rates are Oracle list prices as published in November 2026 (Global Price List editions of 1 July – 23 Sept 2026; price trackers checked 18 Nov 2026). Where Oracle's docs conflict with secondary sources, the conflict is flagged.

## Summary

- The $300 buys **any eligible OCI service** for up to 30 days (or until spent), at **discounted trial rates** (Oracle says PaaS bills at IaaS rates during the trial, but publishes no trial rate card — budget at list prices). Oracle's own free-tier page lists the trial-eligible services; **OCI Generative AI and GPU shapes are not explicitly listed there**, so their availability on a trial account is plausible but **unverified** — check in the Console before planning around them.
- **Day 31: everything paid is reclaimed/deleted** (after a 30-day grace period to upgrade, which he won't use); **leftover credits expire worthless**; **Always Free resources keep running untouched** — and the Always Free tier alone (2-OCPU/12 GB Arm VM, 2 micro VMs, 2 Autonomous Databases, 1 MySQL, 200 GB block, 20 GB object, 10 TB egress/month) is a genuine permanent home for the FastAPI app.
- **The winning strategy: spend credits only on things that produce durable, portable value** (sellable assets, demos, trained models, shipped game builds, validated architecture). Do **not** spend credits on 24/7 hosting that duplicates what Always Free already gives for free forever.
- **Top-ranked use:** burst GPU (A10, $2/hr → 150 hrs) and/or on-demand AI inference to build sellable demos and assets for the AI-companion app, FAQ chatbots, and games — if available on the trial account. **Safest high-value use:** big burst VMs for game builds, 3D rendering, and load-testing the app (a few dollars to tens of dollars, fully durable output).
- **Biggest traps:** (1) provisioning more A1 Arm capacity than the Always Free limit — at trial end **all** A1 instances are disabled, then deleted; (2) Object Storage over 20 GB at trial end — **all** objects deleted, not just the excess; (3) GenAI **dedicated clusters** carry a 744-hour minimum (one Large Cohere unit = $17,856) and would vaporize the credit instantly; (4) stopping (not terminating) most GPU/DenseIO/HPC instances keeps billing.

## Findings

### 1. What the $300 trial credits can be spent on (eligible vs excluded)

**Oracle's rule (docs):** "The Free Trial provides you with $300 of cloud credits that are valid for up to 30 days. You can spend these credits on any eligible Oracle Cloud Infrastructure service." — [Oracle docs, Free Tier](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier.htm) (index, read 2026-11-18). The FAQ repeats "all eligible Oracle Cloud Infrastructure services" — [Oracle Free Tier FAQ](https://www.oracle.com/cloud/free/faq.html) (index, page crawled 2026-08-03; key lines re-verified by a third party 2026-11-17).

**Trial-eligible services, per Oracle's free-tier page (verified live 2026-11-18, https://www.oracle.com/cloud/free/):** the page lists each service with the max capacity the $300 buys if spent on that service alone: Compute (up to 4,500 hrs + 500 GB storage), Autonomous Transaction Processing / Data Warehouse (up to 3,338 hrs + 2 TB Exadata storage each), HeatWave/MySQL (up to 5,000 hrs + 550 GB), Database with PostgreSQL, Cache with Redis, Search with OpenSearch, Base Database Service (up to 1,372 OCPU hrs), NoSQL, Database Backup (up to 5 TB), Data Science (up to 4,700 hrs), Functions (up to 112M invocations), Kubernetes/OKE (up to 4,500 hrs), Language, Speech, Vision, Document Understanding, Digital Assistant (tiered pricing), Analytics Cloud, Integration, Java/WebLogic, Visual Builder, Blockchain, Load Balancer (up to 30 days of 4 Gbps), FastConnect, Logging/APM, Identity, Certificates, and Storage (up to 7 TB block + 11 TB object).

**Discounted trial rates:** "Yes, during the Free Trial period of 30 days, your usage rates are discounted… you will just pay the Oracle IaaS rates for all platform services including Oracle Database Cloud, Java Cloud Service (WebLogic), and other services which are normally billed at higher rates." — [FAQ](https://www.oracle.com/cloud/free/faq.html). Oracle publishes no trial rate card. Its own capacity estimate (3,338 Autonomous DB hours for $300) implies an effective trial rate near $0.09/hr vs the $0.336/ECPU/hr list rate — consistent with a deep PaaS discount, but this is an inference; budget at list prices.

**What's NOT clearly eligible / requires caution:**
- **OCI Generative AI:** does **not** appear in the trial services list on oracle.com/cloud/free (live read 2026-11-18). The FAQ's PAYG pitch says upgrading gives "access to the latest portfolio of OCI services, such as artificial intelligence." Treat GenAI availability on trial as **unverified** — check in the Console. (Language/Speech/Vision/Document Understanding **are** trial-listed.)
- **GPU shapes:** not named anywhere in the trial list; the Compute card says only "High-performance VMs and bare metal servers." Oracle says trial availability is "subject to capacity limits." GPU on trial is plausible but **not guaranteed by Oracle docs**; verify in Console. (Same caution in [buildaicurrent.com](https://buildaicurrent.com/credits/oracle-cloud-free/).)
- **No OCI CDN product** exists in Oracle's trial/Always Free lists or price list (only a partner "Global CDN Connect" program) — game-asset delivery means Object Storage + free egress, or a third-party CDN.
- **Capacity limits apply everywhere:** "The capacity limits listed under each service are only estimates… The maximum capacity per service you get can be less if you consume multiple services." Free-tier capacity ("out of host capacity") is a known practical obstacle, especially for Arm shapes in popular regions.
- **Always Free is separate and not charged against credits:** 2 AMD micro VMs, Ampere A1 2 OCPU/12 GB (1,500 OCPU-hrs + 9,000 GB-hrs/mo), 200 GB block, 20 GB object + 50k requests/mo, 10 TB egress/mo, 1 flexible load balancer (10 Mbps), 2 Autonomous Databases (1 OCPU/20 GB each), 1 MySQL HeatWave instance (1 ECPU/50 GB), NoSQL, Email 100/day, etc. — [Always Free Resources doc](https://docs.oracle.com/iaas/Content/FreeTier/resourceref.htm) (index, read 2026-11-18) and live free-tier page. Note the A1 allowance was **halved from 4 OCPU/24 GB to 2/12 in June 2026**; many older guides still quote 4/24 (see Conflicts).

### 2. What happens when the 30-day trial ends

- **Paid resources still running:** "Paid resources that were provisioned with your credits during your free trial are reclaimed by Oracle unless you upgrade your account." — [docs](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier.htm). Per the FAQ: at expiry (30 days **or** credits exhausted, whichever first) you get a **30-day grace period** to upgrade; resources "continue to exist for a few days" then are reclaimed; if you don't upgrade, "your Free Trial service instances and data will be deleted… reclaimed resources can't be recovered—they are permanently deleted." You can no longer create new paid resources after expiry. (One variant: some special trial offers suspend the account immediately at expiry, with 30 days to retrieve data/upgrade, then full deletion.) Oracle's Hosting and Delivery Policies v3.13 (Sept 2026) §6.1 gives a 30-day data-retrieval window for trials — [summary at redtechexperts.com](https://redtechexperts.com/en/blog/oracle-cloud-data-after-subscription-ends/).
- **Leftover credits:** "Any credits that are unused at the end of the 30-day period will automatically expire." — [FAQ](https://www.oracle.com/cloud/free/faq.html). They do not convert, carry over, or refund.
- **Always Free resources:** "After your trial ends, your account remains active. There is no interruption to the availability of the Always Free Resources you have provisioned." — [docs](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier.htm). They keep running indefinitely, subject to: (a) the **idle-reclamation rule** — an Always Free VM may be reclaimed if over any 7-day period CPU p95 <20% **and** network <20% **and** (A1) memory <20%; (b) accounts idle 30+ days may be deemed abandoned and suspended/terminated (FAQ).
- **Two all-or-nothing traps at trial end:**
  - **Ampere A1:** if total A1 provisioned exceeds the Always Free limit (2 OCPU/12 GB), **all** existing A1 instances are disabled and then deleted after 30 days unless you upgrade. Shrink to ≤2 OCPU/12 GB **before** day 30. — [docs](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier.htm) + [FAQ](https://www.oracle.com/cloud/free/faq.html).
  - **Object Storage:** if the tenancy holds more than 20 GB across all tiers at trial end, **all objects are deleted**, not just the excess. Multiply corroborated by secondary sources attributing it to Oracle's Always Free docs — [rythium.com](https://rythium.com/oracle-cloud-free-tier/), [klymentiev.com](https://klymentiev.com/blog/oracle-cloud-free-tier), [reconscribe.com](https://reconscribe.com/free-credits/cloud/) (all checked Oct–Nov 2026). I could not load the Object Storage section of Oracle's Always Free doc directly (the fetched page rendered only the Compute section), so this rests on secondary sources — but it is consistent with the documented A1 rule and universally reported.

### 3. How usage is billed against credits, and where to see the balance

- **Meters:** compute bills per **OCPU-hour + GB-memory-hour** (Flex shapes price CPU and RAM as separate meters); storage per **GB-month**; object storage per GB-month + per 10k requests; egress per GB beyond 10 TB/mo; ADB per **ECPU-hour** + GB storage/mo; GenAI per 10,000 transactions (1 transaction = 1 character); GPUs per **GPU-hour**. Sources: [Oracle Global Price List (PDF, Sept 2026 ed.)](https://www.oracle.com/a/ocom/docs/corporate/pricing/oracle-paas-and-iaas-global-price-list.pdf), [Oracle Cloud Price List](https://www.oracle.com/cis/artificial-intelligence/data-science/pricing/).
- **Granularity:** per-second billing with a **1-minute minimum** for VMs (1-hour minimum for bare metal). "Partial ECPU hours consumed are billed per second with a one-minute minimum" (price list). Stopping a standard VM pauses OCPU/memory billing; attached storage keeps billing. See §5 for GPU exceptions.
- **Key list rates (USD, same in all commercial regions):** E5 Flex $0.0300/OCPU-hr + $0.0020/GB-hr; E4 Flex $0.0250 + $0.0015; A1 Flex $0.01 + $0.0015; A10 GPU $2.00/GPU-hr; ADB serverless $0.336/ECPU-hr (+ $0.0299/GB-mo storage), ADB Developer $0.0391/instance-hr; MySQL HeatWave $0.0366/ECPU-hr (+ $0.04/GB-mo); Object Standard $0.0255/GB-mo, IA $0.01, Archive $0.0026; requests $0.0034/10k; egress 10 TB/mo free then $0.0085/GB (NA/EU/UK). 1 x86 OCPU = 2 vCPUs; 1 A1 OCPU = 1 core.
- **Where to see the balance:** "You can monitor billing and usage and check your balance directly in the **Cost analysis widget on the Console home page**" and on the **Billing & Cost Management** pages; "Oracle sends you a notice when you get close to your credit limit." — [Oracle docs, Monitor the Credit Balance](https://docs.oracle.com/en-us/iaas/Content/GSG/Tasks/signingup_topic-Monitor_Credit_Balance.htm) (index). The free-tier page footnote confirms: "Your credit balance is available to you in the Oracle Cloud Infrastructure Console." Note: Cost Analysis data can lag usage by 24–48 hours (secondary: tomz/agent-skills), so don't cut spending fine to the last dollar. Set a **Budget alert** (Billing & Cost Management → Budgets) at signup — budgets are email alerts only; OCI has no hard auto-stop cap (matters only if he ever upgrades).

### 4. Best-value uses of $300 in 30 days — ranked

Ranking logic: money-making potential × whether the value survives day 31. Anything that is just "rented capacity" scores low; anything producing portable artifacts, demos, or validated knowledge scores high. 30 days = 720 hours.

| Rank | Use | Rough cost (list) | What it produces | Day 31 |
|---|---|---|---|---|
| **1** | **On-demand OCI Generative AI + AI services to build sellable assets/demos** (FAQ-chatbot knowledge bases, companion-app dialogue/persona content, code-review tooling, game narrative, marketing copy) | Large Cohere $0.0156/10k chars → $300 ≈ **192M chars**; Llama 4 $0.0018/10k → ~1.67B chars; GenAI Agents $0.003/10k; Language $0.25/1k txns after 5k free. Realistic heavy use: **$10–$60** | Working demos + content libraries + RAG pipelines that can be sold or shipped; portable (prompts, data, code all exportable) | **Survives** — artifacts live outside OCI; the app just needs a new inference provider after (or the Always Free VM + a cheap external API) |
| **2** | **GPU burst (A10) for fine-tuning / embeddings / asset generation** | $2.00/GPU-hr → **150 GPU-hours** for $300 (e.g. 5 hrs/day × 30 days, or ~6 days continuous). A100 40GB $3.05/hr → ~98 hrs | A fine-tuned small model, embedding indexes for FAQ chatbots, AI-generated game art/audio assets — portable weights/files | **Survives** if weights/outputs are exported to the Always Free VM or off-cloud before day 30; the GPU itself vanishes |
| **3** | **Big burst VM for game builds, 3D rendering, video/trailer rendering** | E5 Flex 8 OCPU/64 GB = $0.368/hr → **100 hrs ≈ $37**; 4 OCPU/32 GB = $0.184/hr → 100 hrs ≈ $18 | Shipped game builds, rendered trailers, baked lightmaps/assets — directly sellable/shippable | **Survives** fully (files exported); cheapest durable value per dollar |
| **4** | **Staging + load-test the FastAPI app on a larger VM, then right-size to Always Free** | E5 4 OCPU/32 GB for a test weekend (~48 hrs) ≈ **$9**; a full month 24/7 ≈ $132 | Proof the app handles real user load, tuned config, migration rehearsal; k6/JMeter run from the VM (OCI has no native load-testing service) | **Survives** as knowledge + a tuned app running on the free A1 VM |
| **5** | **Evaluate managed DB (ADB Developer / MySQL) + migration rehearsal** | ADB Developer $0.0391/hr → **$28/mo** 24/7; 1-ECPU ADB $0.336/hr → **$242/mo** 24/7 (or ~$8/day — run it only on test days); MySQL 2 ECPU ≈ $53/mo | Validated schema, migration scripts, performance numbers for when the app outgrows free DBs | **Dies** (DB deleted) unless data is exported; but note Always Free already includes **2 ADBs (1 OCPU/20 GB each) + 1 MySQL (1 ECPU/50 GB) forever**, plus self-hosted Postgres on the free A1 VM — paid DB is redundant for this builder until he has real users |
| **6** | **Object Storage (+ free egress) to serve game assets / a launch window** | Standard $0.0255/GB-mo → **1 TB ≈ $25.50/mo**; egress first 10 TB/mo free | A live asset/download service for a game launch or demo | **Dies if >20 GB** — all objects deleted at trial end; only ≤20 GB survives in Always Free. Useful only as a 30-day window or staging |
| **7** | **OKE / Functions / Data Science sandbox** | OKE enhanced $0.10/cluster-hr (~$72/mo); Functions up to 112M invocations in trial; Data Science up to 4,700 hrs | Skills + prototype deployments | **Dies** day 31 (not Always Free); learning value only. Lowest money-making potential |

**What NOT to spend credits on:** 24/7 hosting of the FastAPI app on a paid VM (the Always Free A1 2 OCPU/12 GB + free DBs do this forever at $0 — paying for hosting that evaporates on day 31 is the worst trade in the trial); a paid ADB running 24/7 ($242/mo for 1 ECPU, deleted day 31); anything with a minimum term (dedicated AI clusters, dedicated Exadata).

**Suggested $300 allocation (illustrative):** ~$100 GPU burst (50 A10-hrs, spread across the month) + ~$40 GenAI/API asset generation + ~$40 burst build/render VM (~100–200 hrs) + ~$30 staging/load-test VM + ~$30 ADB/MySQL evaluation (a few days, not 24/7) + ~$10 object storage staging ≈ **$250**, leaving ~$50 headroom. In practice the trial discount likely makes this cheaper than list. **Do not** aim to spend exactly $300 — leftover credit expiring is fine; running out early ends the trial.

### 5. Gotchas

1. **The card is safe unless he upgrades — but upgrading is one click.** "Your credit card will not be charged unless you upgrade your account" (docs). The Console shows an Upgrade banner; upgrading is irreversible ("There is no option to downgrade"). PAYG has no hard spend cap (budgets are alerts only). Temporary authorization holds on the card are normal and "do not result in actual charges" (FAQ; typically released in 3–5 days). One secondary source reports a $100 authorization hold at upgrade ([theproofdesk.com](https://theproofdesk.com/oracle-cloud-review)) — not verified against Oracle docs.
2. **The A1 trap** (§2): over-provisioning A1 beyond 2 OCPU/12 GB gets **all** A1 instances disabled, then deleted. Resize before day 30.
3. **The Object Storage trap** (§2): >20 GB at trial end = **all** objects deleted. Get under 20 GB (or export) before day 30.
4. **"Looks free but bills":** resources created without the "Always Free Eligible" designation bill against credits — extra block storage beyond 200 GB, a second load balancer, NAT gateway (hourly), reserved IPs beyond the free allotment, paid/marketplace OS images (e.g., Windows Server adds per-OCPU-hour license fees), and any resource in a non-home region (Always Free is home-region-only).
5. **Stopping ≠ terminating (GPU/DenseIO/HPC):** "For most shapes, billing continues for stopped instances… To halt billing, you must terminate the instance. For shapes in the VM.GPU.GU1 series (also named the VM.GPU.A10 series), billing is paused for stopped instances." — [Oracle Compute FAQ](https://www.oracle.com/europe/cloud/compute/faq/). Stopped standard VMs still bill for boot/block volumes.
6. **GenAI dedicated clusters:** 744 unit-hour minimum in the price list; Large Cohere Dedicated is $24/unit-hr → **$17,856 minimum commitment**. Creating one would instantly exhaust the $300 and end the trial. Use on-demand inference only.
7. **Minimum terms elsewhere:** dedicated Exadata infrastructure has a 48-hour minimum; Archive storage has a 90-day minimum retention (early deletion billed for the full 90 days); Infrequent Access 31 days.
8. **Trial ends early when credits run out** — a runaway GPU or ADB instance can end the trial in days. Check the Cost Analysis widget often (data lags 24–48h), set budget alerts, and terminate (not just stop) GPU instances when done.
9. **Idle reclamation (Always Free):** a quiet VM can be reclaimed after 7 days under the 20% CPU/network/memory thresholds — keep the app actually serving traffic or run a lightweight keep-alive workload; log in regularly (accounts idle 30+ days risk suspension).
10. **Home region is permanent** and Always Free compute/DBs only exist there; "out of host capacity" errors for free shapes are common — retry in another availability domain or later.
11. **One account per person**; creating multiple free accounts is prohibited and can get accounts terminated.
12. **No SLA / no Oracle Support** on Always Free-only accounts after the trial; support is community forums only.

## Ranked recommendation list

1. **Build the permanent home first ($0):** deploy the FastAPI app on the Always Free A1 VM (2 OCPU/12 GB) + Always Free MySQL or ADB (or self-hosted Postgres on the VM) + 20 GB object storage + 10 TB/mo free egress. This is the durable production stack; it survives the trial.
2. **GPU burst for sellable AI assets** (Rank 1–2 above, if GPU is available on the trial account — verify in Console first): fine-tune/embed/generate, export everything.
3. **On-demand GenAI/AI-services asset generation** for the chatbot/companion/game businesses (verify GenAI availability in Console; Language/Speech/Vision are confirmed trial-listed).
4. **Burst compute for game builds/rendering** — the safest durable spend.
5. **Staging + load test** the app on a bigger VM for a few days, then run it on Always Free.
6. **Brief managed-DB evaluation only** (ADB Developer or a few days of 1-ECPU ADB / MySQL); do not run a paid DB 24/7.
7. **Object storage staging only**; never hold >20 GB at trial end.
8. **Week 4 checklist (before day 30):** shrink A1 to ≤2 OCPU/12 GB; get Object Storage ≤20 GB; export all data, model weights, and code off OCI; terminate all paid instances (especially GPUs); confirm $0 non-free usage in Cost Analysis.

## Could not verify

- **GPU availability on trial accounts:** Oracle's docs say credits work on "any eligible OCI service" subject to capacity limits, but GPU shapes are not named in the trial list. Requires checking the Console (or attempting to launch) on the real account.
- **OCI Generative AI availability on trial accounts:** not in the trial services list; FAQ hints AI is a PAYG benefit. Requires a Console check.
- **Exact discounted trial rates:** Oracle confirms discounting exists but publishes no trial rate card; all cost math above uses list prices and is therefore conservative.
- **Object Storage >20 GB deletion rule:** multiply corroborated by secondary sources citing Oracle's Always Free docs, but I could not load that section of Oracle's doc directly (the fetch rendered only the Compute section).
- **$100 authorization hold at upgrade:** single secondary source; Oracle's FAQ only confirms temporary holds generally.
- **OCI Database with PostgreSQL rates:** trial-listed, but I did not verify its per-OCPU rate in this session; not needed for the recommendations (free MySQL/ADB/self-hosted Postgres cover the need).
- **OCI CDN:** no Oracle CDN product with public pricing was found; treated as unavailable for this plan.

## Conflicts between Oracle docs and secondary sources

- **Always Free A1 size:** current Oracle docs say 2 OCPU/12 GB (halved June 2026); many guides still say 4/24 (aicreditshub.com, tomz/agent-skills, learn-skills.dev, open-exam-prep.com, movetocloud.io). Oracle's Arm pricing page reportedly still shows 3,000 OCPU-hrs free for paid tenancies (space-node.net) — trust the Always Free Resources doc and the Console.
- **Egress:** revealcompliance.com claims Oracle eliminated all egress charges in Feb 2026; Oracle's own Archive FAQ (crawled 6h before this report), pricing page, and live free-tier page all still show 10 TB/mo free, then $0.0085/GB. Trust Oracle.
- **A10 GPU price:** oraclelicensingexperts.com (Apr 2026) listed ~$1.27/hr; Oracle's current price list and all Nov 2026 trackers say $2.00/GPU-hr.
- **ADB pricing meter:** older sources quote $4.0288/OCPU-hr; current serverless pricing is ECPU-based at $0.336/ECPU-hr (Sept 2026 price list). Don't mix the meters.
- **Cost estimator:** theproofdesk.com reports Oracle's cost estimator still showed the old 3,000 OCPU-hour free band in Oct 2026 — verify free allowances in the Console, not the estimator.

## Sources

- Oracle docs, "Oracle Cloud Infrastructure Free Tier" — https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier.htm (index, read 2026-11-18)
- Oracle docs, "Always Free Resources" — https://docs.oracle.com/iaas/Content/FreeTier/resourceref.htm (index, read 2026-11-18)
- Oracle, "FAQ on Oracle's Cloud Free Tier" — https://www.oracle.com/cloud/free/faq.html (index; page crawled 2026-08-03)
- Oracle, "Oracle Cloud Free Tier" — https://www.oracle.com/cloud/free/ (**verified live** in research browser, 2026-11-18)
- Oracle docs, "Monitor the Credit Balance for Your Free Oracle Cloud Promotion" — https://docs.oracle.com/en-us/iaas/Content/GSG/Tasks/signingup_topic-Monitor_Credit_Balance.htm (index)
- Oracle, "Oracle Cloud PaaS and IaaS Global Price List" (PDF; editions 1 Jul – 23 Sept 2026) — https://www.oracle.com/a/ocom/docs/corporate/pricing/oracle-paas-and-iaas-global-price-list.pdf (index)
- Oracle, "Cloud Price List" — https://www.oracle.com/cis/artificial-intelligence/data-science/pricing/ (index)
- Oracle, "Autonomous AI Lakehouse Pricing" — https://www.oracle.com/id/autonomous-database/autonomous-data-warehouse/pricing/ (index)
- Oracle, "Archive Storage FAQ" — https://www.oracle.com/middleeast/cloud/storage/archive-storage/faq/ (index, crawled 2026-11-18)
- Oracle, "Compute FAQ" — https://www.oracle.com/europe/cloud/compute/faq/ (index, crawled 2026-11-17)
- Oracle, "Cloud Pricing" — https://www.Oracle.Com/se/cloud/pricing/ (index, crawled 2026-11-18)
- gpurentalprices.com, "Oracle Cloud Pricing (November 2026)" — https://gpurentalprices.com/providers/oracle (index; checked 18 Nov 2026)
- computeprices.com, "Oracle Cloud GPU Pricing" — https://computeprices.com/providers/oracle (index; Nov 18, 2026)
- economize.cloud, "OCI Compute Pricing" — https://www.economize.cloud/resources/oci/pricing/compute/ (index; updated 2 Nov 2026)
- blog.beerandcode.com.br, "Oracle Generative AI: Models, Pricing, OCI vs Bedrock" — https://blog.beerandcode.com.br/en/tutorials/oracle-generative-ai-oci-models-vs-bedrock (index)
- rythium.com, "Oracle Cloud Free Tier: OCI Always Free Resources and Limits" — https://rythium.com/oracle-cloud-free-tier/ (index; checked 1 Nov 2026)
- theproofdesk.com, "Oracle Cloud Review 2026" — https://theproofdesk.com/oracle-cloud-review (index)
- klymentiev.com, "Oracle Cloud Free Tier: Free Trial and Always Free Guide" — https://klymentiev.com/blog/oracle-cloud-free-tier (index)
- reconscribe.com, "Free Cloud Credits (2026)" — https://reconscribe.com/free-credits/cloud/ (index; checked 20 Oct 2026)
- redtechexperts.com, "What Happens to Your Data When Oracle Cloud Ends" — https://redtechexperts.com/en/blog/oracle-cloud-data-after-subscription-ends/ (index)
- buildaicurrent.com, "Oracle Cloud free trial: US$300" — https://buildaicurrent.com/credits/oracle-cloud-free/ (index; checked 2026-08-29)
- space-node.net, "Oracle Always Free VPS Review 2026" — https://space-node.net/blog/oracle-vps-free-tier-review-2026 (index; checked 31 Oct 2026)
- startupperks.co, "Oracle Cloud Free Trial Credit" — https://startupperks.co/programs/oracle-cloud-free-trial-credit (index; re-verified 17 Nov 2026)
- ocispecialists.com, "OCI Pricing Explained" — https://www.ocispecialists.com/blog/oci-pricing-explained-2026/ (index)
- qovery.com, "7 best clouds for GPU-heavy AI inference in 2026" — https://www.qovery.com/blog/best-clouds-gpu-ai-inference-2026-oci-aws-gcp (index; 3 Nov 2026)
- revealcompliance.com, "Oracle Cloud Pricing 2026" — https://revealcompliance.com/blog/oracle-cloud-cost-2026 (index; cited only as the conflicting source on egress/ADB)
