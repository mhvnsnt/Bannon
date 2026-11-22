using Cpp2IlInjected;
using GB.Game.Critters;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x200051E")]
public class CarryEnvironmentState : BirdFSMState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A5C")]
	private BirdActor actorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001A5D")]
	private float currentAttackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001A5E")]
	private float baseAttackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001A5F")]
	private float maxAttackVelocity;

	[Cpp2IlInjected.Token(Token = "0x6001D37")]
	[Cpp2IlInjected.Address(RVA = "0x52ABC0", Offset = "0x529BC0", VA = "0x18052ABC0")]
	public CarryEnvironmentState(BirdFSM stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D38")]
	[Cpp2IlInjected.Address(RVA = "0x52AC30", Offset = "0x529C30", VA = "0x18052AC30", Slot = "4")]
	public override void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D39")]
	[Cpp2IlInjected.Address(RVA = "0x52ACA0", Offset = "0x529CA0", VA = "0x18052ACA0", Slot = "6")]
	public override void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D3A")]
	[Cpp2IlInjected.Address(RVA = "0x52ABA0", Offset = "0x529BA0", VA = "0x18052ABA0", Slot = "8")]
	public override void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D3B")]
	[Cpp2IlInjected.Address(RVA = "0x528940", Offset = "0x527940", VA = "0x180528940", Slot = "11")]
	public override void FixedUpdateLogicClient()
	{
	}
}
