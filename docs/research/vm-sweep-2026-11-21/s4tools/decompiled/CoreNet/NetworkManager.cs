using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using CoreNet.Config;
using CoreNet.Model;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet;

[Cpp2IlInjected.Token(Token = "0x2000384")]
[RequireComponent(typeof(NetModel))]
public class NetworkManager : UnityEngine.Networking.NetworkManager
{
	[Cpp2IlInjected.Token(Token = "0x2000385")]
	public delegate void Handler();

	[Cpp2IlInjected.Token(Token = "0x2000386")]
	public delegate object ResourceGetter(string key);

	[Cpp2IlInjected.Token(Token = "0x400145F")]
	public static ServerConfig NetServerConfig;

	[Cpp2IlInjected.Token(Token = "0x4001460")]
	public static ResourceGetter LoadResource;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4001461")]
	private bool _clientConnectionCompleted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4001462")]
	private NetModel _Model;

	[Cpp2IlInjected.Token(Token = "0x17000186")]
	public bool ClientConnecting
	{
		[Cpp2IlInjected.Token(Token = "0x60012BB")]
		[Cpp2IlInjected.Address(RVA = "0x481000", Offset = "0x480000", VA = "0x180481000")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000020")]
	public static event Handler OnClientPreLoad
	{
		[Cpp2IlInjected.Token(Token = "0x600129D")]
		[Cpp2IlInjected.Address(RVA = "0x47FB60", Offset = "0x47EB60", VA = "0x18047FB60")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600129E")]
		[Cpp2IlInjected.Address(RVA = "0x47FC10", Offset = "0x47EC10", VA = "0x18047FC10")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000021")]
	public static event Handler OnClientStarted
	{
		[Cpp2IlInjected.Token(Token = "0x600129F")]
		[Cpp2IlInjected.Address(RVA = "0x47FCC0", Offset = "0x47ECC0", VA = "0x18047FCC0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012A0")]
		[Cpp2IlInjected.Address(RVA = "0x47FD70", Offset = "0x47ED70", VA = "0x18047FD70")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000022")]
	public static event Handler OnClientConnected
	{
		[Cpp2IlInjected.Token(Token = "0x60012A1")]
		[Cpp2IlInjected.Address(RVA = "0x47FE20", Offset = "0x47EE20", VA = "0x18047FE20")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012A2")]
		[Cpp2IlInjected.Address(RVA = "0x47FED0", Offset = "0x47EED0", VA = "0x18047FED0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000023")]
	public static event Handler OnClientStopped
	{
		[Cpp2IlInjected.Token(Token = "0x60012A3")]
		[Cpp2IlInjected.Address(RVA = "0x47FF80", Offset = "0x47EF80", VA = "0x18047FF80")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012A4")]
		[Cpp2IlInjected.Address(RVA = "0x480030", Offset = "0x47F030", VA = "0x180480030")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000024")]
	public static event Handler OnLocalClientStarted
	{
		[Cpp2IlInjected.Token(Token = "0x60012A5")]
		[Cpp2IlInjected.Address(RVA = "0x4800E0", Offset = "0x47F0E0", VA = "0x1804800E0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012A6")]
		[Cpp2IlInjected.Address(RVA = "0x480190", Offset = "0x47F190", VA = "0x180480190")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000025")]
	public static event Handler OnLocalClientStopped
	{
		[Cpp2IlInjected.Token(Token = "0x60012A7")]
		[Cpp2IlInjected.Address(RVA = "0x480240", Offset = "0x47F240", VA = "0x180480240")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012A8")]
		[Cpp2IlInjected.Address(RVA = "0x4802F0", Offset = "0x47F2F0", VA = "0x1804802F0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000026")]
	public static event Handler OnServerPreLoad
	{
		[Cpp2IlInjected.Token(Token = "0x60012A9")]
		[Cpp2IlInjected.Address(RVA = "0x4803A0", Offset = "0x47F3A0", VA = "0x1804803A0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012AA")]
		[Cpp2IlInjected.Address(RVA = "0x480450", Offset = "0x47F450", VA = "0x180480450")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000027")]
	public static event Handler OnServerStarted
	{
		[Cpp2IlInjected.Token(Token = "0x60012AB")]
		[Cpp2IlInjected.Address(RVA = "0x480500", Offset = "0x47F500", VA = "0x180480500")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012AC")]
		[Cpp2IlInjected.Address(RVA = "0x4805B0", Offset = "0x47F5B0", VA = "0x1804805B0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000028")]
	public static event Handler OnPreServerStopped
	{
		[Cpp2IlInjected.Token(Token = "0x60012AD")]
		[Cpp2IlInjected.Address(RVA = "0x480660", Offset = "0x47F660", VA = "0x180480660")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012AE")]
		[Cpp2IlInjected.Address(RVA = "0x480710", Offset = "0x47F710", VA = "0x180480710")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000029")]
	public static event Handler OnServerStopped
	{
		[Cpp2IlInjected.Token(Token = "0x60012AF")]
		[Cpp2IlInjected.Address(RVA = "0x4807C0", Offset = "0x47F7C0", VA = "0x1804807C0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012B0")]
		[Cpp2IlInjected.Address(RVA = "0x480870", Offset = "0x47F870", VA = "0x180480870")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400002A")]
	public static event Handler OnHostStarted
	{
		[Cpp2IlInjected.Token(Token = "0x60012B1")]
		[Cpp2IlInjected.Address(RVA = "0x480920", Offset = "0x47F920", VA = "0x180480920")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012B2")]
		[Cpp2IlInjected.Address(RVA = "0x4809D0", Offset = "0x47F9D0", VA = "0x1804809D0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400002B")]
	public static event Handler OnHostStopped
	{
		[Cpp2IlInjected.Token(Token = "0x60012B3")]
		[Cpp2IlInjected.Address(RVA = "0x480A80", Offset = "0x47FA80", VA = "0x180480A80")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012B4")]
		[Cpp2IlInjected.Address(RVA = "0x480B30", Offset = "0x47FB30", VA = "0x180480B30")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400002C")]
	public static event Handler OnNetCleanup
	{
		[Cpp2IlInjected.Token(Token = "0x60012B5")]
		[Cpp2IlInjected.Address(RVA = "0x480BE0", Offset = "0x47FBE0", VA = "0x180480BE0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012B6")]
		[Cpp2IlInjected.Address(RVA = "0x480C90", Offset = "0x47FC90", VA = "0x180480C90")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400002D")]
	public static event Handler OnReadyUpdate
	{
		[Cpp2IlInjected.Token(Token = "0x60012B7")]
		[Cpp2IlInjected.Address(RVA = "0x480D40", Offset = "0x47FD40", VA = "0x180480D40")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012B8")]
		[Cpp2IlInjected.Address(RVA = "0x480DF0", Offset = "0x47FDF0", VA = "0x180480DF0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400002E")]
	public static event Handler OnConnectFailed
	{
		[Cpp2IlInjected.Token(Token = "0x60012B9")]
		[Cpp2IlInjected.Address(RVA = "0x480EA0", Offset = "0x47FEA0", VA = "0x180480EA0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60012BA")]
		[Cpp2IlInjected.Address(RVA = "0x480F50", Offset = "0x47FF50", VA = "0x180480F50")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600129B")]
	[Cpp2IlInjected.Address(RVA = "0x47F9D0", Offset = "0x47E9D0", VA = "0x18047F9D0", Slot = "4")]
	protected override void OnLogSyncedMessage(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600129C")]
	[Cpp2IlInjected.Address(RVA = "0x47FA00", Offset = "0x47EA00", VA = "0x18047FA00")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012BC")]
	[Cpp2IlInjected.Address(RVA = "0x481010", Offset = "0x480010", VA = "0x180481010")]
	public static void FlushAllEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012BD")]
	[Cpp2IlInjected.Address(RVA = "0x481150", Offset = "0x480150", VA = "0x180481150")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012BE")]
	[Cpp2IlInjected.Address(RVA = "0x481470", Offset = "0x480470", VA = "0x180481470")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012BF")]
	[Cpp2IlInjected.Address(RVA = "0x481680", Offset = "0x480680", VA = "0x180481680")]
	public void DisconnectSelf()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012C0")]
	[Cpp2IlInjected.Address(RVA = "0x481810", Offset = "0x480810", VA = "0x180481810")]
	public void ForceDisconnectSelf()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012C1")]
	[Cpp2IlInjected.Address(RVA = "0x481960", Offset = "0x480960", VA = "0x180481960")]
	public void LaunchClient(string IP, int port)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012C2")]
	[Cpp2IlInjected.Address(RVA = "0x481C20", Offset = "0x480C20", VA = "0x180481C20")]
	public void LaunchServer([Optional] ServerConfig config)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012C3")]
	[Cpp2IlInjected.Address(RVA = "0x482010", Offset = "0x481010", VA = "0x180482010")]
	public void LaunchHost()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012C4")]
	[Cpp2IlInjected.Address(RVA = "0x482070", Offset = "0x481070", VA = "0x180482070")]
	public void LaunchLocalClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012C5")]
	[Cpp2IlInjected.Address(RVA = "0x4821D0", Offset = "0x4811D0", VA = "0x1804821D0", Slot = "21")]
	public override void OnClientSceneChanged(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012C6")]
	[Cpp2IlInjected.Address(RVA = "0x4822E0", Offset = "0x4812E0", VA = "0x1804822E0", Slot = "26")]
	public override void OnStopClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012C7")]
	[Cpp2IlInjected.Address(RVA = "0x482350", Offset = "0x481350", VA = "0x180482350", Slot = "25")]
	public override void OnStopServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012C8")]
	[Cpp2IlInjected.Address(RVA = "0x482410", Offset = "0x481410", VA = "0x180482410", Slot = "17")]
	public override void OnClientConnect(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012C9")]
	[Cpp2IlInjected.Address(RVA = "0x482520", Offset = "0x481520", VA = "0x180482520", Slot = "18")]
	public override void OnClientDisconnect(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012CA")]
	[Cpp2IlInjected.Address(RVA = "0x4826D0", Offset = "0x4816D0", VA = "0x1804826D0", Slot = "9")]
	public override void OnServerConnect(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012CB")]
	[Cpp2IlInjected.Address(RVA = "0x482760", Offset = "0x481760", VA = "0x180482760", Slot = "10")]
	public override void OnServerDisconnect(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012CC")]
	[Cpp2IlInjected.Address(RVA = "0x4827F0", Offset = "0x4817F0", VA = "0x1804827F0", Slot = "11")]
	public override void OnServerReady(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012CD")]
	[Cpp2IlInjected.Address(RVA = "0x482990", Offset = "0x481990", VA = "0x180482990")]
	public NetworkManager()
	{
	}
}
