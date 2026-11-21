using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.UI.Utils.Settings;

[Cpp2IlInjected.Token(Token = "0x200074E")]
public class LocalizedInputMapHandeler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002551")]
	[SerializeField]
	public List<LocalizedInputMap> _inputMap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002552")]
	[SerializeField]
	private List<LocalizedTextReplacer> _mapTextFieldComponents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002553")]
	[SerializeField]
	private Image _overrideImage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002554")]
	public int CurrentMapIndex;

	[Cpp2IlInjected.Token(Token = "0x4002555")]
	public const int DefaultMapIndex = 0;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4002556")]
	public int TESTINGMAPTOLOAD;

	[Cpp2IlInjected.Token(Token = "0x6002C7A")]
	[Cpp2IlInjected.Address(RVA = "0x6696D0", Offset = "0x6686D0", VA = "0x1806696D0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C7B")]
	[Cpp2IlInjected.Address(RVA = "0x6696E0", Offset = "0x6686E0", VA = "0x1806696E0")]
	[ContextMenu("DEBUG: LOAD")]
	public void TESTINGLOAD()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C7C")]
	[Cpp2IlInjected.Address(RVA = "0x6696F0", Offset = "0x6686F0", VA = "0x1806696F0")]
	public void LoadInputMap(int Index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C7D")]
	[Cpp2IlInjected.Address(RVA = "0x669A20", Offset = "0x668A20", VA = "0x180669A20")]
	[ContextMenu("Find All Inputs")]
	public void FindAllInputs()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C7E")]
	[Cpp2IlInjected.Address(RVA = "0x66A050", Offset = "0x669050", VA = "0x18066A050")]
	public LocalizedInputMapHandeler()
	{
	}
}
