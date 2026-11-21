using Cpp2IlInjected;
using Femur;

namespace GB.Game.Tool.ActorEvents;

[Cpp2IlInjected.Token(Token = "0x200064E")]
internal interface IActorOnTriggerEvent
{
	[Cpp2IlInjected.Token(Token = "0x6002663")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void Event(Actor actor);
}
