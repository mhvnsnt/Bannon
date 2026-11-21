using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20004C0")]
public class ColorDatabase : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40018D8")]
	[SerializeField]
	private List<ColorObject> _colorObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40018D9")]
	[SerializeField]
	private ushort currentUID;

	[Cpp2IlInjected.Token(Token = "0x6001AAD")]
	[Cpp2IlInjected.Address(RVA = "0x4EC150", Offset = "0x4EB150", VA = "0x1804EC150")]
	private ushort NewUID()
	{
		return default(ushort);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AAE")]
	[Cpp2IlInjected.Address(RVA = "0x3D98A0", Offset = "0x3D88A0", VA = "0x1803D98A0")]
	public ushort GetCurrentUID()
	{
		return default(ushort);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AAF")]
	[Cpp2IlInjected.Address(RVA = "0x4EC260", Offset = "0x4EB260", VA = "0x1804EC260")]
	public void CreateNewColorObject()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AB0")]
	[Cpp2IlInjected.Address(RVA = "0x4EC320", Offset = "0x4EB320", VA = "0x1804EC320")]
	public bool CreateNewColorOjbectWithUid(ushort uid)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AB1")]
	[Cpp2IlInjected.Address(RVA = "0x4EC490", Offset = "0x4EB490", VA = "0x1804EC490")]
	public int ColorObjectsCount()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AB2")]
	[Cpp2IlInjected.Address(RVA = "0x4EC4D0", Offset = "0x4EB4D0", VA = "0x1804EC4D0")]
	public ColorObject GetColorObjectAtIndex(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AB3")]
	[Cpp2IlInjected.Address(RVA = "0x4EC560", Offset = "0x4EB560", VA = "0x1804EC560")]
	public int MoveColorObject(int index, int newIndex)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AB4")]
	[Cpp2IlInjected.Address(RVA = "0x4EC650", Offset = "0x4EB650", VA = "0x1804EC650")]
	public int IndexOfColorObject(ColorObject color)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AB5")]
	[Cpp2IlInjected.Address(RVA = "0x4EC6D0", Offset = "0x4EB6D0", VA = "0x1804EC6D0")]
	public ColorObject GetColorOjectWithID(ushort id)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AB6")]
	[Cpp2IlInjected.Address(RVA = "0x4EC7A0", Offset = "0x4EB7A0", VA = "0x1804EC7A0")]
	public void RemoveColorObjectAtIndex(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AB7")]
	[Cpp2IlInjected.Address(RVA = "0x4EC800", Offset = "0x4EB800", VA = "0x1804EC800")]
	public List<ColorObject> GetColorObjects()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AB8")]
	[Cpp2IlInjected.Address(RVA = "0x4EC880", Offset = "0x4EB880", VA = "0x1804EC880")]
	public string GetLOCCodeForColour(Color color)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AB9")]
	[Cpp2IlInjected.Address(RVA = "0x4ECA30", Offset = "0x4EBA30", VA = "0x1804ECA30")]
	public ColorDatabase()
	{
	}
}
