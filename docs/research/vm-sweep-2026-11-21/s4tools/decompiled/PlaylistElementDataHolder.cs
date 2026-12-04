using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20001A5")]
public class PlaylistElementDataHolder : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20001A6")]
	public delegate void OnPlaylistButtonPressed(PlaylistElementDataHolder elementHolder);

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40006C1")]
	[HideInInspector]
	public string RotationCupName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40006C2")]
	public Text CupTitle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40006C3")]
	public Text[] CupStageElements;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40006C4")]
	public Button button;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40006C5")]
	private OnPlaylistButtonPressed OnButtonPressEvent;

	[Cpp2IlInjected.Token(Token = "0x60008B6")]
	[Cpp2IlInjected.Address(RVA = "0x73B5B0", Offset = "0x73A5B0", VA = "0x18073B5B0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008B7")]
	[Cpp2IlInjected.Address(RVA = "0x73B670", Offset = "0x73A670", VA = "0x18073B670")]
	public void RegisterButtonEvent(OnPlaylistButtonPressed callback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008B8")]
	[Cpp2IlInjected.Address(RVA = "0x73B710", Offset = "0x73A710", VA = "0x18073B710")]
	public void DeRegisterButtonEvent(OnPlaylistButtonPressed callback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008B9")]
	[Cpp2IlInjected.Address(RVA = "0x73B7B0", Offset = "0x73A7B0", VA = "0x18073B7B0")]
	private void OnButtonPress()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008BA")]
	[Cpp2IlInjected.Address(RVA = "0x73B7D0", Offset = "0x73A7D0", VA = "0x18073B7D0")]
	public void EmptyUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008BB")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PlaylistElementDataHolder()
	{
	}
}
