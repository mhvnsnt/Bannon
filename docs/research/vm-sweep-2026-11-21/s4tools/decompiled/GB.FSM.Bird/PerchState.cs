using Cpp2IlInjected;
using GB.Game.Critters;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x2000521")]
public class PerchState : BirdFSMState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A65")]
	private BirdActor actorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001A66")]
	private float perchActionTime;

	[Cpp2IlInjected.Token(Token = "0x6001D46")]
	[Cpp2IlInjected.Address(RVA = "0x52DA60", Offset = "0x52CA60", VA = "0x18052DA60")]
	public PerchState(BirdFSM stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D47")]
	[Cpp2IlInjected.Address(RVA = "0x52DAD0", Offset = "0x52CAD0", VA = "0x18052DAD0", Slot = "4")]
	public override void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D48")]
	[Cpp2IlInjected.Address(RVA = "0x52DB80", Offset = "0x52CB80", VA = "0x18052DB80", Slot = "6")]
	public override void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D49")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public override void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D4A")]
	[Cpp2IlInjected.Address(RVA = "0x52E0F0", Offset = "0x52D0F0", VA = "0x18052E0F0", Slot = "11")]
	public override void FixedUpdateLogicClient()
	{
	}
}
