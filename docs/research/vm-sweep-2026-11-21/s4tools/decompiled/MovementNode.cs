using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002AA")]
public class MovementNode : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20002AB")]
	public enum NodeType
	{
		[Cpp2IlInjected.Token(Token = "0x4000E16")]
		Idle,
		[Cpp2IlInjected.Token(Token = "0x4000E17")]
		Movement,
		[Cpp2IlInjected.Token(Token = "0x4000E18")]
		Drop
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000E0B")]
	public NodeType type;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000E0C")]
	public float autoNodeMaxDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000E0D")]
	public float autoNodeRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000E0E")]
	public MovementNode[] adjacentNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000E0F")]
	public bool active;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000E10")]
	public float radius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000E11")]
	public MovementNode closestMoveNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000E12")]
	public List<MovementNode> NodePathKeys;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000E13")]
	public List<MovementNode> NodePathValues;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000E14")]
	public Dictionary<MovementNode, MovementNode> pathWeights;

	[Cpp2IlInjected.Token(Token = "0x6000DE5")]
	[Cpp2IlInjected.Address(RVA = "0x7BCF90", Offset = "0x7BBF90", VA = "0x1807BCF90")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DE6")]
	[Cpp2IlInjected.Address(RVA = "0x7BD140", Offset = "0x7BC140", VA = "0x1807BD140")]
	[ContextMenu("AutoConnectNodes")]
	public void AutoConnectNodes()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DE7")]
	[Cpp2IlInjected.Address(RVA = "0x7BD780", Offset = "0x7BC780", VA = "0x1807BD780")]
	[ContextMenu("RemoveNullRefs")]
	public void RemoveNullRefs()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DE8")]
	[Cpp2IlInjected.Address(RVA = "0x7BDAB0", Offset = "0x7BCAB0", VA = "0x1807BDAB0")]
	[ContextMenu("SetClosestMovementNode")]
	public void SetClosestMoveNode()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DE9")]
	[Cpp2IlInjected.Address(RVA = "0x7BDF10", Offset = "0x7BCF10", VA = "0x1807BDF10")]
	[ContextMenu("OutputNodeList")]
	public void OutputNodeList()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DEA")]
	[Cpp2IlInjected.Address(RVA = "0x7BE480", Offset = "0x7BD480", VA = "0x1807BE480")]
	public MovementNode()
	{
	}
}
