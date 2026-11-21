using System.Runtime.CompilerServices;
using CoreNet;
using CoreNet.Model;
using CoreNet.Threading;
using Costumes;
using Cpp2IlInjected;
using GB.Core.Loading;
using GB.Core.UI;
using GB.Data.Loading;
using GB.Input;
using GB.Menu;
using GB.Platform;
using GB.Platform.UI;
using GB.Setup;
using GB.UI;
using GB.UI.CoinScreen;
using GB.UnityServices.Matchmaking;
using GB.View.UI;
using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

namespace GB.Core;

[Cpp2IlInjected.Token(Token = "0x2000784")]
public class Global : MonoSingleton<Global>, IDeferredActivator
{
	[Cpp2IlInjected.Token(Token = "0x2000785")]
	public delegate void Handler();

	[Cpp2IlInjected.Token(Token = "0x2000786")]
	public delegate void SceneHandler(string name);

	[Cpp2IlInjected.Token(Token = "0x400266A")]
	public static bool StartupSequenceComplete;

	[Cpp2IlInjected.Token(Token = "0x400266B")]
	public static bool Initialised;

	[Cpp2IlInjected.Token(Token = "0x400266C")]
	public static readonly string MENU_SCENE_NAME;

	[Cpp2IlInjected.Token(Token = "0x400266D")]
	public static ushort NetworkMaxPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400266E")]
	private NetModel _Model;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400266F")]
	private UIDirector _UIDirector;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002670")]
	[SerializeField]
	private LocalizationLoader _localizationLoader;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002671")]
	[SerializeField]
	private SceneLoader _sceneLoader;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002672")]
	[SerializeField]
	private ResourceLoader _resourceLoader;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002673")]
	private NetworkManager _UNetManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002674")]
	public GameObject NetworkObjectPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002675")]
	private GameObject NetworkObjRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002676")]
	public Text ServerBetaPanel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002677")]
	public GraphicsManager Graphics;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002678")]
	public UIManager UIManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002679")]
	public BoundUIController BoundUIParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400267A")]
	public CostumePool Costumes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400267B")]
	public UnityThreadHandler ThreadHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x400267C")]
	public EntitlementMenu EntitlementMenuOverlay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400267D")]
	public LoadScreenSystem LevelLoadSystem;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x400267E")]
	public ActorDeathAudio ActorDeathAudioHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x400267F")]
	public CameraTrackingHandler cameraTrackingHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4002680")]
	public CoinScreenHandler CoinScreenHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4002681")]
	public Camera uiCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4002682")]
	public GBUIInputHandler UIinputHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4002683")]
	public PersistantButtonController buttonController;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4002684")]
	public MatchmakingClientMonobehaviour Matchmaking;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4002686")]
	private InputUserDataStorage _inputStorage;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4002687")]
	private GlobalCamera _GlobalCam;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4002688")]
	private PlatformManager _Platform;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4002689")]
	private DebugHandler _Debug;

	[Cpp2IlInjected.Token(Token = "0x17000497")]
	public NetModel Model
	{
		[Cpp2IlInjected.Token(Token = "0x6002DFF")]
		[Cpp2IlInjected.Address(RVA = "0x6886C0", Offset = "0x6876C0", VA = "0x1806886C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000498")]
	public UIDirector UIDirector
	{
		[Cpp2IlInjected.Token(Token = "0x6002E00")]
		[Cpp2IlInjected.Address(RVA = "0x6887D0", Offset = "0x6877D0", VA = "0x1806887D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000499")]
	public LocalizationLoader LocalizationLoader
	{
		[Cpp2IlInjected.Token(Token = "0x6002E01")]
		[Cpp2IlInjected.Address(RVA = "0x6888E0", Offset = "0x6878E0", VA = "0x1806888E0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700049A")]
	public SceneLoader SceneLoader
	{
		[Cpp2IlInjected.Token(Token = "0x6002E02")]
		[Cpp2IlInjected.Address(RVA = "0x6889F0", Offset = "0x6879F0", VA = "0x1806889F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700049B")]
	public ResourceLoader Resources
	{
		[Cpp2IlInjected.Token(Token = "0x6002E03")]
		[Cpp2IlInjected.Address(RVA = "0x688B00", Offset = "0x687B00", VA = "0x180688B00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700049C")]
	public NetworkManager UNetManager
	{
		[Cpp2IlInjected.Token(Token = "0x6002E04")]
		[Cpp2IlInjected.Address(RVA = "0x688C10", Offset = "0x687C10", VA = "0x180688C10")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700049D")]
	public static float TimeSinceStartup
	{
		[Cpp2IlInjected.Token(Token = "0x6002E05")]
		[Cpp2IlInjected.Address(RVA = "0x688D20", Offset = "0x687D20", VA = "0x180688D20")]
		[CompilerGenerated]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6002E06")]
		[Cpp2IlInjected.Address(RVA = "0x688D70", Offset = "0x687D70", VA = "0x180688D70")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700049E")]
	public InputUserDataStorage InputStorage
	{
		[Cpp2IlInjected.Token(Token = "0x6002E07")]
		[Cpp2IlInjected.Address(RVA = "0x688DD0", Offset = "0x687DD0", VA = "0x180688DD0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700049F")]
	public GlobalCamera GlobalCam
	{
		[Cpp2IlInjected.Token(Token = "0x6002E08")]
		[Cpp2IlInjected.Address(RVA = "0x688EF0", Offset = "0x687EF0", VA = "0x180688EF0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004A0")]
	public PlatformManager Platform
	{
		[Cpp2IlInjected.Token(Token = "0x6002E09")]
		[Cpp2IlInjected.Address(RVA = "0x689010", Offset = "0x688010", VA = "0x180689010")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004A1")]
	public DebugHandler Debug
	{
		[Cpp2IlInjected.Token(Token = "0x6002E0A")]
		[Cpp2IlInjected.Address(RVA = "0x6891F0", Offset = "0x6881F0", VA = "0x1806891F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000087")]
	public event Handler OnResetNetworkManager
	{
		[Cpp2IlInjected.Token(Token = "0x6002E0B")]
		[Cpp2IlInjected.Address(RVA = "0x689310", Offset = "0x688310", VA = "0x180689310")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002E0C")]
		[Cpp2IlInjected.Address(RVA = "0x6893B0", Offset = "0x6883B0", VA = "0x1806893B0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000088")]
	public event Handler OnResetScene
	{
		[Cpp2IlInjected.Token(Token = "0x6002E0D")]
		[Cpp2IlInjected.Address(RVA = "0x689450", Offset = "0x688450", VA = "0x180689450")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002E0E")]
		[Cpp2IlInjected.Address(RVA = "0x6894F0", Offset = "0x6884F0", VA = "0x1806894F0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000089")]
	public event SceneHandler OnChangeScene
	{
		[Cpp2IlInjected.Token(Token = "0x6002E0F")]
		[Cpp2IlInjected.Address(RVA = "0x689590", Offset = "0x688590", VA = "0x180689590")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002E10")]
		[Cpp2IlInjected.Address(RVA = "0x689630", Offset = "0x688630", VA = "0x180689630")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002DFE")]
	[Cpp2IlInjected.Address(RVA = "0x688630", Offset = "0x687630", VA = "0x180688630")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E11")]
	[Cpp2IlInjected.Address(RVA = "0x6896D0", Offset = "0x6886D0", VA = "0x1806896D0")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E12")]
	[Cpp2IlInjected.Address(RVA = "0x68A170", Offset = "0x689170", VA = "0x18068A170")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E13")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public void BeginDeferredActivation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E14")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "5")]
	public bool HasFinishedDeferredActivation()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002E15")]
	[Cpp2IlInjected.Address(RVA = "0x68A250", Offset = "0x689250", VA = "0x18068A250")]
	private void SceneManager_activeSceneChanged(Scene arg0, Scene arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E16")]
	[Cpp2IlInjected.Address(RVA = "0x68A400", Offset = "0x689400", VA = "0x18068A400")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E17")]
	[Cpp2IlInjected.Address(RVA = "0x68A4D0", Offset = "0x6894D0", VA = "0x18068A4D0")]
	public void ResetScene()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E18")]
	[Cpp2IlInjected.Address(RVA = "0x68A4F0", Offset = "0x6894F0", VA = "0x18068A4F0")]
	public void ChangeScene(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E19")]
	[Cpp2IlInjected.Address(RVA = "0x68A510", Offset = "0x689510", VA = "0x18068A510")]
	public void SelfDestruct()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E1A")]
	[Cpp2IlInjected.Address(RVA = "0x68AA90", Offset = "0x689A90", VA = "0x18068AA90")]
	private void FlushAllSubEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E1B")]
	[Cpp2IlInjected.Address(RVA = "0x68AC30", Offset = "0x689C30", VA = "0x18068AC30")]
	public Global()
	{
	}
}
