using Cpp2IlInjected;
using UnityEngine;

namespace GB.DebugTools;

[Cpp2IlInjected.Token(Token = "0x2000800")]
public interface IDebugVariable
{
	[Cpp2IlInjected.Token(Token = "0x17000500")]
	string Name
	{
		[Cpp2IlInjected.Token(Token = "0x600311C")]
		[Cpp2IlInjected.Address(Slot = "0")]
		get;
		[Cpp2IlInjected.Token(Token = "0x600311D")]
		[Cpp2IlInjected.Address(Slot = "1")]
		set;
	}

	[Cpp2IlInjected.Token(Token = "0x17000501")]
	string Group
	{
		[Cpp2IlInjected.Token(Token = "0x600311E")]
		[Cpp2IlInjected.Address(Slot = "2")]
		get;
		[Cpp2IlInjected.Token(Token = "0x600311F")]
		[Cpp2IlInjected.Address(Slot = "3")]
		set;
	}

	[Cpp2IlInjected.Token(Token = "0x17000502")]
	Color Color
	{
		[Cpp2IlInjected.Token(Token = "0x6003120")]
		[Cpp2IlInjected.Address(Slot = "4")]
		get;
		[Cpp2IlInjected.Token(Token = "0x6003121")]
		[Cpp2IlInjected.Address(Slot = "5")]
		set;
	}

	[Cpp2IlInjected.Token(Token = "0x17000503")]
	DebugVariables.DebugVariableCheckMode UpdateMode
	{
		[Cpp2IlInjected.Token(Token = "0x6003122")]
		[Cpp2IlInjected.Address(Slot = "6")]
		get;
		[Cpp2IlInjected.Token(Token = "0x6003123")]
		[Cpp2IlInjected.Address(Slot = "7")]
		set;
	}

	[Cpp2IlInjected.Token(Token = "0x6003124")]
	[Cpp2IlInjected.Address(Slot = "8")]
	bool ShouldDelete();

	[Cpp2IlInjected.Token(Token = "0x6003125")]
	[Cpp2IlInjected.Address(Slot = "9")]
	string GetValueString();
}
