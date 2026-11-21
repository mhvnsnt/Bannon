using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Localization.Components;
using UnityEngine.Localization.Tables;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20000F0")]
public class LocalizeTextureWithAspectRatioEvent : LocalizeTextureEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40003C3")]
	[SerializeField]
	private AspectRatioFitter _fitter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40003C4")]
	private TableReference defaultAssetTableReference;

	[Cpp2IlInjected.Token(Token = "0x60004F7")]
	[Cpp2IlInjected.Address(RVA = "0x545660", Offset = "0x544660", VA = "0x180545660")]
	public void SetAssetEntryKey(string key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004F8")]
	[Cpp2IlInjected.Address(RVA = "0x545740", Offset = "0x544740", VA = "0x180545740")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004F9")]
	[Cpp2IlInjected.Address(RVA = "0x5458B0", Offset = "0x5448B0", VA = "0x1805458B0", Slot = "8")]
	protected override void UpdateAsset(Texture texure)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004FA")]
	[Cpp2IlInjected.Address(RVA = "0x545B50", Offset = "0x544B50", VA = "0x180545B50")]
	public bool TableContainsEntryForKey(string key)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60004FB")]
	[Cpp2IlInjected.Address(RVA = "0x545C60", Offset = "0x544C60", VA = "0x180545C60")]
	public LocalizeTextureWithAspectRatioEvent()
	{
	}
}
