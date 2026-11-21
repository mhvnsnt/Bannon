using System.Collections.Generic;
using Costumes;
using Cpp2IlInjected;
using Femur;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x2000040")]
public class UserSelectableVoice : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000041")]
	public delegate void Callback();

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40000ED")]
	public CostumeCustomization CostumeCustomizationRefrence;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40000EE")]
	public RectTransform Items;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40000EF")]
	public RectTransform SelectableVoicePanel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40000F0")]
	public Button Back;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40000F1")]
	public Button VoiceButtonPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40000F2")]
	public MoveSelectedButtonTo MoveSelectedButtonTo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40000F3")]
	public Actor.Voice DefaultVoice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40000F4")]
	public Actor.Voice[] AllowedVoices;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40000F5")]
	public VoicePack[] voicePack;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40000F6")]
	public AudioSource AudioSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40000F7")]
	private Callback _callback;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40000F8")]
	private Button _lastActiveButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40000F9")]
	private string _originalVoice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40000FA")]
	private List<Button> _voiceButtons;

	[Cpp2IlInjected.Token(Token = "0x6000149")]
	[Cpp2IlInjected.Address(RVA = "0x3D04F0", Offset = "0x3CF4F0", VA = "0x1803D04F0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600014A")]
	[Cpp2IlInjected.Address(RVA = "0x3D0500", Offset = "0x3CF500", VA = "0x1803D0500")]
	public void SetupUserColorButtons()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600014B")]
	[Cpp2IlInjected.Address(RVA = "0x3D0990", Offset = "0x3CF990", VA = "0x1803D0990")]
	private void CreateVoiceButton(string voiceName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600014C")]
	[Cpp2IlInjected.Address(RVA = "0x3D11A0", Offset = "0x3D01A0", VA = "0x1803D11A0")]
	public void ActivateUserVoiceSelection(Callback callback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600014D")]
	[Cpp2IlInjected.Address(RVA = "0x3D1650", Offset = "0x3D0650", VA = "0x1803D1650")]
	public void OnSelect(string voice)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600014E")]
	[Cpp2IlInjected.Address(RVA = "0x3D1A60", Offset = "0x3D0A60", VA = "0x1803D1A60")]
	public void OnSubmit(string voice)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600014F")]
	[Cpp2IlInjected.Address(RVA = "0x3D1B90", Offset = "0x3D0B90", VA = "0x1803D1B90")]
	public void OnCancel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000150")]
	[Cpp2IlInjected.Address(RVA = "0x3D1D20", Offset = "0x3D0D20", VA = "0x1803D1D20")]
	public void OnExit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000151")]
	[Cpp2IlInjected.Address(RVA = "0x3D1E50", Offset = "0x3D0E50", VA = "0x1803D1E50")]
	public UserSelectableVoice()
	{
	}
}
