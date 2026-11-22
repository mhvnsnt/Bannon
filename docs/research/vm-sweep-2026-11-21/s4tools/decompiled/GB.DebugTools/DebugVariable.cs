using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.DebugTools;

[Cpp2IlInjected.Token(Token = "0x2000801")]
public class DebugVariable<T> : IDebugVariable
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40028BC")]
	public T value;

	[Cpp2IlInjected.Token(Token = "0x17000504")]
	public string Name
	{
		[Cpp2IlInjected.Token(Token = "0x6003126")]
		[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0", Slot = "4")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6003127")]
		[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220", Slot = "5")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000505")]
	public string Group
	{
		[Cpp2IlInjected.Token(Token = "0x6003128")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "6")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6003129")]
		[Cpp2IlInjected.Address(RVA = "0x3C7170", Offset = "0x3C6170", VA = "0x1803C7170", Slot = "7")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000506")]
	public Color Color
	{
		[Cpp2IlInjected.Token(Token = "0x600312A")]
		[Cpp2IlInjected.Address(RVA = "0xD19FB0", Offset = "0xD18FB0", VA = "0x180D19FB0", Slot = "8")]
		[CompilerGenerated]
		get
		{
			return default(Color);
		}
		[Cpp2IlInjected.Token(Token = "0x600312B")]
		[Cpp2IlInjected.Address(RVA = "0xEE2C20", Offset = "0xEE1C20", VA = "0x180EE2C20", Slot = "9")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000507")]
	public DebugVariables.DebugVariableCheckMode UpdateMode
	{
		[Cpp2IlInjected.Token(Token = "0x600312C")]
		[Cpp2IlInjected.Address(RVA = "0x482C30", Offset = "0x481C30", VA = "0x180482C30", Slot = "10")]
		[CompilerGenerated]
		get
		{
			return default(DebugVariables.DebugVariableCheckMode);
		}
		[Cpp2IlInjected.Token(Token = "0x600312D")]
		[Cpp2IlInjected.Address(RVA = "0x8F7FC0", Offset = "0x8F6FC0", VA = "0x1808F7FC0", Slot = "11")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000508")]
	public Action OnChange
	{
		[Cpp2IlInjected.Token(Token = "0x600312E")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AD0", Offset = "0x4B5AD0", VA = "0x1804B6AD0")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600312F")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AE0", Offset = "0x4B5AE0", VA = "0x1804B6AE0")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003130")]
	[Cpp2IlInjected.Address(RVA = "0xEE2C30", Offset = "0xEE1C30", VA = "0x180EE2C30")]
	public DebugVariable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003131")]
	[Cpp2IlInjected.Address(RVA = "0xEE2C90", Offset = "0xEE1C90", VA = "0x180EE2C90")]
	public DebugVariable(Action OnChangeFunc)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003132")]
	[Cpp2IlInjected.Address(RVA = "0xEE2D20", Offset = "0xEE1D20", VA = "0x180EE2D20", Slot = "14")]
	public virtual string GetValueString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003133")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "12")]
	public bool ShouldDelete()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003134")]
	[Cpp2IlInjected.Address(RVA = "0xEE2D70", Offset = "0xEE1D70", VA = "0x180EE2D70", Slot = "15")]
	public virtual void ChangeValue(T newValue)
	{
	}
}
