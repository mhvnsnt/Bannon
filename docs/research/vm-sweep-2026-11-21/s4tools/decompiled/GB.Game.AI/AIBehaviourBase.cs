using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.AI;

[Cpp2IlInjected.Token(Token = "0x2000699")]
public class AIBehaviourBase : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021D5")]
	protected List<TargetObjective> _targetPool;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021D6")]
	[SerializeField]
	protected int _targetObjectivePoolStartSize;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021D7")]
	public Action<Actor> OnBehaviourComplete;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40021D8")]
	[HideInInspector]
	public bool isComplete;

	[Cpp2IlInjected.Token(Token = "0x6002794")]
	[Cpp2IlInjected.Address(RVA = "0x60DE30", Offset = "0x60CE30", VA = "0x18060DE30", Slot = "4")]
	protected virtual void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002795")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public virtual void ExecuteBehaviour(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002796")]
	[Cpp2IlInjected.Address(RVA = "0x60DF60", Offset = "0x60CF60", VA = "0x18060DF60")]
	protected TargetObjective GetObjectiveHandler()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002797")]
	[Cpp2IlInjected.Address(RVA = "0x60E0A0", Offset = "0x60D0A0", VA = "0x18060E0A0")]
	public AIBehaviourBase()
	{
	}
}
