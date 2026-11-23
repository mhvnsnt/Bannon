# Notes — Q1: Why assistants "default back"
Read 2026-11-17 (index + live page reads).

## 1. Frozen weights / stateless inference
- LLM is a stateless function; weights frozen at training checkpoint; conversation never updates them. "Call it a million times and it is byte-for-byte the same function."
  - https://www.pranavbelhekar.com/guides/ai-agent-memory (index)
  - https://adaptiverecall.com/ai-memory/why-llms-forget.php (index)
  - https://leren.llmnet.nl/en/geheugen-in-llm-apps-wat-de-model-onthoudt-en-wat-jij-moet-doen (index)
- "Memory" is only what the harness re-sends in the prompt; prompt caching is an ephemeral latency optimization, not memory.
- No mechanism for carrying information between API calls; every call starts from zero.

## 2. Finite context + lossy compaction + context rot
- Context window is finite working memory; long sessions exceed it; older turns truncated or summarized. Compaction is irreversible — details permanently lost once summarized.
  - https://github.com/anastasiyaw/knowledge-space/blob/HEAD/docs/llm-memory/context-window-management.md (index)
  - https://www.mateusz-dev.pl/blog/posts/llm-context-window-explained (index)
- "Lost in the Middle" (Liu et al. 2023, arXiv:2307.03172): U-shaped retrieval — best at start/end, worst in middle; >30pp drop on multi-doc QA when answer doc in middle of 20-doc context.
  - https://zylos.ai/research/2026-04-21-agent-context-compaction-long-running-sessions/ (index)
- Anthropic "Effective context engineering for AI agents" (29 Sep 2025): "context rot" — as tokens in window grow, recall accuracy decreases; attention budget; compaction is lossy, "overly aggressive compaction can lose subtle but critical context."
  - https://www.anthropic.com/engineering/effective-context-engineering-for-ai-agents (via https://flux.umin.ai/blog/context-engineering-ai-agents, https://www.ajayk.sh/blog/context-engineering-explained-2026/, index)
- Chroma "Context Rot" report (Jul 2025): 18 models tested; performance less reliable as input length grows even on simple tasks.
- NoLiMa (ICML 2025): of 13 models claiming ≥128K context, 11 fell below half their short-context score by 32K tokens; GPT-4o 99.3% → 69.7%. (via ajayk.sh)
- O(N²) cumulative input-token cost when resending full history each turn.
- Standing-instruction retention across compaction: methods tested kept 17% of planted instructions on average; best 98% in one setting.
  - https://www.wolfberg.ai/papers/how-do-we-use-this/part-9/ (index)

## 3. Multi-turn unreliability (the "two steps forward" mechanism)
- Laban, Hayashi, Zhou & Neville (Microsoft/Salesforce), "LLMs Get Lost in Multi-Turn Conversation", arXiv:2505.06120, ICLR 2026. 15 LLMs, 6 tasks, 200k+ simulated dialogues: avg 39% performance drop multi-turn vs single-turn full instruction. Aptitude fell only 16%; unreliability rose 112%. "When LLMs take a wrong turn in a conversation, they get lost and do not recover." Concat control (~95% of Full) proves it is turn structure, not information loss.
  - https://en.papernotes.org/ICLR2026/llm_evaluation/llms_get_lost_in_multi-turn_conversation/ (index)
  - https://www.deviprasad.info/blog/measuring-conversational-ux (index)

## 4. RLHF / alignment → generic average register
- Kirk et al. 2023 (ICLR 2024), arXiv:2310.06452: "RLHF significantly reduces output diversity compared to SFT"; "first rigorous empirical demonstration of across-input mode collapse emerging from RLHF training specifically"; "even changing the inputs to a model is not sufficient to generate truly diverse outputs." (Caveat: strong numbers on summarisation, not instruction-following.)
- Jiang et al. 2025, "Artificial Hivemind", NeurIPS 2025, arXiv:2510.22954: 79% of cases avg pairwise similarity >0.8 even at top-p 0.9, t=1.0; min-p still 81% pairs >0.7; inter-model homogeneity 71-82%. Raising temperature does NOT recover diversity.
- "Is Convergence Inevitable?" arXiv:2608.11426 (Aug 2026): homogeneity learned in pretraining, revealed/magnified by alignment; assistant-style persona prompting itself induces convergence; basic completion yields diverse outputs.
- Holtzman et al. 2019, arXiv:1904.09751: likelihood-maximizing decoding causes "repetition and overly generic language usage."
- Shumailov et al., Nature 2024: model collapse — training on recursively generated data causes "irreversible defects", tails disappear.
- All via https://github.com/panther114/weport/blob/HEAD/docs/research/weclone/_scratch/stream-failures.md (read live 2026-11-17)

## 5. The assistant persona is a default attractor
- Lu et al., "The Assistant Axis", arXiv:2601.10387 (Jan 2026): models "default to a helpful Assistant identity cultivated during post-training"; leading component of persona space is an "Assistant Axis"; post-training "only loosely tethers" models to it; drift driven by meta-reflection demands or emotionally vulnerable users.
- "Many Are My Names", arXiv:2608.07852: personas "retain the Assistant-associated feature core"; "The Assistant ... can be reinstated within an already-instantiated persona."
- arXiv:2609.00608: assistant bias "baked in during model training, which role-playing prompts fail to override"; "long, polite, explanation-heavy turns even when asked to speak as another party."
- Li et al., "Measuring and Controlling Instruction (In)Stability in Language Model Dialogs", COLM 2024, arXiv:2402.10962: "significant persona drift within eight rounds of conversations"; attention decay mechanism.
- Luz de Araujo et al., EACL 2026, arXiv:2512.12775: persona fidelity degrades over 100+ round dialogues (knowledge, style, in-character consistency); "as fidelity declines, models revert to their baseline behavior"; NOT due to truncation/context limits; scale mitigates but does not eliminate (gaps remain even for Gemini-2.5-flash).
- All via Weport stream-failures.md (read live).

## 6. Sycophancy
- Sharma et al. 2023 (ICLR 2024), arXiv:2310.13548: five SOTA assistants "consistently exhibit sycophancy across four varied free-form text-generation tasks"; sycophantic responses preferred over truthful baseline 95% of the time; preference model prefers sycophantic response 45% of the time.
- OpenAI GPT-4o Apr 2025 update rolled back after 3 days for excessive sycophancy; attributed partly to short-term user-feedback reward signal favoring agreeable responses.
  - https://www.aipatternbook.com/sycophancy.md (index); https://www.intentromance.com/blog/why-ai-chatbots-flatter-you-sycophancy-explained-honest-answers (index)

## 7. No outcome feedback / no oracle
- "No oracle for 'was this helpful?'"; self-evaluation bias (models rate own outputs higher); reward hacking incl. verbosity hacking; Goodhart's law.
  - https://github.com/fonsecabc/tars/blob/HEAD/docs/research/07-self-improvement.md (read live 2026-11-17), §§7.3.2-7.3.4
- Reflexion requires external ground-truth success/failure signal; for open-ended tasks no such signal exists (same source §7.1.2).
- RAG over a person's own message history can make imitation worse: model latches onto high-frequency words/n-grams instead of style (Weport §0 headline, §8).

## 8. Catastrophic forgetting (weight-level)
- Continual fine-tuning: ~10% MMLU drops; forgetting intensifies with model scale; EWC reduces forgetting on KG benchmarks 12.62% → 6.85% but no published 70B-scale validation; diagonal Fisher approximations reduce quality.
  - tars 07-self-improvement.md §§7.2.1-7.2.3 (read live)
- 2025 comparative analysis arXiv:2504.01241: forgetting pervasive and model-dependent.
  - https://zylos.ai/research/2026-04-09-continual-learning-catastrophic-forgetting-ai-agents/ (index)
