using CoreNet.Components.Server;
using CoreNet.Messaging.Messages;
using CoreNet.Objects;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Messages;
using GB.Networking.Objects;
using UnityEngine.Networking;

namespace GB.Networking.Components.Server;

[Cpp2IlInjected.Token(Token = "0x2000885")]
public class GBServerMemberManager : NetServerMemberManager
{
	[Cpp2IlInjected.Token(Token = "0x4002A47")]
	private const float IDLE_GUEST_TIMEOUT = 60f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002A48")]
	private float PAUSE_MENU_TIMEOUT_EXTENSION;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4002A49")]
	private bool timeoutsEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x45")]
	[Cpp2IlInjected.Token(Token = "0x4002A4A")]
	private bool _privateDisabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002A4B")]
	private GBMultiplayServerCommunicator serverCommunicator;

	[Cpp2IlInjected.Token(Token = "0x60033FD")]
	[Cpp2IlInjected.Address(RVA = "0x7112D0", Offset = "0x7102D0", VA = "0x1807112D0")]
	protected new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033FE")]
	[Cpp2IlInjected.Address(RVA = "0x7114E0", Offset = "0x7104E0", VA = "0x1807114E0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033FF")]
	[Cpp2IlInjected.Address(RVA = "0x7119E0", Offset = "0x7109E0", VA = "0x1807119E0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003400")]
	[Cpp2IlInjected.Address(RVA = "0x711AD0", Offset = "0x710AD0", VA = "0x180711AD0", Slot = "5")]
	protected override void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003401")]
	[Cpp2IlInjected.Address(RVA = "0x712120", Offset = "0x711120", VA = "0x180712120")]
	private void OnPrivateSet(NetInt result)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003402")]
	[Cpp2IlInjected.Address(RVA = "0x712130", Offset = "0x711130", VA = "0x180712130")]
	private void CheckIdle(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003403")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnBeastNothing(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003404")]
	[Cpp2IlInjected.Address(RVA = "0x712840", Offset = "0x711840", VA = "0x180712840")]
	private void OnBeastRemoved(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003405")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnPlatformNothing(NetPlatform plat)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003406")]
	[Cpp2IlInjected.Address(RVA = "0x7129F0", Offset = "0x7119F0", VA = "0x1807129F0")]
	private void OnPlatformRemoved(NetPlatform plat)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003407")]
	[Cpp2IlInjected.Address(RVA = "0x712A50", Offset = "0x711A50", VA = "0x180712A50")]
	private void EnableTimeouts()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003408")]
	[Cpp2IlInjected.Address(RVA = "0x712D20", Offset = "0x711D20", VA = "0x180712D20")]
	private void DisableTimeouts()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003409")]
	[Cpp2IlInjected.Address(RVA = "0x712D30", Offset = "0x711D30", VA = "0x180712D30")]
	private void OnPauseStateChanged(NetBoolMessage msg, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600340A")]
	[Cpp2IlInjected.Address(RVA = "0x712DD0", Offset = "0x711DD0", VA = "0x180712DD0")]
	private void OnCleanupRequest(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600340B")]
	[Cpp2IlInjected.Address(RVA = "0x712F90", Offset = "0x711F90", VA = "0x180712F90", Slot = "4")]
	protected override void OnMaxPlayersUpdated(int newMaxPlayers)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600340C")]
	[Cpp2IlInjected.Address(RVA = "0x713520", Offset = "0x712520", VA = "0x180713520", Slot = "6")]
	protected override void RegisterCustomPlayersHandler()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600340D")]
	[Cpp2IlInjected.Address(RVA = "0x713650", Offset = "0x712650", VA = "0x180713650", Slot = "7")]
	protected override void RemoveCustomPlayersFromMember(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600340E")]
	[Cpp2IlInjected.Address(RVA = "0x713AE0", Offset = "0x712AE0", VA = "0x180713AE0")]
	private void ReceiveAlteredVoipState(NetChatMessage msg, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600340F")]
	[Cpp2IlInjected.Address(RVA = "0x713C70", Offset = "0x712C70", VA = "0x180713C70", Slot = "8")]
	protected override AuthenticationResult Authenticate(NetworkConnection conn, NetAuthMessage message)
	{
		return default(AuthenticationResult);
	}

	[Cpp2IlInjected.Token(Token = "0x6003410")]
	[Cpp2IlInjected.Address(RVA = "0x713F00", Offset = "0x712F00", VA = "0x180713F00", Slot = "9")]
	protected override void FinaliseConnection(NetworkConnection conn, NetAuthMessage message, AuthenticationResult result)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003411")]
	[Cpp2IlInjected.Address(RVA = "0x713FE0", Offset = "0x712FE0", VA = "0x180713FE0")]
	public GBServerMemberManager()
	{
	}
}
