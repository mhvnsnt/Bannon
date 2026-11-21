using System;
using Cpp2IlInjected;

namespace CoreNet.StateSync.States;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200041A")]
public class BaseState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001634")]
	public float Timestamp;

	[Cpp2IlInjected.Token(Token = "0x6001662")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public BaseState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001663")]
	[Cpp2IlInjected.Address(RVA = "0x491A80", Offset = "0x490A80", VA = "0x180491A80")]
	public BaseState(float timestamp)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001664")]
	[Cpp2IlInjected.Address(RVA = "0x4AB060", Offset = "0x4AA060", VA = "0x1804AB060")]
	public void Set(BaseState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001665")]
	[Cpp2IlInjected.Address(RVA = "0x491A80", Offset = "0x490A80", VA = "0x180491A80")]
	public void Set(float timestamp)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001666")]
	[Cpp2IlInjected.Address(RVA = "0x4AB080", Offset = "0x4AA080", VA = "0x1804AB080", Slot = "3")]
	public override string ToString()
	{
		return null;
	}
}
