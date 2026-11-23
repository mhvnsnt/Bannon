# Notes — Q2: Learning loops, evals, retrieval-first, fine-tuning
Read 2026-11-17. Tars doc read live; rest index.

## Outcome feedback loops (verbal RL, no weight updates)
- Reflexion (Shinn et al., NeurIPS 2023, arXiv:2303.11366): attempt → evaluator reward → verbal self-critique → retry with reflections in context. 91% HumanEval pass@1 (vs ~80% GPT-4 baseline); 130/134 ALFWorld in ≤12 trials; +20% HotpotQA. Limits: reflections live in context window (lost at session end without external storage); capability-gated (weak models can't self-critique); requires external oracle — no oracle for open-ended tasks.
- ExpeL (Zhao et al. 2023, arXiv:2308.10144): offline batch distillation of trajectories into generalized rules ("when X, do Y because Z"), stored in experience pool, retrieved as context. More general/transferable than Reflexion; but spurious rules possible, and NO mechanism for unlearning bad insights / retiring stale rules.
- Voyager (Wang et al. 2023, arXiv:2305.16291): automatic curriculum + skill library of executable code in vector DB + iterative self-verification. 3.3x more unique items, 15.3x faster tech-tree progression vs prior SOTA. Limits: Minecraft-specific verification oracle; no equivalent sandbox for assistant tasks; skill library grows unbounded — Ratchet (2025): unmanaged skill libraries show "+0.0pp improvement" because retrieval degrades as obsolete/conflicting skills accumulate.
- MERIT (2026, arXiv:2608.05906): dual-polarity episodic memory of oracle-verified corrections + unsuccessful directions; Spider 66.34%→69.79%, BIRD 47.35%→48.44%.
- ICML 2026 workshop paper (arXiv:2606.17591): "retention-forgetting dilemma" in verbal RL — accumulated experience can drop performance BELOW zero-shot baseline in non-stationary environments; proposes Rule/Evidence/Skill 3-layer architecture + critic-proposer-curator loop; deprecation without deletion.
- All above via https://github.com/fonsecabc/tars/blob/HEAD/docs/research/07-self-improvement.md (live) and https://arxiv.org/html/2608.05906, https://en.papernotes.org/ICML2026/llm_agent/closing_the_feedback_loop_from_experience_extraction_to_insight_governance_in_ve/
- CMU 11-768 lecture summary: Reflexion/ExpeL convert feedback into natural-language critiques / retrieve historical traces as in-context demonstrations without modifying weights.
  - https://datahacker.rs/llm_log-032-beyond-the-context-window-authored-skills-and-external-memory-for-ai-agents/

## Self-evaluation / eval-driven improvement
- OpenAI "Self-Evolving Agents" cookbook: loop = baseline agent → evaluation layer (composite graders: rule-based + LLM-as-judge) → metaprompt optimizer proposes improved prompt → deploy if beats target (e.g. 0.8 aggregate, max 10 retries, else alert humans). Prompt-only evolution; no weight updates.
  - https://developers.openai.com/cookbook/examples/partners/self_evolving_agents/autonomous_agent_retraining
  - https://www.guidetoartificialintelligence.com/en/learn/set-up-self-improving-agent-loop-safely/
- Anthropic evaluator-optimizer workflow: same shape (generate → judge → feedback → iterate).
- DSPy (Khattab et al. 2023, arXiv:2310.03714): compiled prompt optimization; 5-30% improvements vs manual prompts; MIPROv2 best. Needs labeled training data + differentiable metric; compiled prompts opaque; model-specific; plateaus at fixed weights.
- OPRO (Yang et al. 2023, arXiv:2309.03409): LLM-as-optimizer hill-climbing; +8% GSM8K, up to +50% on individual Big-Bench Hard tasks; needs 50-100+ eval rounds.
- TextGrad (Yuksekgonul et al. 2024, arXiv:2406.07496): textual "backprop"; +20% relative on LeetCode-Hard; no convergence guarantee; cost O(depth × breadth).
- "Evaluation is the bottleneck": DSPy paper; Ratchet +0.0pp unmanaged skills; every successful self-improvement system relies on an external oracle, human labels, or structured environment. Self-judging: Simonds 2026 (arXiv:2505.08827) — self-judging RL gave +8% with Qwen 2.5 7B on integration tasks, but self-evaluation bias is documented (models rate own outputs higher; judge inherits sycophancy pull).
  - tars §7.3 (live); https://arxiv.org/html/2505.08827v1
- Practical guidance: build eval set of 15-70 realistic inputs; version prompts; eval gate before promoting; round limit + spending cap + human approval.

## Research-first / retrieval-first answering
- Agentic RAG: retrieval inside the agent loop — model searches, reads, judges insufficient, searches again with better terms; cap iterations (e.g. 5). Costs time + money per loop.
  - https://www.mba-training.com/en/lessons/ai-agent-agentic-rag
- RAG pipeline quality levers: HyDE query expansion, BM25 + multilingual embeddings, RRF fusion, LLM reranking, passage refetch by ID, working-memory dedup.
  - https://www.ramkatarmal.com/work/atmaloka
- RAG does not make the agent "smarter" — it grounds answers; answer quality depends first on retrieval. RAG ≠ memory ≠ fine-tuning: RAG fetches documents at question time (good for changing/citable knowledge); memory keeps what was said/decided.
  - https://www.info-agent-ia.com/en/blog/rag-explained-documents-ai-agent/
- Note: RAG over a user's own message history can hurt style imitation (model latches onto high-frequency words/n-grams) — Weport §0/§8.

## Per-user fine-tuning / LoRA — limits and costs
- LoRA (Hu et al. 2021, arXiv:2106.09685): freeze base, train low-rank update W = W0 + BA; 0.1-1% trainable params; adapters ~1-16MB per user for 7-70B models; serving via S-LoRA/Punica/vLLM multi-adapter; adapter switch overhead 5-15% latency; cold start 50-200ms.
  - https://www.continualai.dev/question/how-mind-lab-peft-scaling-enables-million-personalized-ai-models/
  - https://aridiosilva.com/infographics/Info_004/lora-low-rank-adaptation-en.pdf
- Why per-interaction fine-tuning is impractical (tars §7.2.5, live): (1) data volume — one conversation = 10-100 examples, instant overfitting; need hundreds-thousands diverse examples; (2) cost — minimal LoRA run on 7B ≈ $0.10-1.00 compute; at 1,000 interactions/day ≈ $500/day = $182,500/yr; 70B 10x; (3) evaluation is the bottleneck — eval suite per run costs more than the run; undeployed eval = blind bet; (4) catastrophic forgetting risk compounds invisibly across generations; (5) latency — 7B minutes-hours, 70B hours-days; can't finish before next interaction.
- LoRA limits: improves less on target task than full FT; adapters still interfere across tasks; needs tens-hundreds of labeled examples per task; O-LoRA (orthogonal adapters) demonstrated only at 7B, one study.
- Catastrophic forgetting: ~10% MMLU drops from continual FT; EWC 12.62%→6.85% on KG benchmarks; no 70B-scale EWC validation; replay buffers need GBs of stored prior data.
- Base-model upgrade invalidates all adapters (unless key layers frozen).
- IMPersona (Shi et al. 2025, arXiv:2504.04332): personal message histories → LoRA SFT + hierarchical memory retrieval → blind human eval: fine-tuned models misidentified as human 44.44% vs 25.00% best prompting. LoRA (not full FT) chosen because "LoRA regularization reduced random topic switching." Fine-tuned models uniquely disrupt conversation flow (abrupt topic switches).
- Privacy: SFT reduces pre-training memorization but increases memorization of fine-tuning data (Electronics 2026, DOI 10.3390/electronics15020377); Carlini et al.: memorization grows log-linearly with model size, duplication, context tokens; only differentially-private training eliminates it.
- Sleep-cycle LoRA position paper (McCrae Tech, Dec 2025): day = accumulate structured episodic memories; sleep = short PEFT fine-tune of open-weights LLM as overlay on frozen base. Pragmatic middle ground, not yet validated at scale.
  - https://mccraetech.medium.com/let-them-sleep-adaptive-llm-agents-via-a-sleep-cycle-60e26b0723ab
- Two-stage personalization (domain adaptation then user personalization) recommended over direct end-user FT (overfits small datasets).
  - https://fractal.ai/blog/personalizing-language-models-with-a-two-stage-fine-tuning-approach/
- Security: MINJA memory poisoning (arXiv:2503.03704): 95.6-100% injection success, 57-98.9% attack success, <2% utility drop; no demonstrated defense maintaining utility. "Zombie Agent" (arXiv:2602.15654): self-improvement loop propagates injected objective without reinjection. (tars §7.4, live)

## Lifelong / continual learning research
- Surveys: Shi et al. and Zheng et al., ACM Computing Surveys 2025 (arXiv:2406.06391) — taxonomy: internal knowledge (continual pre-training, continual FT, MoE e.g. MoRAL) vs external knowledge (RAG, tool-based learning).
- LifelongAgentBench (Zheng et al. 2025): evaluates behavioral adaptation across tasks, not just retention.
- Continual learning families: regularization (EWC), architecture (adapters/MoE), replay (rehearsal), context-window/token-space continual learning (memory curation, no weight updates).
  - https://zylos.ai/research/2026-04-09-continual-learning-catastrophic-forgetting-ai-agents/
  - https://github.com/juand-r/claude-sandbox/blob/HEAD/explorations/time/research-notes.md
- Titans (Google), Meta sparse memory fine-tuning, A-MEM — distinct points on spectrum.
- "Let Them Sleep" + "Cyclical Self-Improvement" preprint (TechRxiv, Aug 2025): episodic buffers + semantic KG + LoRA+EWC; claims 18.5% few-shot improvement, 85% forgetting reduction — preprint, single-source, treat as unvalidated.
