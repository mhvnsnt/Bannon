using Cpp2IlInjected;
using GB.Game.Critters;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x2000524")]
public class WanderingState : BirdFSMState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A69")]
	private BirdActor actorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001A6A")]
	private float TimeSinceLastNodeChange;

	[Cpp2IlInjected.Token(Token = "0x6001D55")]
	[Cpp2IlInjected.Address(RVA = "0x52E800", Offset = "0x52D800", VA = "0x18052E800")]
	public WanderingState(BirdFSM stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D56")]
	[Cpp2IlInjected.Address(RVA = "0x52E870", Offset = "0x52D870", VA = "0x18052E870", Slot = "4")]
	public override void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D57")]
	[Cpp2IlInjected.Address(RVA = "0x52E900", Offset = "0x52D900", VA = "0x18052E900", Slot = "6")]
	public override void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D58")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public override void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D59")]
	[Cpp2IlInjected.Address(RVA = "0x52DA10", Offset = "0x52CA10", VA = "0x18052DA10", Slot = "11")]
	public override void FixedUpdateLogicClient()
	{
	}
}
