using Cpp2IlInjected;
using GB.Game.Critters;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x2000520")]
public class IdleState : BirdFSMState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A64")]
	private BirdActor actorRef;

	[Cpp2IlInjected.Token(Token = "0x6001D41")]
	[Cpp2IlInjected.Address(RVA = "0x52CE00", Offset = "0x52BE00", VA = "0x18052CE00")]
	public IdleState(BirdFSM stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D42")]
	[Cpp2IlInjected.Address(RVA = "0x52CE70", Offset = "0x52BE70", VA = "0x18052CE70", Slot = "4")]
	public override void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D43")]
	[Cpp2IlInjected.Address(RVA = "0x52CEF0", Offset = "0x52BEF0", VA = "0x18052CEF0", Slot = "6")]
	public override void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D44")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public override void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D45")]
	[Cpp2IlInjected.Address(RVA = "0x52DA10", Offset = "0x52CA10", VA = "0x18052DA10", Slot = "11")]
	public override void FixedUpdateLogicClient()
	{
	}
}
