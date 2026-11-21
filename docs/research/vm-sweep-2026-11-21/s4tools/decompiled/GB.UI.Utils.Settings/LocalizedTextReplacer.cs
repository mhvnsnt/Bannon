using System.Collections.Generic;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.Localization;
using UnityEngine.UI;

namespace GB.UI.Utils.Settings;

[Cpp2IlInjected.Token(Token = "0x200074F")]
public class LocalizedTextReplacer : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002557")]
	[SerializeField]
	public List<LocalizedString> Texts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002558")]
	public string myText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002559")]
	public TextMeshProUGUI _target;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400255A")]
	public Text _targetText;

	[Cpp2IlInjected.Token(Token = "0x6002C7F")]
	[Cpp2IlInjected.Address(RVA = "0x66A0F0", Offset = "0x6690F0", VA = "0x18066A0F0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C80")]
	[Cpp2IlInjected.Address(RVA = "0x66A1F0", Offset = "0x6691F0", VA = "0x18066A1F0")]
	private void ClearEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C81")]
	[Cpp2IlInjected.Address(RVA = "0x66A340", Offset = "0x669340", VA = "0x18066A340")]
	[ContextMenu("SETUP EVENTS")]
	private void SetupEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C82")]
	[Cpp2IlInjected.Address(RVA = "0x66A450", Offset = "0x669450", VA = "0x18066A450")]
	public void SetStringList(List<LocalizedString> newStrings)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C83")]
	[Cpp2IlInjected.Address(RVA = "0x66A800", Offset = "0x669800", VA = "0x18066A800")]
	[ContextMenu("REFRSH")]
	public void RefreshText()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C84")]
	[Cpp2IlInjected.Address(RVA = "0x66ACD0", Offset = "0x669CD0", VA = "0x18066ACD0")]
	public void UpdateTextFields(string newString)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C85")]
	[Cpp2IlInjected.Address(RVA = "0x66ACE0", Offset = "0x669CE0", VA = "0x18066ACE0")]
	public LocalizedTextReplacer()
	{
	}
}
