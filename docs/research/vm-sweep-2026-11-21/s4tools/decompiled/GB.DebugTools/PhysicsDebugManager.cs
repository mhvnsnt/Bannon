using System.Collections.Generic;
using Cpp2IlInjected;

namespace GB.DebugTools;

[Cpp2IlInjected.Token(Token = "0x2000806")]
public class PhysicsDebugManager
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40028D8")]
	private List<PhysicsTimeProperty> m_PhysicsTimeProperty;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028D9")]
	private int m_CurrentBufferIndex;

	[Cpp2IlInjected.Token(Token = "0x6003151")]
	[Cpp2IlInjected.Address(RVA = "0x6E77E0", Offset = "0x6E67E0", VA = "0x1806E77E0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003152")]
	[Cpp2IlInjected.Address(RVA = "0x6E79E0", Offset = "0x6E69E0", VA = "0x1806E79E0")]
	public void AddStat(string debugVariableName, string profilerStatName, float lowWarningLimitMs = -1f, float highWarningLimitMs = -1f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003153")]
	[Cpp2IlInjected.Address(RVA = "0x6E7BC0", Offset = "0x6E6BC0", VA = "0x1806E7BC0")]
	public PhysicsDebugManager()
	{
	}
}
