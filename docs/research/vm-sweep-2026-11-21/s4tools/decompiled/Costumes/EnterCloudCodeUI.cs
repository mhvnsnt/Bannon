using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004B1")]
public class EnterCloudCodeUI : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20004B2")]
	public delegate void CodeReturned(string code);

	[Cpp2IlInjected.Token(Token = "0x20004B3")]
	public delegate void BackPressed();

	[Cpp2IlInjected.Token(Token = "0x4001895")]
	public const int CLOUD_CODE_LENGTH = 7;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001896")]
	public Button OkButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001897")]
	public Button BackButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001898")]
	public RectTransform ButtonPanel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001899")]
	public CloudCodeButton CloudCodeButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400189A")]
	private List<CloudCodeButton> _cloudCodeButtons;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400189B")]
	private CodeReturned _codeReturned;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400189C")]
	private BackPressed _backPressed;

	[Cpp2IlInjected.Token(Token = "0x6001A52")]
	[Cpp2IlInjected.Address(RVA = "0x4E6B00", Offset = "0x4E5B00", VA = "0x1804E6B00")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A53")]
	[Cpp2IlInjected.Address(RVA = "0x4E7160", Offset = "0x4E6160", VA = "0x1804E7160")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A54")]
	[Cpp2IlInjected.Address(RVA = "0x4E73E0", Offset = "0x4E63E0", VA = "0x1804E73E0")]
	public void Activate(CodeReturned codeReturned, BackPressed backPressed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A55")]
	[Cpp2IlInjected.Address(RVA = "0x4E7490", Offset = "0x4E6490", VA = "0x1804E7490")]
	public void ReturnCode()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A56")]
	[Cpp2IlInjected.Address(RVA = "0x4E7960", Offset = "0x4E6960", VA = "0x1804E7960")]
	public void PressedBack()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A57")]
	[Cpp2IlInjected.Address(RVA = "0x4E7A80", Offset = "0x4E6A80", VA = "0x1804E7A80")]
	public void SelectFirstButton()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A58")]
	[Cpp2IlInjected.Address(RVA = "0x4E7B10", Offset = "0x4E6B10", VA = "0x1804E7B10")]
	private void UpdateButtonNavigation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A59")]
	[Cpp2IlInjected.Address(RVA = "0x4E7CB0", Offset = "0x4E6CB0", VA = "0x1804E7CB0")]
	public EnterCloudCodeUI()
	{
	}
}
