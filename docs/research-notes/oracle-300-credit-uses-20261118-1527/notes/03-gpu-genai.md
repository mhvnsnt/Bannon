# Note 3 — GPU and Oracle AI services pricing

Read 2026-11-18.

## GPU (Oracle price list, confirmed by multiple trackers checked 2026-11-18)
- VM.GPU.A10.1 / A10.2: $2.00/GPU/hr (24 GB VRAM per A10). $300 = 150 GPU-hours.
- BM.GPU.A10.4: $2.00/GPU/hr (4 GPUs = $8/hr).
- A100 40GB: $3.05/GPU/hr; A100 80GB SXM: $4.00/GPU/hr (computeprices, Nov 18).
- L40S: $3.50/GPU/hr; only sold as BM.GPU.L40S.4 (4 GPUs = $14/hr) → $300 = ~21 hrs.
- H100/H200: $10.00/GPU/hr, 8-GPU bare metal nodes ($80/hr) → $300 = 3.75 hrs.
- Sources: Oracle Cloud Price List page (oracle.com/gh/cloud/cloud-native/container-instances/pricing/ snippet shows A10 $2.00, L40S $3.50); gpurentalprices.com/providers/oracle (checked 18 Nov 2026); computeprices.com/providers/oracle (Nov 18); economize.cloud (Nov 2, 2026); qovery.com (Nov 3, 2026).
- CONFLICT: oraclelicensingexperts.com (Apr 2026) listed A10 at ~$1.27/hr — stale; current list is $2.00.
- Billing: per second, 1-min minimum on VMs, 1-hour minimum on bare metal. Stopping most GPU shapes does NOT stop billing (must terminate); A10 VMs are the exception (billing pauses on stop). Source: Oracle Compute FAQ.
- Trial availability: Oracle does NOT explicitly list GPU shapes among trial services on the free-tier page; FAQ says credits work on "any eligible OCI service" and availability is "subject to capacity limits". GPU on a trial account is plausible but NOT guaranteed by Oracle docs — verify in Console before planning around it. (buildaicurrent.com makes the same caution, checked 2026-08-29.)
- OCI GPUs are expensive vs market: A10 $2.00 vs ~$1.25 median; L40S $3.50 vs ~$1.29 median (gpueconomy, Nov 18). Value is in the free credits, not the rate.

## OCI Generative AI (Oracle Global Price List, Sept 23 2026 ed.)
- On-demand billed per transaction; 1 transaction = 1 character; priced per 10,000 transactions.
- Large Cohere $0.0156/10k chars; Small Cohere $0.0009/10k; Embed Cohere $0.0010/10k; Large Meta / Llama 4 Scout / Llama 4 Maverick $0.0018/10k; Llama 3.1 405B $0.0267/10k; Llama 3.2 90B Vision $0.005/10k.
- $300 buys: ~192M chars of Large Cohere (~48M tokens equiv); ~1.67B chars of Llama 4.
- Generative AI Agents: $0.0030/10k transactions; knowledge base storage $0.0084/GB/hr; data ingestion $0.0003/10k.
- Dedicated clusters — GOTCHA: Large Cohere Dedicated $24.00/AI unit/hr; Cohere Dedicated $1.00/unit/hr; Meta Large Dedicated $12.00/unit/hr; Rerank Dedicated $10.00/cluster-hr — all with a 744 unit-hour minimum in the price list (744 hrs = 31 days). One Large Cohere dedicated unit for the minimum term = $17,856. Never create on trial.
- Fine-tuning: minimum 1 unit-hour per job (beerandcode blog).
- Trial availability: OCI Generative AI does NOT appear in the trial services list on oracle.com/cloud/free (live read 2026-11-18), and the FAQ says PAYG gives "access to the latest portfolio of OCI services, such as artificial intelligence". Treat GenAI availability on a trial account as UNVERIFIED — check in Console. Language, Speech, Vision, Document Understanding ARE listed as trial services.
- OCI AI Services (Language): first 5,000 transactions free, then $0.25/1,000 transactions (Oracle Cloud Price List). Speech/Vision similar tiered pricing.
- Model catalog (Nov 2026): Cohere Command A/R/R+, Meta Llama 4, xAI Grok 4.3, Google Gemini 2.5, OpenAI gpt-oss; OpenAI-compatible endpoint. (beerandcode.com.br, uprouter.online.)
