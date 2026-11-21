using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;

namespace GB.Game.Tool.ActorEvents.Triggers;

[Cpp2IlInjected.Token(Token = "0x200065A")]
public class OneActorTrigger : TriggerCheck
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400210B")]
	private List<Actor> _triggered;

	[Cpp2IlInjected.Token(Token = "0x600268D")]
	[Cpp2IlInjected.Address(RVA = "0x6007E0", Offset = "0x5FF7E0", VA = "0x1806007E0")]
	public OneActorTrigger()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600268E")]
	[Cpp2IlInjected.Address(RVA = "0x6008C0", Offset = "0x5FF8C0", VA = "0x1806008C0", Slot = "1")]
	~OneActorTrigger()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600268F")]
	[Cpp2IlInjected.Address(RVA = "0x600980", Offset = "0x5FF980", VA = "0x180600980")]
	private void Actor_OnActorDestroyed(Actor obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002690")]
	[Cpp2IlInjected.Address(RVA = "0x6009E0", Offset = "0x5FF9E0", VA = "0x1806009E0", Slot = "8")]
	public override bool Blocked(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002691")]
	[Cpp2IlInjected.Address(RVA = "0x600A70", Offset = "0x5FFA70", VA = "0x180600A70", Slot = "9")]
	public override bool Trigger(Actor actor)
	{
		return default(bool);
	}
}
