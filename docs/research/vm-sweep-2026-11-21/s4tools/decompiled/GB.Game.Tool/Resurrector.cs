using Cpp2IlInjected;
using Femur;
using GB.Game.Tool.ActorEvents;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x200064B")]
public class Resurrector : MonoBehaviour, IActorOnTriggerEvent
{
	[Cpp2IlInjected.Token(Token = "0x6002655")]
	[Cpp2IlInjected.Address(RVA = "0x5FE120", Offset = "0x5FD120", VA = "0x1805FE120", Slot = "4")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002656")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Resurrector()
	{
	}
}
