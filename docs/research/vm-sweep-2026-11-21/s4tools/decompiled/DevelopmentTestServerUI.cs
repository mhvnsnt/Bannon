using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Gamemodes;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x2000182")]
public class DevelopmentTestServerUI : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000183")]
	public class DevelopmentTestServerConfig
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400063C")]
		public int currentMap;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x400063D")]
		public GameModeEnum currentGamemode;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400063E")]
		public int serverPort;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
		[Cpp2IlInjected.Token(Token = "0x400063F")]
		public int playerCount;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000640")]
		public int connectPort;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4000641")]
		public string connectIP;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4000642")]
		public DevelopmentTestServer.DevelopmentTestServerSimulateNetworkConfig simulateNetworkConfig;

		[Cpp2IlInjected.Token(Token = "0x600082D")]
		[Cpp2IlInjected.Address(RVA = "0x72F380", Offset = "0x72E380", VA = "0x18072F380")]
		public DevelopmentTestServerConfig()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x400062A")]
	private static string PLAYER_PREF_CONFIG_ID;

	[Cpp2IlInjected.Token(Token = "0x400062B")]
	public static DevelopmentTestServerUI Instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400062C")]
	public TMP_Dropdown mapDropdown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400062D")]
	public TMP_Dropdown gamemodeDropdown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400062E")]
	public Slider playerCountSlider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400062F")]
	public TMP_InputField playerCountInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000630")]
	public TMP_InputField serverPortInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000631")]
	public TMP_InputField connectIPInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000632")]
	public TMP_InputField connectPortInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000633")]
	public Toggle useNetworkSimToggle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000634")]
	public Slider networkLatencySlider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000635")]
	public TMP_InputField networkLatencyInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000636")]
	public Slider networkLossSlider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000637")]
	public TMP_InputField networkLossInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000638")]
	private List<string> maps;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000639")]
	private List<string> gamemodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x400063A")]
	private DevelopmentTestServerConfig m_config;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400063B")]
	private GameModeSetupConfiguration tracker;

	[Cpp2IlInjected.Token(Token = "0x170000CC")]
	private DevelopmentTestServerConfig Config
	{
		[Cpp2IlInjected.Token(Token = "0x6000813")]
		[Cpp2IlInjected.Address(RVA = "0x72D600", Offset = "0x72C600", VA = "0x18072D600")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000812")]
	[Cpp2IlInjected.Address(RVA = "0x72D5A0", Offset = "0x72C5A0", VA = "0x18072D5A0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000814")]
	[Cpp2IlInjected.Address(RVA = "0x72D640", Offset = "0x72C640", VA = "0x18072D640")]
	private void UpdateInputs(DevelopmentTestServerConfig config)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000815")]
	[Cpp2IlInjected.Address(RVA = "0x72D860", Offset = "0x72C860", VA = "0x18072D860")]
	private void LoadConfig()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000816")]
	[Cpp2IlInjected.Address(RVA = "0x72DA80", Offset = "0x72CA80", VA = "0x18072DA80")]
	private void SaveConfig(DevelopmentTestServerConfig config)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000817")]
	[Cpp2IlInjected.Address(RVA = "0x72DB40", Offset = "0x72CB40", VA = "0x18072DB40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000818")]
	[Cpp2IlInjected.Address(RVA = "0x72DC30", Offset = "0x72CC30", VA = "0x18072DC30")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000819")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600081A")]
	[Cpp2IlInjected.Address(RVA = "0x72DDE0", Offset = "0x72CDE0", VA = "0x18072DDE0")]
	private void UpdateGamemodes()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600081B")]
	[Cpp2IlInjected.Address(RVA = "0x72E020", Offset = "0x72D020", VA = "0x18072E020")]
	private void UpdateMaps()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600081C")]
	[Cpp2IlInjected.Address(RVA = "0x72E2F0", Offset = "0x72D2F0", VA = "0x18072E2F0")]
	public static void ToggleUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600081D")]
	[Cpp2IlInjected.Address(RVA = "0x72E4A0", Offset = "0x72D4A0", VA = "0x18072E4A0")]
	public void LaunchServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600081E")]
	[Cpp2IlInjected.Address(RVA = "0x72E660", Offset = "0x72D660", VA = "0x18072E660")]
	public void LaunchClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600081F")]
	[Cpp2IlInjected.Address(RVA = "0x72E730", Offset = "0x72D730", VA = "0x18072E730")]
	public void OnPlayerCountnputChange(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000820")]
	[Cpp2IlInjected.Address(RVA = "0x72E8A0", Offset = "0x72D8A0", VA = "0x18072E8A0")]
	public void OnPlayerCountSliderChange(float value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000821")]
	[Cpp2IlInjected.Address(RVA = "0x72E9C0", Offset = "0x72D9C0", VA = "0x18072E9C0")]
	public void OnMapChanged(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000822")]
	[Cpp2IlInjected.Address(RVA = "0x72EA30", Offset = "0x72DA30", VA = "0x18072EA30")]
	public void OnGamemodeChanged(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000823")]
	[Cpp2IlInjected.Address(RVA = "0x72EAB0", Offset = "0x72DAB0", VA = "0x18072EAB0")]
	public void OnServerPortChange(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000824")]
	[Cpp2IlInjected.Address(RVA = "0x72EBD0", Offset = "0x72DBD0", VA = "0x18072EBD0")]
	public void OnConnectPortChange(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000825")]
	[Cpp2IlInjected.Address(RVA = "0x72ECF0", Offset = "0x72DCF0", VA = "0x18072ECF0")]
	public void OnConnectIPChange(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000826")]
	[Cpp2IlInjected.Address(RVA = "0x72ED60", Offset = "0x72DD60", VA = "0x18072ED60")]
	public void OnNetworkSimToggle(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000827")]
	[Cpp2IlInjected.Address(RVA = "0x72EDD0", Offset = "0x72DDD0", VA = "0x18072EDD0")]
	public void OnNetworkSimLatencySliderChange(float value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000828")]
	[Cpp2IlInjected.Address(RVA = "0x72EEF0", Offset = "0x72DEF0", VA = "0x18072EEF0")]
	public void OnNetworkSimLatencyInputChange(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000829")]
	[Cpp2IlInjected.Address(RVA = "0x72F030", Offset = "0x72E030", VA = "0x18072F030")]
	public void OnNetworkSimLossSliderChange(float value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600082A")]
	[Cpp2IlInjected.Address(RVA = "0x72F150", Offset = "0x72E150", VA = "0x18072F150")]
	public void OnNetworkSimLossInputChange(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600082B")]
	[Cpp2IlInjected.Address(RVA = "0x72F260", Offset = "0x72E260", VA = "0x18072F260")]
	public DevelopmentTestServerUI()
	{
	}
}
