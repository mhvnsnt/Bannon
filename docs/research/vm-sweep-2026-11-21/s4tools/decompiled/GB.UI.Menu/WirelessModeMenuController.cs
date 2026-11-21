using System;
using System.Collections.Generic;
using CS.CorePlatform;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.Events;
using UnityEngine.UI;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x2000731")]
public class WirelessModeMenuController : MenuController
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000732")]
	public class StringEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6002C02")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000733")]
	private struct RoomsAndPlayers
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40024D7")]
		public Button roomButton;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40024D8")]
		public TextMeshProUGUI roomText;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40024D9")]
		public TextMeshProUGUI playersPerRoomText;

		[Cpp2IlInjected.Token(Token = "0x6002C03")]
		[Cpp2IlInjected.Address(RVA = "0x6606A0", Offset = "0x65F6A0", VA = "0x1806606A0")]
		public void Enable(bool enable)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40024D0")]
	[SerializeField]
	private StringEvent _exit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40024D1")]
	[SerializeField]
	private UnityEvent OnReady;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40024D2")]
	[SerializeField]
	private Button _createButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40024D3")]
	[SerializeField]
	private TextMeshProUGUI _searchingText;

	[Cpp2IlInjected.Token(Token = "0x40024D4")]
	private const int ROOM_COUNT = 2;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40024D5")]
	private List<RoomsAndPlayers> _roomsAndPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40024D6")]
	private List<LobbyInformation> lobbyInfo;

	[Cpp2IlInjected.Token(Token = "0x6002BF7")]
	[Cpp2IlInjected.Address(RVA = "0x65F7A0", Offset = "0x65E7A0", VA = "0x18065F7A0")]
	private void FillRoomsAndPlayersList()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BF8")]
	[Cpp2IlInjected.Address(RVA = "0x65FBA0", Offset = "0x65EBA0", VA = "0x18065FBA0")]
	private void UpdateUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BF9")]
	[Cpp2IlInjected.Address(RVA = "0x660080", Offset = "0x65F080", VA = "0x180660080")]
	public void GatherLobbies()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BFA")]
	[Cpp2IlInjected.Address(RVA = "0x660180", Offset = "0x65F180", VA = "0x180660180")]
	public void JoinLobby(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BFB")]
	[Cpp2IlInjected.Address(RVA = "0x6602A0", Offset = "0x65F2A0", VA = "0x1806602A0")]
	public new void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BFC")]
	[Cpp2IlInjected.Address(RVA = "0x6603A0", Offset = "0x65F3A0", VA = "0x1806603A0")]
	private void Enable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BFD")]
	[Cpp2IlInjected.Address(RVA = "0x660440", Offset = "0x65F440", VA = "0x180660440")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BFE")]
	[Cpp2IlInjected.Address(RVA = "0x6604C0", Offset = "0x65F4C0", VA = "0x1806604C0")]
	public void GoToRoot()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BFF")]
	[Cpp2IlInjected.Address(RVA = "0x6604D0", Offset = "0x65F4D0", VA = "0x1806604D0")]
	public new void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C00")]
	[Cpp2IlInjected.Address(RVA = "0x65DC90", Offset = "0x65CC90", VA = "0x18065DC90")]
	public void Close()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C01")]
	[Cpp2IlInjected.Address(RVA = "0x660580", Offset = "0x65F580", VA = "0x180660580")]
	public WirelessModeMenuController()
	{
	}
}
