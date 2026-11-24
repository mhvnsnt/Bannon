// Copyright BANNON.
#include "BannonCombatGraph.h"

UBannonCombatGraph::UBannonCombatGraph()
{
	PrimaryComponentTick.bCanEverTick = false;   // the graph only moves when queried
}

bool UBannonCombatGraph::Resolve(const FBannonCombatGraphQuery& Query, FName& OutMoveId)
{
	OutMoveId = NAME_None;

	// Start from the current node; with no current node, enter by context tag (the
	// graph is entered by matching a tag, not by calling a function — S1 §4.12).
	FName FromNode = CurrentNode;
	if (FromNode.IsNone())
	{
		FromNode = FindEntryNode(Query.IntentTag);
		if (FromNode.IsNone())
		{
			return false;   // no entry point for this intent — the caller falls back
		}
	}

	// Take the highest-priority edge whose three inputs match (ties: first wins).
	const FBannonCombatGraphEdge* BestEdge = nullptr;
	for (const FBannonCombatGraphEdge& Edge : Edges)
	{
		if (Edge.FromNode != FromNode)
		{
			continue;
		}
		if (Edge.IntentTag.IsValid() && Edge.IntentTag != Query.IntentTag)
		{
			continue;   // an empty intent tag matches any intent
		}
		if (Edge.RequiredInstigatorState != EBannonOpponentState::Any &&
			Edge.RequiredInstigatorState != Query.InstigatorState)
		{
			continue;
		}
		if (Edge.RequiredTargetState != EBannonOpponentState::Any &&
			Edge.RequiredTargetState != Query.TargetState)
		{
			continue;
		}
		if (Query.InstigatorCondition < Edge.MinCondition)
		{
			continue;   // a wrecked wrestler cannot take the hard edges
		}
		if (!BestEdge || Edge.Priority > BestEdge->Priority)
		{
			BestEdge = &Edge;
		}
	}
	if (!BestEdge)
	{
		return false;   // no edge matches — the typed entries run as before
	}

	// Advance to the target node and return its move (a decision node has no move —
	// the caller queries again from the new position).
	CurrentNode = BestEdge->ToNode;
	const FBannonCombatGraphNode* Target = FindNode(CurrentNode);
	if (!Target || Target->MoveId.IsNone())
	{
		return false;
	}
	OutMoveId = Target->MoveId;
	return true;
}

FName UBannonCombatGraph::FindEntryNode(FGameplayTag ContextTag) const
{
	if (!ContextTag.IsValid())
	{
		return NAME_None;
	}
	for (const FBannonCombatGraphNode& Node : Nodes)
	{
		if (Node.ContextTags.Contains(ContextTag))
		{
			return Node.NodeId;
		}
	}
	return NAME_None;
}

FName UBannonCombatGraph::FindNodeForMove(FName MoveId) const
{
	if (MoveId.IsNone())
	{
		return NAME_None;
	}
	for (const FBannonCombatGraphNode& Node : Nodes)
	{
		if (Node.MoveId == MoveId)
		{
			return Node.NodeId;
		}
	}
	return NAME_None;
}

bool UBannonCombatGraph::SetCurrentNode(FName NodeId)
{
	if (!FindNode(NodeId))
	{
		return false;
	}
	CurrentNode = NodeId;
	return true;
}

void UBannonCombatGraph::ResetForMatch()
{
	CurrentNode = NAME_None;
}

const FBannonCombatGraphNode* UBannonCombatGraph::FindNode(FName NodeId) const
{
	for (const FBannonCombatGraphNode& Node : Nodes)
	{
		if (Node.NodeId == NodeId)
		{
			return &Node;
		}
	}
	return nullptr;
}
