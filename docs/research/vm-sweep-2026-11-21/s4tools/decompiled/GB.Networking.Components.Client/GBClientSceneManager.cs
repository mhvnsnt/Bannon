using System.Runtime.CompilerServices;
using CoreNet.Components.Client;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000877")]
public class GBClientSceneManager : NetClientSceneManager
{
	[Cpp2IlInjected.Token(Token = "0x2000878")]
	public delegate void StringHandler(string val);

	[Cpp2IlInjected.Token(Token = "0x2000879")]
	public delegate void ClientsLoadedDel(float val);

	[Cpp2IlInjected.Token(Token = "0x140000A5")]
	public static event StringHandler OnNextSceneReceived
	{
		[Cpp2IlInjected.Token(Token = "0x600339F")]
		[Cpp2IlInjected.Address(RVA = "0x70AF80", Offset = "0x709F80", VA = "0x18070AF80")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60033A0")]
		[Cpp2IlInjected.Address(RVA = "0x70B030", Offset = "0x70A030", VA = "0x18070B030")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x140000A6")]
	public static event StringHandler OnNextModeReceived
	{
		[Cpp2IlInjected.Token(Token = "0x60033A1")]
		[Cpp2IlInjected.Address(RVA = "0x70B0E0", Offset = "0x70A0E0", VA = "0x18070B0E0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60033A2")]
		[Cpp2IlInjected.Address(RVA = "0x70B190", Offset = "0x70A190", VA = "0x18070B190")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x140000A7")]
	public static event ClientsLoadedDel OnClientSceneLoaded
	{
		[Cpp2IlInjected.Token(Token = "0x60033A3")]
		[Cpp2IlInjected.Address(RVA = "0x70B240", Offset = "0x70A240", VA = "0x18070B240")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60033A4")]
		[Cpp2IlInjected.Address(RVA = "0x70B2F0", Offset = "0x70A2F0", VA = "0x18070B2F0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60033A5")]
	[Cpp2IlInjected.Address(RVA = "0x70B3A0", Offset = "0x70A3A0", VA = "0x18070B3A0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033A6")]
	[Cpp2IlInjected.Address(RVA = "0x70B400", Offset = "0x70A400", VA = "0x18070B400")]
	public static void FlushSceneListener()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033A7")]
	[Cpp2IlInjected.Address(RVA = "0x70B450", Offset = "0x70A450", VA = "0x18070B450")]
	protected new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033A8")]
	[Cpp2IlInjected.Address(RVA = "0x70B7C0", Offset = "0x70A7C0", VA = "0x18070B7C0")]
	protected new void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033A9")]
	[Cpp2IlInjected.Address(RVA = "0x70B900", Offset = "0x70A900", VA = "0x18070B900")]
	private void OnNetMemberUpdated(NetMember item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033AA")]
	[Cpp2IlInjected.Address(RVA = "0x70BA70", Offset = "0x70AA70", VA = "0x18070BA70")]
	private void ReceiveNextLevel(NetString Message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033AB")]
	[Cpp2IlInjected.Address(RVA = "0x70BAE0", Offset = "0x70AAE0", VA = "0x18070BAE0")]
	private void ReceiveNextMode(NetString Message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033AC")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	protected override void ForceReconnect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033AD")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBClientSceneManager()
	{
	}
}
