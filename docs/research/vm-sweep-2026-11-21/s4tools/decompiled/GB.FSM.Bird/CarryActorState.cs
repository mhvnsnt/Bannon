using Cpp2IlInjected;
using GB.Game.Critters;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x200051D")]
public class CarryActorState : BirdFSMState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A58")]
	private BirdActor actorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001A59")]
	private float currentAttackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001A5A")]
	private float baseAttackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001A5B")]
	private float maxAttackVelocity;

	[Cpp2IlInjected.Token(Token = "0x6001D32")]
	[Cpp2IlInjected.Address(RVA = "0x5299A0", Offset = "0x5289A0", VA = "0x1805299A0")]
	public CarryActorState(BirdFSM stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D33")]
	[Cpp2IlInjected.Address(RVA = "0x529A10", Offset = "0x528A10", VA = "0x180529A10", Slot = "4")]
	public override void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D34")]
	[Cpp2IlInjected.Address(RVA = "0x529A80", Offset = "0x528A80", VA = "0x180529A80", Slot = "6")]
	public override void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D35")]
	[Cpp2IlInjected.Address(RVA = "0x52ABA0", Offset = "0x529BA0", VA = "0x18052ABA0", Slot = "8")]
	public override void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D36")]
	[Cpp2IlInjected.Address(RVA = "0x528940", Offset = "0x527940", VA = "0x180528940", Slot = "11")]
	public override void FixedUpdateLogicClient()
	{
	}
}
