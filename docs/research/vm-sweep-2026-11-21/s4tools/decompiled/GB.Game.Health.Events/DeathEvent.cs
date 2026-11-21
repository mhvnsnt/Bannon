using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.Health.Events;

[Cpp2IlInjected.Token(Token = "0x2000698")]
public class DeathEvent : BaseEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021D2")]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021D3")]
	public InteractableObject interactable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40021D4")]
	public Collision collision;

	[Cpp2IlInjected.Token(Token = "0x6002792")]
	[Cpp2IlInjected.Address(RVA = "0x60DD80", Offset = "0x60CD80", VA = "0x18060DD80")]
	public DeathEvent(HealthTracker target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002793")]
	[Cpp2IlInjected.Address(RVA = "0x60DE10", Offset = "0x60CE10", VA = "0x18060DE10", Slot = "4")]
	public override void Reset()
	{
	}
}
