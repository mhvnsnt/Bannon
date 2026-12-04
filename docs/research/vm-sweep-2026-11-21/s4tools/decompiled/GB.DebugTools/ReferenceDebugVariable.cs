using System.Reflection;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.DebugTools;

[Cpp2IlInjected.Token(Token = "0x2000802")]
public class ReferenceDebugVariable : IDebugVariable
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40028BD")]
	public FieldInfo fieldInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028BE")]
	public object context;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40028BF")]
	public Object unityObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40028C0")]
	public string path;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40028C1")]
	private string _name;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40028C4")]
	public int depth;

	[Cpp2IlInjected.Token(Token = "0x17000509")]
	public string Name
	{
		[Cpp2IlInjected.Token(Token = "0x6003135")]
		[Cpp2IlInjected.Address(RVA = "0x5777F0", Offset = "0x5767F0", VA = "0x1805777F0", Slot = "4")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6003136")]
		[Cpp2IlInjected.Address(RVA = "0x6E5350", Offset = "0x6E4350", VA = "0x1806E5350", Slot = "5")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700050A")]
	public string Group
	{
		[Cpp2IlInjected.Token(Token = "0x6003137")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AD0", Offset = "0x4B5AD0", VA = "0x1804B6AD0", Slot = "6")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6003138")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AE0", Offset = "0x4B5AE0", VA = "0x1804B6AE0", Slot = "7")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700050B")]
	public Color Color
	{
		[Cpp2IlInjected.Token(Token = "0x6003139")]
		[Cpp2IlInjected.Address(RVA = "0x6E5360", Offset = "0x6E4360", VA = "0x1806E5360", Slot = "8")]
		[CompilerGenerated]
		get
		{
			return default(Color);
		}
		[Cpp2IlInjected.Token(Token = "0x600313A")]
		[Cpp2IlInjected.Address(RVA = "0x6E5370", Offset = "0x6E4370", VA = "0x1806E5370", Slot = "9")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700050C")]
	public DebugVariables.DebugVariableCheckMode UpdateMode
	{
		[Cpp2IlInjected.Token(Token = "0x600313B")]
		[Cpp2IlInjected.Address(RVA = "0x662410", Offset = "0x661410", VA = "0x180662410", Slot = "10")]
		[CompilerGenerated]
		get
		{
			return default(DebugVariables.DebugVariableCheckMode);
		}
		[Cpp2IlInjected.Token(Token = "0x600313C")]
		[Cpp2IlInjected.Address(RVA = "0x6E5380", Offset = "0x6E4380", VA = "0x1806E5380", Slot = "11")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600313D")]
	[Cpp2IlInjected.Address(RVA = "0x6E5390", Offset = "0x6E4390", VA = "0x1806E5390")]
	public ReferenceDebugVariable(Object context, FieldInfo fieldInfo, string path)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600313E")]
	[Cpp2IlInjected.Address(RVA = "0x6E5550", Offset = "0x6E4550", VA = "0x1806E5550", Slot = "12")]
	public bool ShouldDelete()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600313F")]
	[Cpp2IlInjected.Address(RVA = "0x6E5650", Offset = "0x6E4650", VA = "0x1806E5650", Slot = "13")]
	public string GetValueString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003140")]
	[Cpp2IlInjected.Address(RVA = "0x6E56D0", Offset = "0x6E46D0", VA = "0x1806E56D0")]
	private object FindObjectReference(Object context, string[] path)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003141")]
	[Cpp2IlInjected.Address(RVA = "0x6E5800", Offset = "0x6E4800", VA = "0x1806E5800")]
	private void SetName(string name)
	{
	}
}
