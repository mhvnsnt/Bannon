using Cpp2IlInjected;
using GB.Game.Critters;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x200051F")]
public class DropOnActorState : BirdFSMState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A60")]
	private BirdActor actorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001A61")]
	private float currentAttackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001A62")]
	private float baseAttackForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001A63")]
	private float upForceMod;

	[Cpp2IlInjected.Token(Token = "0x6001D3C")]
	[Cpp2IlInjected.Address(RVA = "0x52BFA0", Offset = "0x52AFA0", VA = "0x18052BFA0")]
	public DropOnActorState(BirdFSM stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D3D")]
	[Cpp2IlInjected.Address(RVA = "0x52C010", Offset = "0x52B010", VA = "0x18052C010", Slot = "4")]
	public override void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D3E")]
	[Cpp2IlInjected.Address(RVA = "0x52C0A0", Offset = "0x52B0A0", VA = "0x18052C0A0", Slot = "6")]
	public override void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D3F")]
	[Cpp2IlInjected.Address(RVA = "0x52ABA0", Offset = "0x529BA0", VA = "0x18052ABA0", Slot = "8")]
	public override void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D40")]
	[Cpp2IlInjected.Address(RVA = "0x528940", Offset = "0x527940", VA = "0x180528940", Slot = "11")]
	public override void FixedUpdateLogicClient()
	{
	}
}
