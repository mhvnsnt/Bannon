#include "bannon_flow.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

int main() {
    int fails = 0;

    // P2 acceptance: a 5-input chain with correct timing outscores the same 5 moves
    // unchained by a documented margin. Chained strikes (impact 1.0):
    // 10*1.00 + 10*1.15 + 10*1.30 + 10*1.45 + 10*1.60 = 65. Unchained: 5*10 = 50. +30%.
    FlowChain chained;
    float t = 0.0f;
    for (int i = 0; i < 5; ++i) {
        chained.registerInput(FLOW_STRIKE, t, 1.0f);
        t += 0.5f;
    }
    FlowChain plain;
    for (int i = 0; i < 5; ++i) {
        plain.registerInput(FLOW_STRIKE, (float)i * 5.0f, 1.0f);   // far apart: never chains
    }
    bool margin = (std::fabs(chained.score - 65.0f) < 0.01f && std::fabs(plain.score - 50.0f) < 0.01f &&
                   chained.chain == 5 && std::fabs(chained.multiplier - 1.6f) < 0.001f);
    printf("[%s] 5-chain scores %.0f vs %.0f unchained (+30%%), mult %.2f\n",
           margin ? "ok" : "FAIL", chained.score, plain.score, chained.multiplier);
    if (!margin) fails++;

    // a mistimed input breaks the chain and resets the multiplier
    FlowChain mistimed;
    mistimed.registerInput(FLOW_STRIKE, 0.0f, 1.0f);
    mistimed.registerInput(FLOW_STRIKE, 0.5f, 1.0f);
    FlowResult br = mistimed.registerInput(FLOW_STRIKE, 5.0f, 1.0f);
    bool broke = (br.broke && br.chain == 1 && std::fabs(br.multiplier - 1.0f) < 0.001f);
    printf("[%s] mistimed input breaks chain (mult back to 1.0)\n", broke ? "ok" : "FAIL");
    if (!broke) fails++;

    // silence past the window breaks the chain on its own (the tick path)
    FlowChain silent;
    silent.registerInput(FLOW_GRAPPLE, 0.0f, 1.0f);
    bool decayed = silent.decay(3.0f);
    bool stillThere = !silent.decay(0.5f);   // nothing left to break
    printf("[%s] decay breaks a hanging chain\n", (decayed && stillThere) ? "ok" : "FAIL");
    if (!(decayed && stillThere)) fails++;

    // taunts count as links and pay crowd heat
    FlowChain showboat;
    showboat.registerInput(FLOW_STRIKE, 0.0f, 1.0f);
    FlowResult taunt = showboat.registerInput(FLOW_TAUNT, 0.5f, 1.0f);
    bool tauntLinks = (taunt.linked && taunt.chain == 2 && taunt.heatBonus > 0.0f);
    printf("[%s] taunt links (chain %d) and pays heat %.1f\n",
           tauntLinks ? "ok" : "FAIL", taunt.chain, taunt.heatBonus);
    if (!tauntLinks) fails++;

    // the kinetic weight matters: the same chain hit harder scores more
    FlowChain soft, hard;
    soft.registerInput(FLOW_STRIKE, 0.0f, 1.0f);
    soft.registerInput(FLOW_STRIKE, 0.5f, 1.0f);
    hard.registerInput(FLOW_STRIKE, 0.0f, 2.0f);
    hard.registerInput(FLOW_STRIKE, 0.5f, 2.0f);
    bool weighted = (std::fabs(hard.score - 2.0f * soft.score) < 0.01f);
    printf("[%s] impact weighting: hard chain %.1f = 2x soft %.1f\n",
           weighted ? "ok" : "FAIL", hard.score, soft.score);
    if (!weighted) fails++;

    printf(fails ? "\n%d FAIL\n" : "\nALL PASS\n", fails);
    return fails ? 1 : 0;
}
