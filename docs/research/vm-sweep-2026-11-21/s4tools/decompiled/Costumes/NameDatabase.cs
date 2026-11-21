using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20004CC")]
public class NameDatabase : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001909")]
	public int MaxLenght;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400190A")]
	[SerializeField]
	private string _defaultName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400190B")]
	[SerializeField]
	private List<string> _names;

	[Cpp2IlInjected.Token(Token = "0x17000234")]
	public string DefaultName
	{
		[Cpp2IlInjected.Token(Token = "0x6001AE5")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001AE6")]
		[Cpp2IlInjected.Address(RVA = "0x4EED00", Offset = "0x4EDD00", VA = "0x1804EED00")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001AE7")]
	[Cpp2IlInjected.Address(RVA = "0x4EED40", Offset = "0x4EDD40", VA = "0x1804EED40")]
	public void AddName(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AE8")]
	[Cpp2IlInjected.Address(RVA = "0x4EEE20", Offset = "0x4EDE20", VA = "0x1804EEE20")]
	public int NamessCount()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AE9")]
	[Cpp2IlInjected.Address(RVA = "0x4EEE60", Offset = "0x4EDE60", VA = "0x1804EEE60")]
	public string GetNameAtIndex(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AEA")]
	[Cpp2IlInjected.Address(RVA = "0x4EEED0", Offset = "0x4EDED0", VA = "0x1804EEED0")]
	public void SetNameAtIndex(int index, string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AEB")]
	[Cpp2IlInjected.Address(RVA = "0x4EEF90", Offset = "0x4EDF90", VA = "0x1804EEF90")]
	public void DeleteNameAtIndex(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AEC")]
	[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
	public string GetDefaultName()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AED")]
	[Cpp2IlInjected.Address(RVA = "0x4EEFF0", Offset = "0x4EDFF0", VA = "0x1804EEFF0")]
	public string GetRandomName()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AEE")]
	[Cpp2IlInjected.Address(RVA = "0x4EF130", Offset = "0x4EE130", VA = "0x1804EF130")]
	public string ConcantString(string value)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AEF")]
	[Cpp2IlInjected.Address(RVA = "0x4EF170", Offset = "0x4EE170", VA = "0x1804EF170")]
	public NameDatabase()
	{
	}
}
