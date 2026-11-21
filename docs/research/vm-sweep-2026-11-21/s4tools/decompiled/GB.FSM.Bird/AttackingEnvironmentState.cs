using Cpp2IlInjected;
using GB.Game.Critters;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x200051B")]
public class AttackingEnvironmentState : BirdFSMState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A53")]
	private BirdActor actorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001A54")]
	private float maxAttackVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001A55")]
	private float attackForce;

	[Cpp2IlInjected.Token(Token = "0x6001D2A")]
	[Cpp2IlInjected.Address(RVA = "0x528990", Offset = "0x527990", VA = "0x180528990")]
	public AttackingEnvironmentState(BirdFSM stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D2B")]
	[Cpp2IlInjected.Address(RVA = "0x528A00", Offset = "0x527A00", VA = "0x180528A00", Slot = "4")]
	public override void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D2C")]
	[Cpp2IlInjected.Address(RVA = "0x528A90", Offset = "0x527A90", VA = "0x180528A90", Slot = "6")]
	public override void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D2D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public override void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D2E")]
	[Cpp2IlInjected.Address(RVA = "0x528940", Offset = "0x527940", VA = "0x180528940", Slot = "11")]
	public override void FixedUpdateLogicClient()
	{
	}
}
