using Cpp2IlInjected;
using Femur;

namespace GB.Game.Tool.ActorEvents.Triggers;

[Cpp2IlInjected.Token(Token = "0x2000656")]
public interface ITriggerBase
{
	[Cpp2IlInjected.Token(Token = "0x600267F")]
	[Cpp2IlInjected.Address(Slot = "0")]
	bool Active();

	[Cpp2IlInjected.Token(Token = "0x6002680")]
	[Cpp2IlInjected.Address(Slot = "1")]
	bool Blocked(Actor actor);

	[Cpp2IlInjected.Token(Token = "0x6002681")]
	[Cpp2IlInjected.Address(Slot = "2")]
	bool Trigger(Actor actor);
}
