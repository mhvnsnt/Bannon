using Cpp2IlInjected;
using GB.Game.Critters;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x200051A")]
public class AttackingActorState : BirdFSMState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A4E")]
	private BirdActor actorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001A4F")]
	private float maxAttackVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001A50")]
	private float attackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001A51")]
	private float stuckResetTimer;

	[Cpp2IlInjected.Token(Token = "0x4001A52")]
	private const float REFRESH_THRESHOLD = 3f;

	[Cpp2IlInjected.Token(Token = "0x6001D25")]
	[Cpp2IlInjected.Address(RVA = "0x5278C0", Offset = "0x5268C0", VA = "0x1805278C0")]
	public AttackingActorState(BirdFSM stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D26")]
	[Cpp2IlInjected.Address(RVA = "0x527930", Offset = "0x526930", VA = "0x180527930", Slot = "4")]
	public override void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D27")]
	[Cpp2IlInjected.Address(RVA = "0x5279C0", Offset = "0x5269C0", VA = "0x1805279C0", Slot = "6")]
	public override void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D28")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public override void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D29")]
	[Cpp2IlInjected.Address(RVA = "0x528940", Offset = "0x527940", VA = "0x180528940", Slot = "11")]
	public override void FixedUpdateLogicClient()
	{
	}
}
