using System.Runtime.InteropServices;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.Localization;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006D2")]
public class LocalisedText : TextMeshProUGUI
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x7C0")]
	[Cpp2IlInjected.Token(Token = "0x40022A4")]
	public bool useCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C8")]
	[Cpp2IlInjected.Token(Token = "0x40022A5")]
	[SerializeField]
	private string _lastCode;

	[Cpp2IlInjected.Token(Token = "0x17000436")]
	public string LastCode
	{
		[Cpp2IlInjected.Token(Token = "0x60028DD")]
		[Cpp2IlInjected.Address(RVA = "0x61F750", Offset = "0x61E750", VA = "0x18061F750")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60028DE")]
		[Cpp2IlInjected.Address(RVA = "0x61F760", Offset = "0x61E760", VA = "0x18061F760")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000437")]
	public new string text
	{
		[Cpp2IlInjected.Token(Token = "0x60028DF")]
		[Cpp2IlInjected.Address(RVA = "0x61F770", Offset = "0x61E770", VA = "0x18061F770")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60028E0")]
		[Cpp2IlInjected.Address(RVA = "0x61F780", Offset = "0x61E780", VA = "0x18061F780")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000438")]
	public string Code
	{
		[Cpp2IlInjected.Token(Token = "0x60028E1")]
		[Cpp2IlInjected.Address(RVA = "0x61F750", Offset = "0x61E750", VA = "0x18061F750")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60028E2")]
		[Cpp2IlInjected.Address(RVA = "0x61F890", Offset = "0x61E890", VA = "0x18061F890")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60028E3")]
	[Cpp2IlInjected.Address(RVA = "0x61F910", Offset = "0x61E910", VA = "0x18061F910")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028E4")]
	[Cpp2IlInjected.Address(RVA = "0x61F970", Offset = "0x61E970", VA = "0x18061F970")]
	protected new void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028E5")]
	[Cpp2IlInjected.Address(RVA = "0x61FB50", Offset = "0x61EB50", VA = "0x18061FB50")]
	protected new void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028E6")]
	[Cpp2IlInjected.Address(RVA = "0x61FC10", Offset = "0x61EC10", VA = "0x18061FC10")]
	public void UpdateText([Optional] Locale locale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028E7")]
	[Cpp2IlInjected.Address(RVA = "0x61FC90", Offset = "0x61EC90", VA = "0x18061FC90")]
	public LocalisedText()
	{
	}
}
