using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004D3")]
public class MaterialColorChanger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400192D")]
	private Material _locaMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400192E")]
	private Color _localColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400192F")]
	private Color _previousColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001930")]
	private Color _originalColor;

	[Cpp2IlInjected.Token(Token = "0x17000241")]
	public Material LocalMaterial
	{
		[Cpp2IlInjected.Token(Token = "0x6001B2E")]
		[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001B2F")]
		[Cpp2IlInjected.Address(RVA = "0x4F2800", Offset = "0x4F1800", VA = "0x1804F2800")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000242")]
	public Color LocalColor
	{
		[Cpp2IlInjected.Token(Token = "0x6001B30")]
		[Cpp2IlInjected.Address(RVA = "0x4F28D0", Offset = "0x4F18D0", VA = "0x1804F28D0")]
		get
		{
			return default(Color);
		}
		[Cpp2IlInjected.Token(Token = "0x6001B31")]
		[Cpp2IlInjected.Address(RVA = "0x4F28E0", Offset = "0x4F18E0", VA = "0x1804F28E0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000243")]
	public Color PreviousColor
	{
		[Cpp2IlInjected.Token(Token = "0x6001B32")]
		[Cpp2IlInjected.Address(RVA = "0x4F29B0", Offset = "0x4F19B0", VA = "0x1804F29B0")]
		get
		{
			return default(Color);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000244")]
	public Color OriginalColor
	{
		[Cpp2IlInjected.Token(Token = "0x6001B33")]
		[Cpp2IlInjected.Address(RVA = "0x4F29C0", Offset = "0x4F19C0", VA = "0x1804F29C0")]
		get
		{
			return default(Color);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001B2D")]
	[Cpp2IlInjected.Address(RVA = "0x4F2800", Offset = "0x4F1800", VA = "0x1804F2800")]
	public MaterialColorChanger(Material localMaterial)
	{
	}
}
