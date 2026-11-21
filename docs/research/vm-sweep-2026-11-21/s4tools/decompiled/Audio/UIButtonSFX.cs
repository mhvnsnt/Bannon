using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace Audio;

[Cpp2IlInjected.Token(Token = "0x200037D")]
public class UIButtonSFX : MonoBehaviour, ISelectHandler, IEventSystemHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400143F")]
	public bool PlayOnHighlight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x4001440")]
	public bool PlayOnClick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001441")]
	public AudioMixerController.MixerGroup mixerGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001442")]
	private Button button;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001443")]
	public AudioClip OverrideHightlightSFX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001444")]
	public AudioClip OverrideClickSFX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001445")]
	private float timer;

	[Cpp2IlInjected.Token(Token = "0x4001446")]
	private const float kEnableTimeout = 0.5f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001447")]
	private bool audioEnabled;

	[Cpp2IlInjected.Token(Token = "0x6001287")]
	[Cpp2IlInjected.Address(RVA = "0x47E510", Offset = "0x47D510", VA = "0x18047E510")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001288")]
	[Cpp2IlInjected.Address(RVA = "0x47E6A0", Offset = "0x47D6A0", VA = "0x18047E6A0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001289")]
	[Cpp2IlInjected.Address(RVA = "0x47E6B0", Offset = "0x47D6B0", VA = "0x18047E6B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600128A")]
	[Cpp2IlInjected.Address(RVA = "0x47E730", Offset = "0x47D730", VA = "0x18047E730", Slot = "4")]
	public void OnSelect(BaseEventData data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600128B")]
	[Cpp2IlInjected.Address(RVA = "0x47EB00", Offset = "0x47DB00", VA = "0x18047EB00")]
	private void OnButtonClick()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600128C")]
	[Cpp2IlInjected.Address(RVA = "0x47EE80", Offset = "0x47DE80", VA = "0x18047EE80")]
	public UIButtonSFX()
	{
	}
}
