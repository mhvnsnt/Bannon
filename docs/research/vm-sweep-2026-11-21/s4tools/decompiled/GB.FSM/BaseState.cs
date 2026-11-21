using Cpp2IlInjected;

namespace GB.FSM;

[Cpp2IlInjected.Token(Token = "0x2000518")]
public class BaseState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001A4A")]
	public string name;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001A4B")]
	protected StateMachine stateMachine;

	[Cpp2IlInjected.Token(Token = "0x6001D11")]
	[Cpp2IlInjected.Address(RVA = "0x4FDEC0", Offset = "0x4FCEC0", VA = "0x1804FDEC0")]
	public BaseState(string name, StateMachine stateMachine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D12")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public virtual void EnterServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D13")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public virtual void UpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D14")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	public virtual void FixedUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D15")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "7")]
	public virtual void LateUpdateLogicServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D16")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public virtual void ExitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D17")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public virtual void EnterClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D18")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public virtual void UpdateLogicClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D19")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "11")]
	public virtual void FixedUpdateLogicClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D1A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "12")]
	public virtual void LateUpdateLogicClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D1B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "13")]
	public virtual void ExitClient()
	{
	}
}
