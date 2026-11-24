// Copyright BANNON.
// BANNON_COMBAT_GRAPH — the content-driven combat graph (S5, from S1 §4.12).
//
// SOURCE: Neckbreaker: Visceral Pro Wrestling's combat graph, as described in S1
// §4.12 (the teardown). The graph is how Neckbreaker routes combat: nodes are
// situations, edges are transitions, and a transition is chosen by THREE inputs —
// an intent tag, the instigator's state, and the target's state. Context tags are
// the entry points (the graph is entered by matching a tag, not by calling a
// function), and the graph is GAS-coupled (the intent tag comes from the input /
// ability layer as a gameplay tag).
//
// HOW IT REPLACES / EXTENDS W5's RESOLVER: the resolver today routes by typed C++
// entries (ResolveStrike / ResolveGrapple / ...) — the routing is hard-coded, one
// function per move kind. The graph moves that routing into DATA: a designer adds a
// node and an edge instead of a new function, and the same three inputs that pick a
// move in Neckbreaker pick a move here. The evolution is phased (see below); this
// PR is Phase 1.
//
//   Phase 1 (THIS PR): the graph model + one path routed through it. The resolver's
//   ResolveViaGraph consults the graph first (intent + instigator state + target
//   state -> a MoveID, executed through ExecuteWiredMove); when the graph has no
//   answer, the typed entries run as before. The graph ships with its node/edge
//   tables editable in the editor — no content yet beyond the shape.
//   Phase 2 (follow-up): the typed entries' routing moves into graph data — the
//   graph owns the strike/grapple/dive/taunt/pin dispatch, and the typed entries
//   become thin wrappers that build a query and execute the result.
//   Phase 3 (follow-up): the graph owns ALL routing, including the counter graph
//   (a counter is an edge from the victim's state back to the attacker's) and the
//   chain-wrestling graph (lock-up edges gated on Condition). The typed entries are
//   removed.
//
// THE THREE-INPUT SIGNATURE (S1 §4.12): every edge answers "how do I do this using
// the combat graph" — the intent tag says what the player wants (a gameplay tag,
// e.g. Bannon.Combat.Grapple — the GAS side supplies it), the instigator state says
// what the attacker is doing, the target state says what the victim is doing. Both
// states reuse EBannonOpponentState (BannonMoveData.h) — the pose vocabulary the
// move rows already use for gating (Standing / GroundedFaceUp / Dazed / TreeOfWoe /
// OnTopRope / AtTable / ...), so the graph and the move data gate on the same words.
// Edges may also gate on the instigator's Condition (the S5 coefficient — a wrecked
// wrestler cannot take the hard edges), which is the fourth, optional input.
//
// VERIFICATION: STRUCTURALLY_VERIFIED — no UE toolchain in the sandbox. First real
// UE compile is the UE5/Lyra build program's job.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "GameplayTagContainer.h"
#include "BannonMoveData.h"
#include "BannonCombatGraph.generated.h"

/** The three-input query (S1 §4.12): intent tag + instigator state + target state.
 * InstigatorCondition is the optional fourth input (the S5 Condition coefficient) —
 * edges may require a minimum Condition to be taken. */
USTRUCT(BlueprintType)
struct FBannonCombatGraphQuery
{
	GENERATED_BODY()

	/** What the player wants (a gameplay tag from the input / GAS layer). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	FGameplayTag IntentTag;

	/** What the attacker is doing (Standing / Dazed / OnTopRope / ...). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	EBannonOpponentState InstigatorState = EBannonOpponentState::Any;

	/** What the victim is doing. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	EBannonOpponentState TargetState = EBannonOpponentState::Any;

	/** The instigator's Condition 0..1 (the S5 coefficient). 1.0 = fresh. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	float InstigatorCondition = 1.0f;
};

/** One node of the graph: a situation. A node with a MoveId resolves to that move
 * (executed through the resolver's ExecuteWiredMove); a node with no MoveId is a
 * decision node — the graph passes through it to the next edge. ContextTags are the
 * entry points: the graph is entered by matching a tag, not by calling a function. */
USTRUCT(BlueprintType)
struct FBannonCombatGraphNode
{
	GENERATED_BODY()

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	FName NodeId;

	/** The move this node resolves to (a MoveID from the move table), or None. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	FName MoveId;

	/** Entry-point tags: the graph enters this node when a query's intent matches
	 * one of these (used when the graph has no current node). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	TArray<FGameplayTag> ContextTags;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	FString Description;
};

/** One edge of the graph: a transition from one situation to another, gated on the
 * three inputs. An empty IntentTag matches any intent; Any states match any state;
 * MinCondition 0 means no Condition gate. When several edges match, the highest
 * Priority wins (ties break by table order — first wins). */
USTRUCT(BlueprintType)
struct FBannonCombatGraphEdge
{
	GENERATED_BODY()

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	FName FromNode;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	FName ToNode;

	/** The intent this edge answers (empty = any intent). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	FGameplayTag IntentTag;

	/** What the instigator must be doing (Any = any state). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	EBannonOpponentState RequiredInstigatorState = EBannonOpponentState::Any;

	/** What the target must be doing (Any = any state). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	EBannonOpponentState RequiredTargetState = EBannonOpponentState::Any;

	/** Minimum instigator Condition to take this edge (0 = no gate). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	float MinCondition = 0.0f;

	/** Higher wins when several edges match. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	int32 Priority = 0;
};

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonCombatGraph : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonCombatGraph();

	/** All nodes (editable in the editor; a DataTable import is Phase 2). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	TArray<FBannonCombatGraphNode> Nodes;

	/** All edges. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|CombatGraph")
	TArray<FBannonCombatGraphEdge> Edges;

	/** Resolve a query to a move: from the current node (or the entry node matching
	 * the intent's context tag), take the highest-priority edge whose three inputs
	 * match, advance to its target node, and return that node's MoveId. False when
	 * no edge matches (the caller falls back to the typed entries) or the target
	 * node has no MoveId (a decision node — the caller queries again from the new
	 * position). */
	UFUNCTION(BlueprintCallable, Category="Bannon|CombatGraph")
	bool Resolve(const FBannonCombatGraphQuery& Query, FName& OutMoveId);

	/** The entry node for a context tag (the node whose ContextTags contain it).
	 * None when no node claims the tag. */
	UFUNCTION(BlueprintPure, Category="Bannon|CombatGraph")
	FName FindEntryNode(FGameplayTag ContextTag) const;

	/** The node for a move id (the node whose MoveId matches). None when unmapped. */
	UFUNCTION(BlueprintPure, Category="Bannon|CombatGraph")
	FName FindNodeForMove(FName MoveId) const;

	/** Where the graph is now (None before the first resolution). */
	UFUNCTION(BlueprintPure, Category="Bannon|CombatGraph")
	FName GetCurrentNode() const { return CurrentNode; }

	/** Move the graph to a node (the choreography layer sets this when a move lands
	 * outside the graph — e.g. a scripted sequence — so the next query starts from
	 * the right situation). False when the node does not exist. */
	UFUNCTION(BlueprintCallable, Category="Bannon|CombatGraph")
	bool SetCurrentNode(FName NodeId);

	/** Clear the graph's position. Call on match start. */
	UFUNCTION(BlueprintCallable, Category="Bannon|CombatGraph")
	void ResetForMatch();

private:
	const FBannonCombatGraphNode* FindNode(FName NodeId) const;

	/** Where the graph is now (None before the first resolution). */
	UPROPERTY()
	FName CurrentNode;
};
