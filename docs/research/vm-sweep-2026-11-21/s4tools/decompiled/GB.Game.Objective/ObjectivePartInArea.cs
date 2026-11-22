using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x2000673")]
public class ObjectivePartInArea : ObjectivePartTrigger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400215E")]
	protected List<Actor> _inArea;

	[Cpp2IlInjected.Token(Token = "0x60026F0")]
	[Cpp2IlInjected.Address(RVA = "0x604DF0", Offset = "0x603DF0", VA = "0x180604DF0", Slot = "7")]
	protected override bool OnActorEntered(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026F1")]
	[Cpp2IlInjected.Address(RVA = "0x604E40", Offset = "0x603E40", VA = "0x180604E40")]
	public void OnTriggerExit(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026F2")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "8")]
	protected virtual bool OnActorExited(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026F3")]
	[Cpp2IlInjected.Address(RVA = "0x605290", Offset = "0x604290", VA = "0x180605290")]
	public ObjectivePartInArea()
	{
	}
}
