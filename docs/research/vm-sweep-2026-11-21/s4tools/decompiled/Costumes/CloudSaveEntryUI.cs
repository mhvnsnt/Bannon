using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x200049B")]
public class CloudSaveEntryUI : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001814")]
	public RectTransform NumersList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001815")]
	public List<CostumeSaveNumber> SaveNumbers;

	[Cpp2IlInjected.Token(Token = "0x60019A8")]
	[Cpp2IlInjected.Address(RVA = "0x4DCD10", Offset = "0x4DBD10", VA = "0x1804DCD10")]
	public void BuildSaveEntryCode(string code)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019A9")]
	[Cpp2IlInjected.Address(RVA = "0x4DD170", Offset = "0x4DC170", VA = "0x1804DD170")]
	public CloudSaveEntryUI()
	{
	}
}
