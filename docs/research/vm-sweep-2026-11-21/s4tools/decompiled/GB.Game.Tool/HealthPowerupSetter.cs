using Cpp2IlInjected;
using Femur;
using GB.Game.Tool.ActorEvents;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x2000642")]
public class HealthPowerupSetter : MonoBehaviour, IActorOnTriggerEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40020AD")]
	[SerializeField]
	private bool _setInvulnerable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x40020AE")]
	[SerializeField]
	private bool _giveInvulnerable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A")]
	[Cpp2IlInjected.Token(Token = "0x40020AF")]
	[SerializeField]
	private bool _setImmortal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B")]
	[Cpp2IlInjected.Token(Token = "0x40020B0")]
	[SerializeField]
	private bool _giveImmortal;

	[Cpp2IlInjected.Token(Token = "0x600262A")]
	[Cpp2IlInjected.Address(RVA = "0x5FB340", Offset = "0x5FA340", VA = "0x1805FB340", Slot = "4")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600262B")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public HealthPowerupSetter()
	{
	}
}
