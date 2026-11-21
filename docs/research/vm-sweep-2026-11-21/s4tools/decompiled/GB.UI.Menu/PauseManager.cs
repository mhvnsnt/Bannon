using System;
using System.Runtime.CompilerServices;
using CoreNet.Messaging.Messages;
using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Game;
using TMPro;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x200071B")]
public class PauseManager : MenuController
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002427")]
	public GameObject pauseGO;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002428")]
	public GameObject restartButton;

	[Cpp2IlInjected.Token(Token = "0x4002429")]
	private static PauseManager instance;

	[Cpp2IlInjected.Token(Token = "0x400242B")]
	public static GameManagerNew gameManager;

	[Cpp2IlInjected.Token(Token = "0x400242C")]
	public static bool paused;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400242D")]
	private bool disablePause;

	[Cpp2IlInjected.FieldOffset(Offset = "0x59")]
	[Cpp2IlInjected.Token(Token = "0x400242E")]
	private bool blockPause;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400242F")]
	private NetBoolMessage NetPauseState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002430")]
	private float timescaleChangeTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4002431")]
	private float togglePauseTimeout;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002432")]
	private float toggleTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4002433")]
	private string uiCameraResource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4002434")]
	private GameObject uiCamera;

	[Cpp2IlInjected.Token(Token = "0x4002435")]
	private static float DEFAULT_PAUSE_BLUR_TIME;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4002436")]
	[SerializeField]
	protected BaseMenuScreen SysMessageScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4002437")]
	[SerializeField]
	protected TextMeshProUGUI SysMessageText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4002438")]
	public bool isShowingSystemMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x4002439")]
	[SerializeField]
	private float _uiVRForwardMultiplier;

	[Cpp2IlInjected.Token(Token = "0x1700046B")]
	public static PauseManager Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6002B3E")]
		[Cpp2IlInjected.Address(RVA = "0x64F260", Offset = "0x64E260", VA = "0x18064F260")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700046C")]
	public bool IsPaused
	{
		[Cpp2IlInjected.Token(Token = "0x6002B41")]
		[Cpp2IlInjected.Address(RVA = "0x64F490", Offset = "0x64E490", VA = "0x18064F490")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700046D")]
	public bool PauseAllowed
	{
		[Cpp2IlInjected.Token(Token = "0x6002B42")]
		[Cpp2IlInjected.Address(RVA = "0x64F4E0", Offset = "0x64E4E0", VA = "0x18064F4E0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000086")]
	public static event Action OnPauseToggled
	{
		[Cpp2IlInjected.Token(Token = "0x6002B3F")]
		[Cpp2IlInjected.Address(RVA = "0x64F2B0", Offset = "0x64E2B0", VA = "0x18064F2B0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002B40")]
		[Cpp2IlInjected.Address(RVA = "0x64F3A0", Offset = "0x64E3A0", VA = "0x18064F3A0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002B3D")]
	[Cpp2IlInjected.Address(RVA = "0x64F1D0", Offset = "0x64E1D0", VA = "0x18064F1D0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B43")]
	[Cpp2IlInjected.Address(RVA = "0x64F550", Offset = "0x64E550", VA = "0x18064F550")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B44")]
	[Cpp2IlInjected.Address(RVA = "0x64F6F0", Offset = "0x64E6F0", VA = "0x18064F6F0")]
	public new void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B45")]
	[Cpp2IlInjected.Address(RVA = "0x64FD70", Offset = "0x64ED70", VA = "0x18064FD70")]
	private void OnGameManagerCreated()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B46")]
	[Cpp2IlInjected.Address(RVA = "0x64FE00", Offset = "0x64EE00", VA = "0x18064FE00")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B47")]
	[Cpp2IlInjected.Address(RVA = "0x650180", Offset = "0x64F180", VA = "0x180650180")]
	private void OnNetworkStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B48")]
	[Cpp2IlInjected.Address(RVA = "0x650280", Offset = "0x64F280", VA = "0x180650280")]
	private void RegisterForMessages()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B49")]
	[Cpp2IlInjected.Address(RVA = "0x650380", Offset = "0x64F380", VA = "0x180650380")]
	private void RegisterWithModel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B4A")]
	[Cpp2IlInjected.Address(RVA = "0x6505A0", Offset = "0x64F5A0", VA = "0x1806505A0")]
	private void OnStateChange(NetInt currentState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B4B")]
	[Cpp2IlInjected.Address(RVA = "0x6506B0", Offset = "0x64F6B0", VA = "0x1806506B0")]
	private void EnsureNoPause()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B4C")]
	[Cpp2IlInjected.Address(RVA = "0x6506B0", Offset = "0x64F6B0", VA = "0x1806506B0")]
	private void OnPauseblockerStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B4D")]
	[Cpp2IlInjected.Address(RVA = "0x650790", Offset = "0x64F790", VA = "0x180650790")]
	private void OnPauseblockerEnded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B4E")]
	[Cpp2IlInjected.Address(RVA = "0x6507A0", Offset = "0x64F7A0", VA = "0x1806507A0")]
	private new void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B4F")]
	[Cpp2IlInjected.Address(RVA = "0x650950", Offset = "0x64F950", VA = "0x180650950")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B50")]
	[Cpp2IlInjected.Address(RVA = "0x6509F0", Offset = "0x64F9F0", VA = "0x1806509F0")]
	public void MatchAnchorLocation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B51")]
	[Cpp2IlInjected.Address(RVA = "0x650F60", Offset = "0x64FF60", VA = "0x180650F60")]
	private void SceneManager_sceneLoaded(Scene arg0, LoadSceneMode arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B52")]
	[Cpp2IlInjected.Address(RVA = "0x650F90", Offset = "0x64FF90", VA = "0x180650F90")]
	private void CheckPauseValidInCurrentScene()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B53")]
	[Cpp2IlInjected.Address(RVA = "0x6510C0", Offset = "0x6500C0", VA = "0x1806510C0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B54")]
	[Cpp2IlInjected.Address(RVA = "0x651920", Offset = "0x650920", VA = "0x180651920")]
	public void SetPaused(bool active)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B55")]
	[Cpp2IlInjected.Address(RVA = "0x651960", Offset = "0x650960", VA = "0x180651960")]
	private void InternalSetPause(bool setTo)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B56")]
	[Cpp2IlInjected.Address(RVA = "0x651A50", Offset = "0x650A50", VA = "0x180651A50")]
	private void PauseWasToggled()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B57")]
	[Cpp2IlInjected.Address(RVA = "0x652230", Offset = "0x651230", VA = "0x180652230")]
	public void ResetPause()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B58")]
	[Cpp2IlInjected.Address(RVA = "0x652590", Offset = "0x651590", VA = "0x180652590")]
	public void ShowMessage(string key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B59")]
	[Cpp2IlInjected.Address(RVA = "0x6526E0", Offset = "0x6516E0", VA = "0x1806526E0")]
	public void CompleteQuitGame()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B5A")]
	[Cpp2IlInjected.Address(RVA = "0x652750", Offset = "0x651750", VA = "0x180652750")]
	public void OnReturnToMenu()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B5B")]
	[Cpp2IlInjected.Address(RVA = "0x6528F0", Offset = "0x6518F0", VA = "0x1806528F0")]
	public void OnRestartRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B5C")]
	[Cpp2IlInjected.Address(RVA = "0x652A00", Offset = "0x651A00", VA = "0x180652A00")]
	public PauseManager()
	{
	}
}
