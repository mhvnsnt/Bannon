using Cpp2IlInjected;
using Femur;
using GB.Game.Tool.ActorEvents;
using UnityEngine;

namespace GB.Game.AI;

[Cpp2IlInjected.Token(Token = "0x20006A0")]
public class BeastDirectorStopAction : MonoBehaviour, IActorOnTriggerEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021F2")]
	[SerializeField]
	private BeastDirector _target;

	[Cpp2IlInjected.Token(Token = "0x60027BF")]
	[Cpp2IlInjected.Address(RVA = "0x60F9F0", Offset = "0x60E9F0", VA = "0x18060F9F0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027C0")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027C1")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BeastDirectorStopAction()
	{
	}
}
