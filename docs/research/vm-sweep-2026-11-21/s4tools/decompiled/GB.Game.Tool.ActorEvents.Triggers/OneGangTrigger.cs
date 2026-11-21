using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;

namespace GB.Game.Tool.ActorEvents.Triggers;

[Cpp2IlInjected.Token(Token = "0x2000659")]
public class OneGangTrigger : TriggerCheck
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400210A")]
	private List<int> _triggered;

	[Cpp2IlInjected.Token(Token = "0x600268A")]
	[Cpp2IlInjected.Address(RVA = "0x600630", Offset = "0x5FF630", VA = "0x180600630", Slot = "8")]
	public override bool Blocked(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600268B")]
	[Cpp2IlInjected.Address(RVA = "0x6006C0", Offset = "0x5FF6C0", VA = "0x1806006C0", Slot = "9")]
	public override bool Trigger(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600268C")]
	[Cpp2IlInjected.Address(RVA = "0x600770", Offset = "0x5FF770", VA = "0x180600770")]
	public OneGangTrigger()
	{
	}
}
