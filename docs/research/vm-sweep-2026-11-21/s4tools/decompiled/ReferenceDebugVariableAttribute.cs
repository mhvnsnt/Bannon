using System;
using Cpp2IlInjected;
using GB.DebugTools;

[Cpp2IlInjected.Token(Token = "0x2000073")]
public class ReferenceDebugVariableAttribute : Attribute
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4000181")]
	public string name;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000182")]
	public string groupName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000183")]
	public DebugVariables.DebugVariableCheckMode updateMode;

	[Cpp2IlInjected.Token(Token = "0x6000232")]
	[Cpp2IlInjected.Address(RVA = "0x3DC300", Offset = "0x3DB300", VA = "0x1803DC300")]
	public ReferenceDebugVariableAttribute(string name = "", string groupName = "", DebugVariables.DebugVariableCheckMode updateMode = DebugVariables.DebugVariableCheckMode.None)
	{
	}
}
