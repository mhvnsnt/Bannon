using System;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using Coatsink.UnityServices.Matchmaking;
using Cpp2IlInjected;
using GB.UI;
using GB.UI.Lobby;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20001A7")]
public class PlaylistMenuHandler : Selectable
{
	[Cpp2IlInjected.Token(Token = "0x20001A8")]
	public enum MenuType
	{
		[Cpp2IlInjected.Token(Token = "0x40006D8")]
		Local,
		[Cpp2IlInjected.Token(Token = "0x40006D9")]
		Online
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x40006C6")]
	public MenuType type;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x40006C7")]
	public Text cupTypeValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x40006C8")]
	public BoolOptionHandler privateGame;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x40006C9")]
	public Transform playlistContainer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x40006CA")]
	public StartGameCountdown localCountdown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x40006CB")]
	public LobbyCountdown onlineCountdown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x40006CC")]
	private PlaylistMenuConfig menuConfig;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x40006CD")]
	private string playlistElementPath;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x40006CE")]
	private List<PlaylistElementDataHolder> activePlaylistElements;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x40006CF")]
	private int activeMenuConfigIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x144")]
	[Cpp2IlInjected.Token(Token = "0x40006D0")]
	private float sizeIncreasePercentOnSelect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x40006D1")]
	private float sizeIncreaseWobbleOnSelect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14C")]
	[Cpp2IlInjected.Token(Token = "0x40006D2")]
	private float sizeIncreaseWobbleSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x40006D3")]
	private Vector3 cachedStartingScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x40006D4")]
	private Transform cachedTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
	[Cpp2IlInjected.Token(Token = "0x40006D5")]
	private PlaylistElementDataHolder selectedPlaylist;

	[Cpp2IlInjected.Token(Token = "0x14000013")]
	public static event Action OnPlaylistsPopulated
	{
		[Cpp2IlInjected.Token(Token = "0x60008C0")]
		[Cpp2IlInjected.Address(RVA = "0x73B880", Offset = "0x73A880", VA = "0x18073B880")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60008C1")]
		[Cpp2IlInjected.Address(RVA = "0x73B930", Offset = "0x73A930", VA = "0x18073B930")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60008C2")]
	[Cpp2IlInjected.Address(RVA = "0x73B9E0", Offset = "0x73A9E0", VA = "0x18073B9E0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008C3")]
	[Cpp2IlInjected.Address(RVA = "0x73BA20", Offset = "0x73AA20", VA = "0x18073BA20", Slot = "6")]
	protected override void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008C4")]
	[Cpp2IlInjected.Address(RVA = "0x73BD80", Offset = "0x73AD80", VA = "0x18073BD80")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008C5")]
	[Cpp2IlInjected.Address(RVA = "0x73BFE0", Offset = "0x73AFE0", VA = "0x18073BFE0", Slot = "8")]
	protected override void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008C6")]
	[Cpp2IlInjected.Address(RVA = "0x73C3C0", Offset = "0x73B3C0", VA = "0x18073C3C0", Slot = "31")]
	public override void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008C7")]
	[Cpp2IlInjected.Address(RVA = "0x73C620", Offset = "0x73B620", VA = "0x18073C620")]
	private void GenerateUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008C8")]
	[Cpp2IlInjected.Address(RVA = "0x73D310", Offset = "0x73C310", VA = "0x18073D310")]
	public void OnCountdownComplete()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008C9")]
	[Cpp2IlInjected.Address(RVA = "0x73D5F0", Offset = "0x73C5F0", VA = "0x18073D5F0")]
	private void OnPlaylistChoosen(PlaylistElementDataHolder dataHolder)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008CA")]
	[Cpp2IlInjected.Address(RVA = "0x73D6C0", Offset = "0x73C6C0", VA = "0x18073D6C0")]
	private void SetupLoadScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008CB")]
	[Cpp2IlInjected.Address(RVA = "0x73D800", Offset = "0x73C800", VA = "0x18073D800")]
	private void SetConfigOnGameManager()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008CC")]
	[Cpp2IlInjected.Address(RVA = "0x73D870", Offset = "0x73C870", VA = "0x18073D870")]
	private void SetupNetMemberContext()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008CD")]
	[Cpp2IlInjected.Address(RVA = "0x73DB20", Offset = "0x73CB20", VA = "0x18073DB20")]
	private void OnMatchmakingStateChanged(MatchmakingState matchmakingState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008CE")]
	[Cpp2IlInjected.Address(RVA = "0x73DCF0", Offset = "0x73CCF0", VA = "0x18073DCF0")]
	public PlaylistMenuHandler()
	{
	}
}
