using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using GB.Utils;
using UnityEngine;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x2000674")]
public class ObjectivePartInAreaSafe : ObjectivePartInArea
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400215F")]
	protected List<Actor> _awarded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002160")]
	[SerializeField]
	[EnumUtils.EnumFlags]
	private Actor.ActorState _neededState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4002161")]
	[EnumUtils.EnumFlags]
	[SerializeField]
	private Actor.ActorState _notStates;

	[Cpp2IlInjected.Token(Token = "0x60026F4")]
	[Cpp2IlInjected.Address(RVA = "0x6053A0", Offset = "0x6043A0", VA = "0x1806053A0", Slot = "7")]
	protected override bool OnActorEntered(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026F5")]
	[Cpp2IlInjected.Address(RVA = "0x605440", Offset = "0x604440", VA = "0x180605440", Slot = "8")]
	protected override bool OnActorExited(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026F6")]
	[Cpp2IlInjected.Address(RVA = "0x6054A0", Offset = "0x6044A0", VA = "0x1806054A0")]
	protected bool CheckAward(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026F7")]
	[Cpp2IlInjected.Address(RVA = "0x6054D0", Offset = "0x6044D0", VA = "0x1806054D0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026F8")]
	[Cpp2IlInjected.Address(RVA = "0x6057E0", Offset = "0x6047E0", VA = "0x1806057E0")]
	public ObjectivePartInAreaSafe()
	{
	}
}
