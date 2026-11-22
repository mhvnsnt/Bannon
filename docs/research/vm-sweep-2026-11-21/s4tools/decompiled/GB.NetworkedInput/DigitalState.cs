using Cpp2IlInjected;

namespace GB.NetworkedInput;

[Cpp2IlInjected.Token(Token = "0x200059F")]
public class DigitalState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001D29")]
	public bool PreviousState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x11")]
	[Cpp2IlInjected.Token(Token = "0x4001D2A")]
	public bool CurrentState;

	[Cpp2IlInjected.Token(Token = "0x600217E")]
	[Cpp2IlInjected.Address(RVA = "0x5A3080", Offset = "0x5A2080", VA = "0x1805A3080")]
	public DigitalState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600217F")]
	[Cpp2IlInjected.Address(RVA = "0x5A3080", Offset = "0x5A2080", VA = "0x1805A3080")]
	public void Flush()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002180")]
	[Cpp2IlInjected.Address(RVA = "0x493B60", Offset = "0x492B60", VA = "0x180493B60")]
	public bool GetState()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002181")]
	[Cpp2IlInjected.Address(RVA = "0x5A3090", Offset = "0x5A2090", VA = "0x1805A3090")]
	public bool GetJustDown()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002182")]
	[Cpp2IlInjected.Address(RVA = "0x5A30A0", Offset = "0x5A20A0", VA = "0x1805A30A0")]
	public bool GetJustUp()
	{
		return default(bool);
	}
}
