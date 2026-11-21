using Cpp2IlInjected;
using Femur;

namespace GB.Game.Tool.ActorEvents.Triggers;

[Cpp2IlInjected.Token(Token = "0x2000658")]
public class OneTimeTrigger : TriggerCheck
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002109")]
	private bool _triggered;

	[Cpp2IlInjected.Token(Token = "0x6002686")]
	[Cpp2IlInjected.Address(RVA = "0x600610", Offset = "0x5FF610", VA = "0x180600610", Slot = "7")]
	public override bool Active()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002687")]
	[Cpp2IlInjected.Address(RVA = "0x493B40", Offset = "0x492B40", VA = "0x180493B40", Slot = "8")]
	public override bool Blocked(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002688")]
	[Cpp2IlInjected.Address(RVA = "0x600620", Offset = "0x5FF620", VA = "0x180600620", Slot = "9")]
	public override bool Trigger(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002689")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public OneTimeTrigger()
	{
	}
}
