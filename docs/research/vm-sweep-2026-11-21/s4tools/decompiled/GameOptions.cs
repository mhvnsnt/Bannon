using Cpp2IlInjected;
using GB.Core.UI;
using TMPro;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200014F")]
public class GameOptions : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000556")]
	public TextMeshProUGUI SpectatingLabelEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000557")]
	public string[] _cachedTextSetting;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000558")]
	public TextMeshProUGUI voipUISettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000559")]
	private UIManager _uiManager;

	[Cpp2IlInjected.Token(Token = "0x6000702")]
	[Cpp2IlInjected.Address(RVA = "0x6B8350", Offset = "0x6B7350", VA = "0x1806B8350")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000703")]
	[Cpp2IlInjected.Address(RVA = "0x6B84F0", Offset = "0x6B74F0", VA = "0x1806B84F0")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000704")]
	[Cpp2IlInjected.Address(RVA = "0x6B8500", Offset = "0x6B7500", VA = "0x1806B8500")]
	private void LoadUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000705")]
	[Cpp2IlInjected.Address(RVA = "0x6B85D0", Offset = "0x6B75D0", VA = "0x1806B85D0")]
	public void SpectatingUIToggle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000706")]
	[Cpp2IlInjected.Address(RVA = "0x6B86B0", Offset = "0x6B76B0", VA = "0x1806B86B0")]
	public void VoipUIToggle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000707")]
	[Cpp2IlInjected.Address(RVA = "0x6B8790", Offset = "0x6B7790", VA = "0x1806B8790")]
	public void Cancel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000708")]
	[Cpp2IlInjected.Address(RVA = "0x6B87B0", Offset = "0x6B77B0", VA = "0x1806B87B0")]
	public void Save()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000709")]
	[Cpp2IlInjected.Address(RVA = "0x6B8790", Offset = "0x6B7790", VA = "0x1806B8790")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600070A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GameOptions()
	{
	}
}
