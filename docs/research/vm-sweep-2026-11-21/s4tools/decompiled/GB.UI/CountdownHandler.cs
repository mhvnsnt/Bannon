using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.Localization.Components;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006E5")]
public class CountdownHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40022F4")]
	[SerializeField]
	private StartGameCountdown _countdownManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40022F5")]
	[SerializeField]
	private GameObject _countdownObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40022F6")]
	[SerializeField]
	private LocalizeStringEvent _countdownText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40022F7")]
	public bool playCountdownAudio;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40022F8")]
	private int lastVal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40022F9")]
	private TextMeshProUGUI _countdownTextMesh;

	[Cpp2IlInjected.Token(Token = "0x600296B")]
	[Cpp2IlInjected.Address(RVA = "0x626D00", Offset = "0x625D00", VA = "0x180626D00")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600296C")]
	[Cpp2IlInjected.Address(RVA = "0x627150", Offset = "0x626150", VA = "0x180627150")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600296D")]
	[Cpp2IlInjected.Address(RVA = "0x6273F0", Offset = "0x6263F0", VA = "0x1806273F0")]
	private void TimerChanged(float obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600296E")]
	[Cpp2IlInjected.Address(RVA = "0x6276D0", Offset = "0x6266D0", VA = "0x1806276D0")]
	private void TimerActive(bool obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600296F")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CountdownHandler()
	{
	}
}
