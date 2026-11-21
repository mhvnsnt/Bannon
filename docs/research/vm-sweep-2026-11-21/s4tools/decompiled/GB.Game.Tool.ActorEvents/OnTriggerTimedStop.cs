using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.Tool.ActorEvents;

[Cpp2IlInjected.Token(Token = "0x2000655")]
public class OnTriggerTimedStop : MonoBehaviour, IActorOnTriggerEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002107")]
	[SerializeField]
	private OnTriggerTimedEvent _target;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002108")]
	[SerializeField]
	private bool _trigger;

	[Cpp2IlInjected.Token(Token = "0x600267D")]
	[Cpp2IlInjected.Address(RVA = "0x6004F0", Offset = "0x5FF4F0", VA = "0x1806004F0", Slot = "4")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600267E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public OnTriggerTimedStop()
	{
	}
}
