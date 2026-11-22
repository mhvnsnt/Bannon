using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.Health.Events;

[Cpp2IlInjected.Token(Token = "0x2000697")]
public class ChangeEffectEvent : BaseEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021CC")]
	public float multiplayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40021CD")]
	public float solid;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021CE")]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40021CF")]
	public InteractableObject interactable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40021D0")]
	public Collision collision;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40021D1")]
	public bool healing;

	[Cpp2IlInjected.Token(Token = "0x6002790")]
	[Cpp2IlInjected.Address(RVA = "0x60DD80", Offset = "0x60CD80", VA = "0x18060DD80")]
	public ChangeEffectEvent(HealthTracker target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002791")]
	[Cpp2IlInjected.Address(RVA = "0x60DDF0", Offset = "0x60CDF0", VA = "0x18060DDF0", Slot = "4")]
	public override void Reset()
	{
	}
}
