using System.Collections.Generic;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.Localization;

[Cpp2IlInjected.Token(Token = "0x200023B")]
public class LanguageSwitcher : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000B15")]
	[SerializeField]
	private LocalizedStringTable table;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000B16")]
	[SerializeField]
	private TMP_Text entryPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000B17")]
	private bool displayAllStrings;

	[Cpp2IlInjected.Token(Token = "0x6000B9A")]
	[Cpp2IlInjected.Address(RVA = "0x78AAE0", Offset = "0x789AE0", VA = "0x18078AAE0")]
	public void SetValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B9B")]
	[Cpp2IlInjected.Address(RVA = "0x78B160", Offset = "0x78A160", VA = "0x18078B160")]
	public void PopulateTableWithErrorStrins(List<string> list)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B9C")]
	[Cpp2IlInjected.Address(RVA = "0x78B9B0", Offset = "0x78A9B0", VA = "0x18078B9B0")]
	public void PopulateTable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B9D")]
	[Cpp2IlInjected.Address(RVA = "0x78C230", Offset = "0x78B230", VA = "0x18078C230")]
	public void ChangeDisplayedStrings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B9E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LanguageSwitcher()
	{
	}
}
