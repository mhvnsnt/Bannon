using Cpp2IlInjected;
using Femur;

namespace GB.Game.Tool.ActorEvents.Triggers;

[Cpp2IlInjected.Token(Token = "0x2000657")]
public class TriggerCheck : ITriggerBase
{
	[Cpp2IlInjected.Token(Token = "0x6002682")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "7")]
	public virtual bool Active()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002683")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public virtual bool Blocked(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002684")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "9")]
	public virtual bool Trigger(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002685")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public TriggerCheck()
	{
	}
}
