# Notes — Q2: Persistent memory architectures
Read 2026-11-17 (index unless noted).

## Mem0
- Paper: arXiv:2504.19413 (ECAI 2025). Extracts/consolidates/retrieves salient facts from conversations. LoCoMo: 26% relative LLM-as-a-Judge improvement over OpenAI memory (66.9% vs 52.9% J score — relative, not percentage points); Mem0+graph ~2% higher than base; 91% lower p95 latency and >90% token savings vs full-context.
  - https://arxiv.org/html/2504.19413v1?s=04
  - Teardown: http://upshotech.com/en/blog/mem0-deep-dive-from-paper-to-production-en — full-context actually scored ~73% on LoCoMo, higher than Mem0's 66.9%; the win is cost/latency, not absolute accuracy.
- OSS Apache-2.0, ~60K GitHub stars; Python SDK; defaults to local Qdrant + SQLite; server uses Postgres+pgvector. Memory layer only, no agent runtime.
- Graph memory removed from OSS SDK — now paid Platform feature only. Platform: ~$19/mo dev, up to $249/mo enterprise (early 2026).
  - https://dev.to/plur9/mem0-vs-letta-vs-zep-which-should-you-use-for-agent-memory-1n8m
  - https://atlan.com/know/best-ai-agent-memory-frameworks-2026/
- Mem0 Dream (launched 4 Aug 2026): background consolidation — Merge (subsumed memory marked `merged`), Supersede (contradicted fact marked `superseded`, nothing deleted, pointers kept), Synthesize (scheduled background job: groups of related memories → summary "pattern memory", deliberately conservative). Merge/Supersede always on, all plans; Synthesis opt-in Pro+ (weekly on Pro, daily/configurable Enterprise, users with ≥20 memories).
  - https://mem0.ai/blog/dream-background-memory-consolidation-for-ai-agents
  - https://mnemoverse.com/docs/library/agent-memory-consolidation
- 2026 algorithm change: single-pass ADD-only extraction (one LLM call, no UPDATE/DELETE), per https://www.locusgraph.com/blog/locusgraph-vs-mem0

## Letta / MemGPT
- MemGPT paper: Packer et al. 2023, arXiv:2310.08560. OS-inspired tiered memory: core memory (always in context) + archival/recall memory (paged in on demand); agent self-edits its own memory via tool calls.
- Letta = production OSS framework (Apache-2.0, ~24K stars) from same authors, renamed 2024. Full agent server, not just memory layer. Memory now in MemFS: git repo of Markdown files per agent.
  - https://memu.pro/blog/ai-agent-memory-frameworks
  - https://aiworkflowlab.dev/article/agent-memory-mem0-vs-letta-vs-zep-2026
- Sleep-time agents / "dreaming": background subagents review recent conversations, consolidate lessons, update shared memory; triggered after N steps or on compaction. Cadence guidance: dedup every run, light consolidation at session end, full reorg weekly, hierarchical rollups monthly. Known failure: over-consolidation destroys granularity.
  - https://github.com/leonardmo/aitvaras/blob/HEAD/docs/research/2026-07-07-multimodel-and-ambient.md
  - https://seekvana.com/library/agentic-ai/memory-research-memgpt-letta-sleep-time
- Write latency p50 ~150-400ms (sync core update) vs Mem0 ~80-200ms async, Zep ~300-800ms graph extraction (aiworkflowlab).

## Zep / Graphiti
- Paper: Rasmussen et al., arXiv:2501.13956 (Jan 2025). Graphiti = open-source temporal knowledge-graph engine (Apache-2.0, ~28K stars); Zep = hosted service on top.
- Bi-temporal model: every edge carries valid_at/invalid_at (when true in world) + created_at/expired_at (when system learned it). Contradicted facts invalidated, not deleted; episodes give per-fact lineage. Three subgraphs: episodes, semantic entities/edges, communities. Hybrid retrieval: cosine + BM25 + graph BFS, RRF/MMR fusion.
- Benchmarks (self-reported): DMR 94.8% vs MemGPT 93.4% (gpt-4-turbo); LongMemEval 71.2% vs 60.2% full-context baseline (gpt-4o), ~90% latency reduction (28.9s→2.58s), context 115k→1.6k tokens. BUT single-session-assistant subset regressed −17.7% — graph abstraction loses info vs full context.
  - https://arxiv.org/abs/2501.13956v1
  - https://github.com/joshyorko/codex-memoryd/blob/HEAD/docs/competitive-landscape.md
- Requires Neo4j, FalkorDB or Neptune backend — most ops-heavy of the three.

## A-MEM
- Xu et al. 2025, arXiv:2502.12110 (Rutgers/AIOS). Zettelkasten-inspired: atomic memory notes with LLM-generated attributes (keywords, tags, contextual description); new memories trigger autonomous link generation + evolution of existing memories. Rank-1 across 6 foundation models on LoCoMo and DialSim; 85-93% fewer tokens per memory operation (~1,200 vs ~16,900). Code: https://github.com/agiresearch/A-mem (production), https://github.com/WujiangXu/AgenticMemory (benchmark).
  - https://arxiv.org/html/2502.12110v2/
  - https://github.com/alexisolson/somnigraph/blob/HEAD/research/sources/a-mem.md

## LangMem / LangGraph (directly relevant — builder's stack)
- LangMem: LangChain-maintained OSS Python lib (`pip install langmem`). Three memory types: semantic (facts/preferences; Profile = single updatable doc, Collection = many docs), episodic (past experiences as few-shot examples; observation/thoughts/action/result schema), procedural (behavior rules; agent can rewrite its own system prompt from feedback — unique vs Mem0/Zep).
- LangGraph BaseStore: cross-thread, user-scoped (namespace contains user_id); checkpointer = per-thread session history; InMemoryStore erased on restart, PostgresStore durable.
  - https://atlan.com/know/long-term-memory-langchain-agents/
  - https://loverhythm1990.github.io/2026/09/29/langmem-guide/
  - https://github.com/walid-ahmed/langgraph-tutorials/blob/HEAD/8-Long-Term-Memory/README.md
- CoALA taxonomy (Sumers et al. 2023): working / episodic / semantic / procedural memory.
  - https://github.com/adeb09/aie9/blob/HEAD/06_Agent_Memory/STUDY_GUIDE.md

## Benchmark caveats (important for honest claims)
- Every LongMemEval/LoCoMo figure is vendor-reported; 0 of 8 frameworks independently verified (Atlan).
- Independent LoCoMo audit (Penfield Labs, 2025): ~6.4% of answer key wrong (99 errors / 1,540 Qs); LLM judge accepts up to 63% of intentionally-wrong answers; honest ceiling ~93-94%.
  - https://www.nlqdb.com/agent-memory-benchmarks/
- Mem0 vs Zep publicly dispute each other's LoCoMo methodology (adversarial category inclusion; Mem0's corrected Zep score 58.44% vs claimed 84%).
- LongMemEval shows ~30% cross-session recall drop vs in-session — that gap is the durable problem; per-system percentages are directional.
  - https://www.hivebook.wiki/wiki/long-term-agent-memory-benchmarks-longmemeval-locomo-and-the-cross-session-recall-cliff

## Generative Agents (foundational reflection pattern)
- Park et al. 2023, UIST '23, arXiv:2304.03442. Memory stream (append-only natural-language log) + periodic reflection (synthesizes higher-level inferences; triggered when importance-score sum since last reflection >150, ~2-3x/day) + retrieval scored recency×importance×relevance. Ablations: full architecture TrueSkill μ=29.89 vs no-reflection 26.88, no-memory 21.21. Reflection was the single largest contributor to believability.
  - https://github.com/rhysejf/cognitive-shift-resources/blob/HEAD/research/memory/park-2023-generative-agents.md
  - https://learn.createsomething.space/reference/16-multi-agent-and-swarms/17-generative-agents-simulation

## Sleep-time compute / consolidation
- Lin et al. (Letta + UC Berkeley), "Sleep-time Compute", arXiv:2504.13171, Apr 2025. Pre-compute over stored context during idle time: ~5x reduction in test-time compute for same accuracy on Stateful GSM-Symbolic and Stateful AIME; scaling sleep-time compute raises accuracy up to +13% (GSM-Symbolic) and +18% (AIME); multi-query amortization up to 2.5x cost/query reduction (10 queries/context, t=10 cost model). One agentic case (SWE-Features) mixed: ~1.5x fewer test-time tokens at low budgets.
  - https://mnemoverse.com/docs/library/agent-memory-consolidation
  - https://dev.to/akari_iku/does-claude-code-need-sleep-inside-the-unreleased-auto-dream-feature-2n7m
- 2026: consolidation shipped everywhere — Anthropic "Dreams" for Managed Agents (research preview May 2026; reads memory store + up to 100 past sessions, writes reorganized store); OpenAI ChatGPT "Dreaming" (Jun 4 2026, Plus/Pro US); Mem0 Dream (Aug 2026); Letta dreaming; Claude Code "AutoDream" (min 24h interval, min 5 sessions).
  - https://www.contxos.com/articles/agent-memory-landscape-2026
  - https://www.bluehost.com/blog/chatgpt-memory/
- Caveat: no public production-scale measurement of task-outcome gains from offline consolidation; vendor pages describe mechanism, not measured gains (mnemoverse). Auto-Dreamer preprint (May 2026) measured task-success gains in 3 text environments.
- LightMem (ICLR 2026) adds offline sleep-time update mechanism.
- Consolidation safety: every consolidated item should point back to sources; replaced items point forward; human review before authoritative (contxos).
