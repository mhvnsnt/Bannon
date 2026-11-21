using Cpp2IlInjected;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x200051C")]
public class BirdFSMState : BaseState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001A56")]
	protected BirdFSM birdMachine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001A57")]
	private BirdFSM.BirdStateID stateID;

	[Cpp2IlInjected.Token(Token = "0x6001D2F")]
	[Cpp2IlInjected.Address(RVA = "0x529950", Offset = "0x528950", VA = "0x180529950")]
	public BirdFSM.BirdStateID GetID()
	{
		return default(BirdFSM.BirdStateID);
	}

	[Cpp2IlInjected.Token(Token = "0x6001D30")]
	[Cpp2IlInjected.Address(RVA = "0x529960", Offset = "0x528960", VA = "0x180529960")]
	public BirdFSMState(string name, BirdFSM stateMachine, BirdFSM.BirdStateID thisStateID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D31")]
	[Cpp2IlInjected.Address(RVA = "0x529980", Offset = "0x528980", VA = "0x180529980", Slot = "4")]
	public override void EnterServer()
	{
	}
}
