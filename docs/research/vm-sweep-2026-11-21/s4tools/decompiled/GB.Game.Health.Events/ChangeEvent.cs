using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.Health.Events;

[Cpp2IlInjected.Token(Token = "0x2000696")]
public class ChangeEvent : BaseEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021C8")]
	public float change;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021C9")]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40021CA")]
	public InteractableObject interactable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40021CB")]
	public Collision collision;

	[Cpp2IlInjected.Token(Token = "0x600278E")]
	[Cpp2IlInjected.Address(RVA = "0x60DD80", Offset = "0x60CD80", VA = "0x18060DD80")]
	public ChangeEvent(HealthTracker target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600278F")]
	[Cpp2IlInjected.Address(RVA = "0x60DDD0", Offset = "0x60CDD0", VA = "0x18060DDD0", Slot = "4")]
	public override void Reset()
	{
	}
}
