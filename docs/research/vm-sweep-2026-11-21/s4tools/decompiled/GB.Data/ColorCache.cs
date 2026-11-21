using Costumes;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Data;

[Cpp2IlInjected.Token(Token = "0x20006A5")]
public class ColorCache
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002203")]
	public Color PlayerColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002204")]
	public Color CostumeColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002205")]
	public int DatabaseIndex;

	[Cpp2IlInjected.Token(Token = "0x60027DC")]
	[Cpp2IlInjected.Address(RVA = "0x6104F0", Offset = "0x60F4F0", VA = "0x1806104F0")]
	public ColorCache(int index = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027DD")]
	[Cpp2IlInjected.Address(RVA = "0x610510", Offset = "0x60F510", VA = "0x180610510")]
	public ColorCache(Color player, Color costume, int index = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60027DE")]
	[Cpp2IlInjected.Address(RVA = "0x610530", Offset = "0x60F530", VA = "0x180610530")]
	public ColorCache(ColorObject color, int index = -1)
	{
	}
}
