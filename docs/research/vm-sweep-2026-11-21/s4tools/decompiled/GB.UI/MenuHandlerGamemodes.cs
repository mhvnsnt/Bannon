using System.Runtime.InteropServices;
using CS.CorePlatform;
using Coatsink.Platform.Systems.User;
using Coatsink.UnityServices.Matchmaking;
using Cpp2IlInjected;
using GB.Config;
using GB.Gamemodes;
using GB.Platform.Lobby;
using GB.UI.Beasts;
using GB.UI.Lobby;
using GB.UnityServices.Matchmaking;
using TMPro;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.InputSystem;
using UnityEngine.Localization;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006EE")]
public class MenuHandlerGamemodes : Selectable, ISubmitHandler, IEventSystemHandler, IPointerClickHandler
{
	[Cpp2IlInjected.Token(Token = "0x20006EF")]
	public enum MenuType
	{
		[Cpp2IlInjected.Token(Token = "0x4002342")]
		Local,
		[Cpp2IlInjected.Token(Token = "0x4002343")]
		Online,
		[Cpp2IlInjected.Token(Token = "0x4002344")]
		LocalWireless
	}

	[Cpp2IlInjected.Token(Token = "0x20006F0")]
	private class MenuSettings
	{
		[Cpp2IlInjected.Token(Token = "0x4002345")]
		private const string LOCAL_SAVE_FILE = "Local";

		[Cpp2IlInjected.Token(Token = "0x4002346")]
		private const string ONLINE_SAVE_FILE = "Online";

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002347")]
		private string _saveTag;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002348")]
		public GameModeEnum currentGameMode;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
		[Cpp2IlInjected.Token(Token = "0x4002349")]
		public bool privateGame;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400234A")]
		public int currentScoreIndex;

		[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
		[Cpp2IlInjected.Token(Token = "0x400234B")]
		public int currentMapIndex;

		[Cpp2IlInjected.Token(Token = "0x60029EB")]
		[Cpp2IlInjected.Address(RVA = "0x6347C0", Offset = "0x6337C0", VA = "0x1806347C0")]
		internal MenuSettings()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60029EC")]
		[Cpp2IlInjected.Address(RVA = "0x6347D0", Offset = "0x6337D0", VA = "0x1806347D0")]
		internal MenuSettings(MenuType type)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60029ED")]
		[Cpp2IlInjected.Address(RVA = "0x635460", Offset = "0x634460", VA = "0x180635460")]
		public void Load()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60029EE")]
		[Cpp2IlInjected.Address(RVA = "0x6356F0", Offset = "0x6346F0", VA = "0x1806356F0")]
		public void Save(bool sendData = true)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4002328")]
	private MenuSettings activeCache;

	[Cpp2IlInjected.Token(Token = "0x4002329")]
	private static MenuSettings[] settingcaches;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x400232A")]
	public MenuType type;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x400232B")]
	public GameObject ourContentHolder;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x400232C")]
	public TextMeshProUGUI currentGamemodeText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x400232D")]
	public MenuHandlerWins winsSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x400232E")]
	public MenuHandlerMaps mapSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x400232F")]
	public Button inviteButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x4002330")]
	public Button startBtn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x4002331")]
	private Color _startBtnDefaultDisabledColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x4002332")]
	[SerializeField]
	private Selectable _beastSelector;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x4002333")]
	private bool _privateGame;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x4002334")]
	public GameObject loadingIcon;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x4002335")]
	public BeastMenuManager beastMenuManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
	[Cpp2IlInjected.Token(Token = "0x4002336")]
	public StartGameCountdown localCountdown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
	[Cpp2IlInjected.Token(Token = "0x4002337")]
	public LobbyCountdown onlineCountdown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x178")]
	[Cpp2IlInjected.Token(Token = "0x4002338")]
	[SerializeField]
	private GameModeSetupConfiguration tracker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x180")]
	[Cpp2IlInjected.Token(Token = "0x4002339")]
	[SerializeField]
	private GameModeMenuData gameModeMenuData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x188")]
	[Cpp2IlInjected.Token(Token = "0x400233A")]
	private MatchmakingTicketModel lastRequest;

	[Cpp2IlInjected.FieldOffset(Offset = "0x190")]
	[Cpp2IlInjected.Token(Token = "0x400233B")]
	private Coroutine _connectionChecker;

	[Cpp2IlInjected.Token(Token = "0x400233C")]
	private const float PING_PULSE_TIME = 6f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x198")]
	[Cpp2IlInjected.Token(Token = "0x400233D")]
	private bool _showingOnline;

	[Cpp2IlInjected.FieldOffset(Offset = "0x199")]
	[Cpp2IlInjected.Token(Token = "0x400233E")]
	private bool AllowChange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19C")]
	[Cpp2IlInjected.Token(Token = "0x400233F")]
	private GameModeEnum _currentGamemode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A0")]
	[Cpp2IlInjected.Token(Token = "0x4002340")]
	private RotationConfig selectedConfig;

	[Cpp2IlInjected.Token(Token = "0x17000449")]
	public bool TeamForced
	{
		[Cpp2IlInjected.Token(Token = "0x60029B4")]
		[Cpp2IlInjected.Address(RVA = "0x62C350", Offset = "0x62B350", VA = "0x18062C350")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700044A")]
	public bool PrivateGame
	{
		[Cpp2IlInjected.Token(Token = "0x60029B5")]
		[Cpp2IlInjected.Address(RVA = "0x62C370", Offset = "0x62B370", VA = "0x18062C370")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60029B6")]
		[Cpp2IlInjected.Address(RVA = "0x62C380", Offset = "0x62B380", VA = "0x18062C380")]
		protected set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700044B")]
	public GameModeEnum CurrentGamemode
	{
		[Cpp2IlInjected.Token(Token = "0x60029B7")]
		[Cpp2IlInjected.Address(RVA = "0x62C490", Offset = "0x62B490", VA = "0x18062C490")]
		get
		{
			return default(GameModeEnum);
		}
		[Cpp2IlInjected.Token(Token = "0x60029B8")]
		[Cpp2IlInjected.Address(RVA = "0x62C4A0", Offset = "0x62B4A0", VA = "0x18062C4A0")]
		protected set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60029B9")]
	[Cpp2IlInjected.Address(RVA = "0x62C5B0", Offset = "0x62B5B0", VA = "0x18062C5B0")]
	public void SetCurrentGameMode(GameModeEnum value, bool setTeamSize = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029BA")]
	[Cpp2IlInjected.Address(RVA = "0x62C5F0", Offset = "0x62B5F0", VA = "0x18062C5F0", Slot = "4")]
	protected override void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029BB")]
	[Cpp2IlInjected.Address(RVA = "0x62CB30", Offset = "0x62BB30", VA = "0x18062CB30", Slot = "6")]
	protected override void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029BC")]
	[Cpp2IlInjected.Address(RVA = "0x62D1F0", Offset = "0x62C1F0", VA = "0x18062D1F0")]
	private void OnlineBeastSetupTracker_OnTeamChange(OnlinePlayerInfomationCache arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029BD")]
	[Cpp2IlInjected.Address(RVA = "0x62D1F0", Offset = "0x62C1F0", VA = "0x18062D1F0")]
	private void LocalBeastSetupTracker_OnTeamChange(LocalPlayerInfomationCache arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029BE")]
	[Cpp2IlInjected.Address(RVA = "0x62D200", Offset = "0x62C200", VA = "0x18062D200")]
	private void OnlineBeastSetupTracker_OnStateChange(OnlinePlayerInfomationCache arg1, BeastUtils.PlayerState arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029BF")]
	[Cpp2IlInjected.Address(RVA = "0x62D200", Offset = "0x62C200", VA = "0x18062D200")]
	private void LocalBeastSetupTracker_OnStateChange(LocalPlayerInfomationCache arg1, BeastUtils.PlayerState arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029C0")]
	[Cpp2IlInjected.Address(RVA = "0x62D210", Offset = "0x62C210", VA = "0x18062D210")]
	public void CheckPlayerSetup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029C1")]
	[Cpp2IlInjected.Address(RVA = "0x62D670", Offset = "0x62C670", VA = "0x18062D670")]
	private void SetPrivateGame(bool set)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029C2")]
	[Cpp2IlInjected.Address(RVA = "0x62DA00", Offset = "0x62CA00", VA = "0x18062DA00")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029C3")]
	[Cpp2IlInjected.Address(RVA = "0x62DA70", Offset = "0x62CA70", VA = "0x18062DA70")]
	private void UpdateOnline()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029C4")]
	[Cpp2IlInjected.Address(RVA = "0x62DDD0", Offset = "0x62CDD0", VA = "0x18062DDD0", Slot = "8")]
	protected override void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029C5")]
	[Cpp2IlInjected.Address(RVA = "0x62E2B0", Offset = "0x62D2B0", VA = "0x18062E2B0")]
	private void OnAllowanceChanged(BaseUserInfo arg1, int arg2, bool arg3, OnlineID arg4)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029C6")]
	[Cpp2IlInjected.Address(RVA = "0x62E3D0", Offset = "0x62D3D0", VA = "0x18062E3D0", Slot = "5")]
	protected override void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029C7")]
	[Cpp2IlInjected.Address(RVA = "0x62E680", Offset = "0x62D680", VA = "0x18062E680")]
	private void RefreshUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029C8")]
	[Cpp2IlInjected.Address(RVA = "0x62E860", Offset = "0x62D860", VA = "0x18062E860")]
	private void RefreshOnlineContextButtons()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029C9")]
	[Cpp2IlInjected.Address(RVA = "0x62EA30", Offset = "0x62DA30", VA = "0x18062EA30")]
	private void PlatformEvents_OnMainUserStateEvent(bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029CA")]
	[Cpp2IlInjected.Address(RVA = "0x62EB40", Offset = "0x62DB40", VA = "0x18062EB40")]
	private void OnControllerDisconnected([In] InputDevice device, int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029CB")]
	[Cpp2IlInjected.Address(RVA = "0x62EBB0", Offset = "0x62DBB0", VA = "0x18062EBB0", Slot = "7")]
	protected override void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029CC")]
	[Cpp2IlInjected.Address(RVA = "0x62EFA0", Offset = "0x62DFA0", VA = "0x18062EFA0", Slot = "31")]
	public override void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029CD")]
	[Cpp2IlInjected.Address(RVA = "0x62F200", Offset = "0x62E200", VA = "0x18062F200")]
	public void ChangeValue(bool forward)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029CE")]
	[Cpp2IlInjected.Address(RVA = "0x62F210", Offset = "0x62E210", VA = "0x18062F210")]
	public void ChangeValue(bool forward, GameModeEnum current)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029CF")]
	[Cpp2IlInjected.Address(RVA = "0x62F620", Offset = "0x62E620", VA = "0x18062F620")]
	public void SetTeamSize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029D0")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void OnPlayerJoined(BaseUserInfo info, int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029D1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void OnPlayerLeft(BaseUserInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029D2")]
	[Cpp2IlInjected.Address(RVA = "0x62F7E0", Offset = "0x62E7E0", VA = "0x18062F7E0")]
	public void OnUnReady()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029D3")]
	[Cpp2IlInjected.Address(RVA = "0x62F820", Offset = "0x62E820", VA = "0x18062F820")]
	public void OnReady()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029D4")]
	[Cpp2IlInjected.Address(RVA = "0x62FA40", Offset = "0x62EA40", VA = "0x18062FA40")]
	private void GenerateUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029D5")]
	[Cpp2IlInjected.Address(RVA = "0x630600", Offset = "0x62F600", VA = "0x180630600")]
	private LocalizedString GetWinSetupString(GameModeEnum type)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60029D6")]
	[Cpp2IlInjected.Address(RVA = "0x630780", Offset = "0x62F780", VA = "0x180630780")]
	private void SetCachedData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029D7")]
	[Cpp2IlInjected.Address(RVA = "0x630960", Offset = "0x62F960", VA = "0x180630960")]
	private void SaveCachedData(bool sendData = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029D8")]
	[Cpp2IlInjected.Address(RVA = "0x630A60", Offset = "0x62FA60", VA = "0x180630A60")]
	private void PopulateVisibleButtons(bool matchmakingActive = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029D9")]
	[Cpp2IlInjected.Address(RVA = "0x631480", Offset = "0x630480", VA = "0x180631480")]
	public void OnCountDownStart()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029DA")]
	[Cpp2IlInjected.Address(RVA = "0x631540", Offset = "0x630540", VA = "0x180631540")]
	public void OnCountdownTerminated()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029DB")]
	[Cpp2IlInjected.Address(RVA = "0x631600", Offset = "0x630600", VA = "0x180631600")]
	public void OnCountdownComplete()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029DC")]
	[Cpp2IlInjected.Address(RVA = "0x633180", Offset = "0x632180", VA = "0x180633180")]
	private void OnMatchmakingComplete(MatchmakingResult matchmakingResult)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029DD")]
	[Cpp2IlInjected.Address(RVA = "0x6332F0", Offset = "0x6322F0", VA = "0x1806332F0")]
	public void OnStartGame()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029DE")]
	[Cpp2IlInjected.Address(RVA = "0x633460", Offset = "0x632460", VA = "0x180633460")]
	private void StartGameLogic()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029DF")]
	[Cpp2IlInjected.Address(RVA = "0x633820", Offset = "0x632820", VA = "0x180633820")]
	private void ValidateMatchmakingRequest([Out] string error)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029E0")]
	[Cpp2IlInjected.Address(RVA = "0x633A40", Offset = "0x632A40", VA = "0x180633A40")]
	public void CancelMatchmaking()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029E1")]
	[Cpp2IlInjected.Address(RVA = "0x633D60", Offset = "0x632D60", VA = "0x180633D60")]
	private void OnDisconnectUIOverride(string reason)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029E2")]
	[Cpp2IlInjected.Address(RVA = "0x633DE0", Offset = "0x632DE0", VA = "0x180633DE0")]
	private void SetupLoadScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029E3")]
	[Cpp2IlInjected.Address(RVA = "0x633FB0", Offset = "0x632FB0", VA = "0x180633FB0")]
	private void SetConfigOnGameManager()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029E4")]
	[Cpp2IlInjected.Address(RVA = "0x634010", Offset = "0x633010", VA = "0x180634010")]
	private void SetupNetMemberContext()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029E5")]
	[Cpp2IlInjected.Address(RVA = "0x6342C0", Offset = "0x6332C0", VA = "0x1806342C0")]
	private void OnMatchmakingStateChanged(MatchmakingState matchmakingState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029E6")]
	[Cpp2IlInjected.Address(RVA = "0x634510", Offset = "0x633510", VA = "0x180634510", Slot = "34")]
	public override void OnPointerEnter(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029E7")]
	[Cpp2IlInjected.Address(RVA = "0x634550", Offset = "0x633550", VA = "0x180634550", Slot = "39")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029E8")]
	[Cpp2IlInjected.Address(RVA = "0x634570", Offset = "0x633570", VA = "0x180634570", Slot = "40")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029E9")]
	[Cpp2IlInjected.Address(RVA = "0x6345D0", Offset = "0x6335D0", VA = "0x1806345D0")]
	public MenuHandlerGamemodes()
	{
	}
}
