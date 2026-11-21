using System;
using System.Collections.Generic;
using CS.CorePlatform;
using Cpp2IlInjected;
using GB.Platform.Lobby.Messages;
using UnityEngine;
using UnityEngine.Events;
using UnityEngine.UI;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x200072F")]
public class WirelessMenuController : MenuController
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000730")]
	public class StringEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6002BF6")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40024C6")]
	[SerializeField]
	private StringEvent _exit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40024C7")]
	[SerializeField]
	private BaseMenuScreen defaultClientScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40024C8")]
	[SerializeField]
	private BaseMenuScreen defaultHostScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40024C9")]
	[SerializeField]
	private BaseMenuScreen[] _hostScreens;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40024CA")]
	[SerializeField]
	private BaseMenuScreen[] _clientScreens;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40024CB")]
	[SerializeField]
	private Button _startButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40024CC")]
	private List<LobbyInformation> lobbyInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40024CD")]
	private List<BaseUserInfo> _usersReady;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40024CE")]
	private float _nextUpdateTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x40024CF")]
	private float _nextUpdateDelta;

	[Cpp2IlInjected.Token(Token = "0x6002BE5")]
	[Cpp2IlInjected.Address(RVA = "0x65E050", Offset = "0x65D050", VA = "0x18065E050")]
	public void CreateLobby()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BE6")]
	[Cpp2IlInjected.Address(RVA = "0x65E1C0", Offset = "0x65D1C0", VA = "0x18065E1C0")]
	public void JoinLobby(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BE7")]
	[Cpp2IlInjected.Address(RVA = "0x65E2E0", Offset = "0x65D2E0", VA = "0x18065E2E0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BE8")]
	[Cpp2IlInjected.Address(RVA = "0x65E430", Offset = "0x65D430", VA = "0x18065E430")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BE9")]
	[Cpp2IlInjected.Address(RVA = "0x65E580", Offset = "0x65D580", VA = "0x18065E580")]
	private void LobbyNewHost(BaseUserInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BEA")]
	[Cpp2IlInjected.Address(RVA = "0x65E5B0", Offset = "0x65D5B0", VA = "0x18065E5B0")]
	private void OnPlayerLeft(BaseUserInfo user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BEB")]
	[Cpp2IlInjected.Address(RVA = "0x65E6D0", Offset = "0x65D6D0", VA = "0x18065E6D0")]
	private void ReadyToJoin(BaseUserInfo arg1, ClientReadyToJoinMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BEC")]
	[Cpp2IlInjected.Address(RVA = "0x65EB80", Offset = "0x65DB80", VA = "0x18065EB80")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BED")]
	[Cpp2IlInjected.Address(RVA = "0x65ED40", Offset = "0x65DD40", VA = "0x18065ED40")]
	private bool ScreenAllowedCheck(BaseMenuScreen check)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002BEE")]
	[Cpp2IlInjected.Address(RVA = "0x65F070", Offset = "0x65E070", VA = "0x18065F070")]
	public new void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BEF")]
	[Cpp2IlInjected.Address(RVA = "0x65F170", Offset = "0x65E170", VA = "0x18065F170")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BF0")]
	[Cpp2IlInjected.Address(RVA = "0x65F1E0", Offset = "0x65E1E0", VA = "0x18065F1E0")]
	public void GoToRoot()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BF1")]
	[Cpp2IlInjected.Address(RVA = "0x65F2A0", Offset = "0x65E2A0", VA = "0x18065F2A0")]
	public new void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BF2")]
	[Cpp2IlInjected.Address(RVA = "0x65F330", Offset = "0x65E330", VA = "0x18065F330")]
	public new void PushScreen(BaseMenuScreen screen)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BF3")]
	[Cpp2IlInjected.Address(RVA = "0x65F560", Offset = "0x65E560", VA = "0x18065F560")]
	public new void PopScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BF4")]
	[Cpp2IlInjected.Address(RVA = "0x65F660", Offset = "0x65E660", VA = "0x18065F660")]
	public void Close()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BF5")]
	[Cpp2IlInjected.Address(RVA = "0x65F6E0", Offset = "0x65E6E0", VA = "0x18065F6E0")]
	public WirelessMenuController()
	{
	}
}
