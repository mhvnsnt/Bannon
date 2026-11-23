# Notes — Ranked Top 10: products/frameworks for persistent learning & growth
Read 2026-11-17 (index). Licenses verified via license-specific searches where noted.

## Supermemory
- Claims: "#1 on LongMemEval, LoCoMo, and ConvoMem" (self-reported, vendor README). Extracts facts, builds user profiles, handles updates/contradictions, auto-forgets expired info, hybrid search (RAG + memory in one query), connectors, file processing. Memory graph: relations update/extend/contradict/derive; "dreaming" keeps building the graph after indexing (extracting facts, linking, resolving updates, producing derivations). Memories typed on ingest; type sets how long they last.
  - https://github.com/supermemoryai/supermemory/tree/main
  - https://feat-instinct-memory-blog-supermemory-landing.dhravya.workers.dev/product/
- LICENSE CAVEAT (important): repo root LICENSE is MIT, but the MIT repo does NOT contain the memory engine — it holds docs, MCP server, web app, SDK helpers. Self-hosted server binary is "built from a separate, non-public codebase", "not open source", free within a "lite license" limit of 10,000 stored documents (cap introduced Aug 2026, server-v0.0.7). SDKs Apache-2.0. Headline LongMemEval figure has had three values since Dec 2025.
  - https://lucagattoni.github.io/knowledge-graph-tutorial/projects/supermemory/
  - https://www.thedeepfeed.ai/posts/2026-06-21-supermemory-open-source-memory-engine-moat/
- Pricing (secondary): Free $0 (1M tokens/mo), Pro $19/mo (10M tokens), Scale $399/mo.
  - https://github.com/a7um/agentmemorybook/blob/HEAD/src/providers/supermemory.md
- Note: separate community project "openclaw-supermemory" (PyPI) is a local-first SQLite engine (atomic facts, relational versioning, local embeddings, LiteLLM) — different codebase, not the company product.

## Cognee
- Open-source AI memory platform, Apache 2.0, ~24,900 GitHub stars (per one review; another says 12,000+). ECL pipeline (Extract, Cognify, Load): six-stage cognify (classify → permissions → chunk → graph-extract → summarise → embed) builds hybrid knowledge graph + vector embeddings. `memify` step prunes stale nodes and reweights edges based on usage signals — a self-improving memory layer. 14 retrieval modes (incl. GRAPH_COMPLETION). Default local stack: SQLite + LanceDB + Kuzu, embedded, no external infra. 38+ source formats. Native MCP server. Integrations: LangGraph, LlamaIndex, Claude Code, OpenAI Agents SDK, Google ADK, n8n, Neo4j, Neptune. Python SDK: `cognee.add()` + `cognee.cognify()` + `cognee.search()`. Cloud offering available.
  - https://www.devtoolsstackreview.com/reviews/cognee-review-2026-graphrag-knowledge-graphs-agent-memory
  - https://www.opensourceaireview.com/blog/best-memory-tools-for-ai-coding-agents-in-2026-ranked-compared
  - https://github.com/cianfhoghlaim/cianchosaint/blob/HEAD/.agents/skills/cognee/SKILL.md

## HippoRAG / HippoRAG 2
- Gutierrez et al., Ohio State/Stanford. HippoRAG (NeurIPS 2024, arXiv:2405.14831): hippocampal indexing theory — open knowledge graph as index + Personalized PageRank for pattern completion; single-step multi-hop retrieval, up to 20% better than SOTA RAG, 10-20x cheaper and 6-13x faster than iterative retrieval (IRCoT). HippoRAG 2 (ICML 2025, arXiv:2502.14802): "non-parametric continual learning"; +7 points on associative memory tasks over SOTA embedding model; no deterioration on factual/sense-making tasks. Code: https://github.com/OSU-NLP-Group/HippoRAG, MIT, ~3.2k stars. Research code, not a product: LLM-based OpenIE for every document suits offline Wikipedia indexing, wrong for real-time conversational remember().
  - https://arxiv.org/html/2502.14802
  - https://github.com/alexisolson/somnigraph/blob/HEAD/research/sources/hipporag.md

## A-MEM
- See notes/q2-memory.md. License not verified in this session (repo not license-checked); do not assert a license.

## Langfuse
- Open-source LLM engineering platform: tracing, prompt management, evals, datasets, metrics. MIT core (~31-35k stars); `ee` folders under separate enterprise license; "all core features and APIs available in OSS without limits". Self-host free (Docker Compose/Helm), same codebase as Cloud, can run air-gapped. Acquired by ClickHouse Jan 2026; public commitment: MIT license, self-hosting, cloud continue unchanged. Cloud: free tier 50k units/mo; Core $29/mo for 100k units, then $8/100k. Billing unit = traces + observations + scores (a 20-call agent run ≈ 21 units). OTLP wire format. Eval suite strong but narrower than LangSmith (no Engine-style auto-generated evaluators).
  - https://thegenaimagazine.com/langfuse-vs-langsmith-llm-observability-comparison
  - https://www.truefoundry.com/blog/langfuse-vs-langsmith
  - https://langwatch.ai/blog/langfuse-vs-langsmith

## LangSmith
- LangChain's proprietary platform (closed source; only the SDK is MIT, github.com/langchain-ai/langsmith-sdk). Tracing, evals (datasets with splits, pairwise experiments, LLM-as-judge/code/composite evaluators, online + multi-turn thread evaluators, annotation queues), prompt hub, deployment (LangSmith Deployment, formerly LangGraph Platform), sandboxes, Engine (beta: auto-generates evaluators/datasets from traces, clusters failures, proposes fixes). Self-hosting Enterprise add-on only (Kubernetes, license key). Pricing: Developer free (1 seat, 5,000 base traces, 14 days); Plus $39/seat/mo (10,000 base traces); base traces $0.50/1,000, extended retention $5.00/1,000 (per one source). Bulk export to S3 Enterprise-only for accounts created after Aug 3, 2026.
  - https://www.kosmoy.com/resources/blog/langsmith-vs-langfuse/
  - https://langwatch.ai/blog/langfuse-vs-langsmith
  - https://yourtechcompass.com/langchain-explained/

## Eval frameworks: promptfoo / DeepEval / Ragas
- promptfoo: MIT; Node CLI + YAML config, language-agnostic; 50+ assertions, 40+ red-team categories; best-in-class red-teaming + multi-model prompt A/B; official GitHub Action (exit 100 on failure gates builds). Acquired by OpenAI Mar 2026; OSS project continues.
- DeepEval: Apache-2.0; Python, pytest-native (`deepeval test run`); widest built-in metric set (14+ incl. hallucination, toxicity, G-Eval custom LLM-as-judge); agent metrics (Tool Correctness, Task Completion, Step Efficiency); Confident AI platform proprietary. Best for CI metric gates.
- Ragas: Apache-2.0; Python; RAG metrics (faithfulness, context precision, context recall); best-in-class for diagnosing retrieval vs generation. No CI recipe; no red-teaming.
- Common advice: start with 50-200 real test cases incl. past failures; cheap deterministic checks first, then LLM-as-judge; run in CI against baseline. Most production stacks run two (Ragas for RAG + DeepEval for CI gates).
  - https://www.varcore.dev/blog/llm-evaluation-promptfoo-deepeval-and-ragas-compared/
  - https://genai.qa/blog/promptfoo-vs-deepeval-vs-ragas/
  - https://www.evalshift.dev/blog/best-llm-evaluation-tools
  - https://www.qamadness.com/llm-evaluation-frameworks-compared/

## Sierra (closed)
- Enterprise conversational AI platform (founded 2023, Bret Taylor + Clay Bavor). Agent OS + Agent Data Platform (ADP, announced Sierra Summit 2025): per-customer memory across sessions/channels/systems, unifying unstructured (chats, emails, calls) with structured (CRM, billing, transactions) data; AI decisioning personalizes high-value actions per customer; "every conversation enriches your agent's memory". Horizon (announced Oct 2026): long-horizon goal agents (originate a loan, prior auth); "when your agent closes a sale (or gets rejected), it automatically learns to improve its decision-making for future customer conversations" — the clearest production outcome-feedback loop in the set. Ghostwriter builds agents from SOPs/transcripts and proposes iterative updates. Outcome-based annual pricing; enterprise only. Closed, proprietary; study-only for a solo builder.
  - https://sierra.ai/blog/agent-data-platform
  - https://sierra.ai/blog/horizon
  - https://research.contrary.com/company/sierra?ref=newzchain.com

## Claude memory / Anthropic dreaming (closed)
- Anthropic engineering post "The components of agent memory" (Lance Martin, 6 Nov 2026): memory = knowledge gained from experience, kept between sessions as files. Four-layer stack: (1) raw session transcripts, (2) memory notes (distilled observations, error corrections, behavioral rules), (3) memory representations (wikis synthesizing across sessions), (4) injected context (small, always-loaded; Claude Code MEMORY.md first 200 lines / 25KB only). Dreaming: offline pass re-reads transcripts, corrects notes against the record, reorganizes, builds wikis, promotes to injected layer; reads memory store + up to 100 past sessions, writes a NEW output store — input store never modified. Dreams API (research preview on Claude Managed Agents since May 2026; beta headers; billed at standard token rates; not eligible for zero-data-retention; access-gated by request form; not in consumer Claude app). Company-reported results: wiki + search 61% of graded criteria vs 53% search alone (25 questions); wiki accuracy 13%→48% over 128 offline sessions; Pokémon runs single-run, no error bars, no independent reproduction. Explicitly excludes weight changes — dreaming edits text a person can read/delete. Design rules: tell the model what memory is for; check notes against the record; keep always-loaded layer small; don't let several agents rewrite the same page.
  - https://www.genaibrief.com/research/agent-memory-files-dreaming/
  - https://toolmindsai.com/claude-agent-memory-explained-2026/
  - https://www.gpts24.com/en/news/anthropic-details-claude-agent-memory-and-the-dreaming-system-that-rebuilds-it-overnight
  - https://www.trueseeker.com/case/4afa6307ead2

## Licenses (verified this session)
- LlamaIndex: MIT (repo run-llama/llama_index; ~52k stars; company focus shifted to LlamaParse; framework remains open toolkit; LlamaCloud paid). https://lucagattoni.github.io/knowledge-graph-tutorial/projects/llama-index/ ; https://agentsindex.ai/llamaindex
- LangGraph / LangChain: MIT; 1.0 released 22 Oct 2025; LangGraph ~42k stars. LangSmith/deployment paid. https://kanerika.com/blogs/langchain-vs-langgraph/ ; https://javisreview.com/review/langgraph-review-2026/
- PEFT: Apache-2.0 (huggingface/peft). TRL: Apache-2.0, no paid tier, cost is GPU time; v1.16.0 Oct 2026. Unsloth: Apache-2.0 wrapper (2-5x faster, ~70% less VRAM; runs on free Colab T4).
  - https://github.com/jsonbored/awesome-claude/commit/eb51f3fcade2d91f3562bd4a6bb4c1f757edf86b
  - https://www.reviewramble.com/github-repos/trl
  - https://builddaily.io/resources/unsloth/
- Mem0 / Letta / Graphiti: Apache-2.0 (see notes/q2-memory.md).
