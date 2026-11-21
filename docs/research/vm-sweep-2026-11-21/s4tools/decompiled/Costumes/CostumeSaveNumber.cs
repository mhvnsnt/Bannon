using System;
using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20004AC")]
public class CostumeSaveNumber
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001874")]
	public string CodeNumber;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001875")]
	public RectTransform Image;

	[Cpp2IlInjected.Token(Token = "0x6001A31")]
	[Cpp2IlInjected.Address(RVA = "0x4E4E70", Offset = "0x4E3E70", VA = "0x1804E4E70")]
	public CostumeSaveNumber()
	{
	}
}
