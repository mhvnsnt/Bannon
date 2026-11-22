using System;
using CS.CorePlatform;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.Events;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x200072C")]
public class OnlineMenuController : MenuController
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200072D")]
	public class StringEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6002BDF")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40024BE")]
	[SerializeField]
	private StringEvent _exit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40024BF")]
	[SerializeField]
	private BaseMenuScreen defaultClientScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40024C0")]
	[SerializeField]
	private BaseMenuScreen defaultHostScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40024C1")]
	[SerializeField]
	private BaseMenuScreen[] _hostScreens;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40024C2")]
	[SerializeField]
	private BaseMenuScreen[] _clientScreens;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40024C3")]
	[SerializeField]
	private TMP_Text joinCodeDisplayText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40024C4")]
	public string JoinCodeInput;

	[Cpp2IlInjected.Token(Token = "0x6002BCD")]
	[Cpp2IlInjected.Address(RVA = "0x65C7C0", Offset = "0x65B7C0", VA = "0x18065C7C0")]
	public void CreateLobby()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BCE")]
	[Cpp2IlInjected.Address(RVA = "0x65C900", Offset = "0x65B900", VA = "0x18065C900")]
	private void CreateLobbyInternal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BCF")]
	[Cpp2IlInjected.Address(RVA = "0x65CB90", Offset = "0x65BB90", VA = "0x18065CB90")]
	public void JoinLobbyViaCode()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BD0")]
	[Cpp2IlInjected.Address(RVA = "0x65CC90", Offset = "0x65BC90", VA = "0x18065CC90")]
	private void JoinLobbyViaCodeInternal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BD1")]
	[Cpp2IlInjected.Address(RVA = "0x65CEE0", Offset = "0x65BEE0", VA = "0x18065CEE0")]
	public void OnJoinCodeInputChanged(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BD2")]
	[Cpp2IlInjected.Address(RVA = "0x65CF60", Offset = "0x65BF60", VA = "0x18065CF60")]
	private void UpdateLobbyCodeText()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BD3")]
	[Cpp2IlInjected.Address(RVA = "0x65D190", Offset = "0x65C190", VA = "0x18065D190")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BD4")]
	[Cpp2IlInjected.Address(RVA = "0x65D2A0", Offset = "0x65C2A0", VA = "0x18065D2A0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BD5")]
	[Cpp2IlInjected.Address(RVA = "0x65D3A0", Offset = "0x65C3A0", VA = "0x18065D3A0")]
	private void LobbyNewHost(BaseUserInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BD6")]
	[Cpp2IlInjected.Address(RVA = "0x65D3D0", Offset = "0x65C3D0", VA = "0x18065D3D0")]
	private bool ScreenAllowedCheck(BaseMenuScreen check)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002BD7")]
	[Cpp2IlInjected.Address(RVA = "0x65D700", Offset = "0x65C700", VA = "0x18065D700")]
	public new void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BD8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BD9")]
	[Cpp2IlInjected.Address(RVA = "0x65D810", Offset = "0x65C810", VA = "0x18065D810")]
	public void GoToRoot()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BDA")]
	[Cpp2IlInjected.Address(RVA = "0x65D8D0", Offset = "0x65C8D0", VA = "0x18065D8D0")]
	public new void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BDB")]
	[Cpp2IlInjected.Address(RVA = "0x65D960", Offset = "0x65C960", VA = "0x18065D960")]
	public new void PushScreen(BaseMenuScreen screen)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BDC")]
	[Cpp2IlInjected.Address(RVA = "0x65DB90", Offset = "0x65CB90", VA = "0x18065DB90")]
	public new void PopScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BDD")]
	[Cpp2IlInjected.Address(RVA = "0x65DC90", Offset = "0x65CC90", VA = "0x18065DC90")]
	public void Close()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BDE")]
	[Cpp2IlInjected.Address(RVA = "0x65DCC0", Offset = "0x65CCC0", VA = "0x18065DCC0")]
	public OnlineMenuController()
	{
	}
}
