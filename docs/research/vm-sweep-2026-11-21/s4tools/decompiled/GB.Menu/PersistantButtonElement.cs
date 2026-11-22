using System;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Menu;

[Cpp2IlInjected.Token(Token = "0x20005B4")]
public class PersistantButtonElement : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001DA4")]
	public Image image;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001DA5")]
	public TextMeshProUGUI text;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001DA6")]
	public PersistantButtonAction button;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001DA7")]
	public BoxCollider2D buttonCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001DA8")]
	private int _activeCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001DA9")]
	private Sprite switchSprite;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001DAA")]
	private Sprite switchHorizontalSprite;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001DAB")]
	private Sprite xboxSprite;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001DAC")]
	private Sprite ps4Sprite;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001DAD")]
	private Sprite kbmSprite;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001DAE")]
	private InputMapActions ourAction;

	[Cpp2IlInjected.Token(Token = "0x17000324")]
	public int ActiveCounter
	{
		[Cpp2IlInjected.Token(Token = "0x600220B")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600220C")]
		[Cpp2IlInjected.Address(RVA = "0x5AAE90", Offset = "0x5A9E90", VA = "0x1805AAE90")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600220D")]
	[Cpp2IlInjected.Address(RVA = "0x5AB010", Offset = "0x5AA010", VA = "0x1805AB010")]
	public void Setup(InputMapActions action, MenuInputConfig config, PersistantButtonController.ControllerType type)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600220E")]
	[Cpp2IlInjected.Address(RVA = "0x5AB0F0", Offset = "0x5AA0F0", VA = "0x1805AB0F0")]
	public void AddCallback(Action callback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600220F")]
	[Cpp2IlInjected.Address(RVA = "0x5AB1B0", Offset = "0x5AA1B0", VA = "0x1805AB1B0")]
	public void RemoveCallbacks()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002210")]
	[Cpp2IlInjected.Address(RVA = "0x5AB1D0", Offset = "0x5AA1D0", VA = "0x1805AB1D0")]
	public void RemoveCallback(Action callback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002211")]
	[Cpp2IlInjected.Address(RVA = "0x5AB200", Offset = "0x5AA200", VA = "0x1805AB200")]
	public void UpdateText(string newText, bool upperCase = true, bool shouldLocalise = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002212")]
	[Cpp2IlInjected.Address(RVA = "0x5AB330", Offset = "0x5AA330", VA = "0x1805AB330")]
	public void SetSprite(PersistantButtonController.ControllerType type)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002213")]
	[Cpp2IlInjected.Address(RVA = "0x5AB3F0", Offset = "0x5AA3F0", VA = "0x1805AB3F0")]
	private void OnRectTransformDimensionsChange()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002214")]
	[Cpp2IlInjected.Address(RVA = "0x5AB680", Offset = "0x5AA680", VA = "0x1805AB680")]
	public PersistantButtonElement()
	{
	}
}
