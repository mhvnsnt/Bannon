using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Utils.Settings;

[Cpp2IlInjected.Token(Token = "0x2000750")]
public class ApplyInfo : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400255B")]
	[SerializeField]
	private bool _clearOnDisabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x400255C")]
	private bool _needsOption;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400255D")]
	private List<OptionsMenu> _currentOptions;

	[Cpp2IlInjected.Token(Token = "0x6002C86")]
	[Cpp2IlInjected.Address(RVA = "0x66ADA0", Offset = "0x669DA0", VA = "0x18066ADA0")]
	public void AddOptions(OptionsMenu option)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C87")]
	[Cpp2IlInjected.Address(RVA = "0x66ADF0", Offset = "0x669DF0", VA = "0x18066ADF0")]
	public void RemoveOptions(OptionsMenu option)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C88")]
	[Cpp2IlInjected.Address(RVA = "0x66AE40", Offset = "0x669E40", VA = "0x18066AE40")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C89")]
	[Cpp2IlInjected.Address(RVA = "0x66AE50", Offset = "0x669E50", VA = "0x18066AE50")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C8A")]
	[Cpp2IlInjected.Address(RVA = "0x66AED0", Offset = "0x669ED0", VA = "0x18066AED0")]
	public void Apply()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C8B")]
	[Cpp2IlInjected.Address(RVA = "0x66B0A0", Offset = "0x66A0A0", VA = "0x18066B0A0")]
	public void Reject()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C8C")]
	[Cpp2IlInjected.Address(RVA = "0x66B270", Offset = "0x66A270", VA = "0x18066B270")]
	public ApplyInfo()
	{
	}
}
