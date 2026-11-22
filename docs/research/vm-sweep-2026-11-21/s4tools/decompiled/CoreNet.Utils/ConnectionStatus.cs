using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003A7")]
public class ConnectionStatus : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20003A8")]
	public enum Status
	{
		[Cpp2IlInjected.Token(Token = "0x40014F5")]
		DISCONNECTED,
		[Cpp2IlInjected.Token(Token = "0x40014F6")]
		CLIENT_SPECTATOR,
		[Cpp2IlInjected.Token(Token = "0x40014F7")]
		CLIENT_PARTICIPANT,
		[Cpp2IlInjected.Token(Token = "0x40014F8")]
		SERVER
	}

	[Cpp2IlInjected.Token(Token = "0x20003A9")]
	public delegate void ConnectionStatusHandler(Status status);

	[Cpp2IlInjected.Token(Token = "0x40014F2")]
	private static Status _CurrentStatus;

	[Cpp2IlInjected.Token(Token = "0x17000196")]
	public static Status CurrentStatus
	{
		[Cpp2IlInjected.Token(Token = "0x60013B1")]
		[Cpp2IlInjected.Address(RVA = "0x48CAC0", Offset = "0x48BAC0", VA = "0x18048CAC0")]
		get
		{
			return default(Status);
		}
		[Cpp2IlInjected.Token(Token = "0x60013B2")]
		[Cpp2IlInjected.Address(RVA = "0x48CB00", Offset = "0x48BB00", VA = "0x18048CB00")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000033")]
	public static event ConnectionStatusHandler OnConnectionStatusUpdated
	{
		[Cpp2IlInjected.Token(Token = "0x60013B4")]
		[Cpp2IlInjected.Address(RVA = "0x48CBB0", Offset = "0x48BBB0", VA = "0x18048CBB0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60013B5")]
		[Cpp2IlInjected.Address(RVA = "0x48CC60", Offset = "0x48BC60", VA = "0x18048CC60")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60013B3")]
	[Cpp2IlInjected.Address(RVA = "0x48CB70", Offset = "0x48BB70", VA = "0x18048CB70")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013B6")]
	[Cpp2IlInjected.Address(RVA = "0x48CD10", Offset = "0x48BD10", VA = "0x18048CD10")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013B7")]
	[Cpp2IlInjected.Address(RVA = "0x48CE70", Offset = "0x48BE70", VA = "0x18048CE70")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013B8")]
	[Cpp2IlInjected.Address(RVA = "0x48CFD0", Offset = "0x48BFD0", VA = "0x18048CFD0")]
	private void OnServerStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013B9")]
	[Cpp2IlInjected.Address(RVA = "0x48D040", Offset = "0x48C040", VA = "0x18048D040")]
	private void OnServerStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013BA")]
	[Cpp2IlInjected.Address(RVA = "0x48D0B0", Offset = "0x48C0B0", VA = "0x18048D0B0")]
	private void OnClientConnected(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013BB")]
	[Cpp2IlInjected.Address(RVA = "0x48D040", Offset = "0x48C040", VA = "0x18048D040")]
	private void OnClientDisconnected(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013BC")]
	[Cpp2IlInjected.Address(RVA = "0x48D120", Offset = "0x48C120", VA = "0x18048D120")]
	private void OnLocalPlayerSpawned()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013BD")]
	[Cpp2IlInjected.Address(RVA = "0x48D0B0", Offset = "0x48C0B0", VA = "0x18048D0B0")]
	private void OnLocalPlayerDeath()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013BE")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ConnectionStatus()
	{
	}
}
