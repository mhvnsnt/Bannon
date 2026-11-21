using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Components.Server;

[Cpp2IlInjected.Token(Token = "0x20003F9")]
public class NetServerRoundOrganiser : NetRoundOrganiser
{
	[Cpp2IlInjected.Token(Token = "0x20003FA")]
	public enum NetRoundType
	{
		[Cpp2IlInjected.Token(Token = "0x40015C8")]
		ClientsLoaded,
		[Cpp2IlInjected.Token(Token = "0x40015C9")]
		GameSetup,
		[Cpp2IlInjected.Token(Token = "0x40015CA")]
		GameStart,
		[Cpp2IlInjected.Token(Token = "0x40015CB")]
		GameEnd,
		[Cpp2IlInjected.Token(Token = "0x40015CC")]
		PostGameEnd,
		[Cpp2IlInjected.Token(Token = "0x40015CD")]
		PreLevelLoad,
		[Cpp2IlInjected.Token(Token = "0x40015CE")]
		ClientJoined
	}

	[Cpp2IlInjected.Token(Token = "0x6001559")]
	[Cpp2IlInjected.Address(RVA = "0x49AC90", Offset = "0x499C90", VA = "0x18049AC90")]
	protected void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600155A")]
	[Cpp2IlInjected.Address(RVA = "0x497620", Offset = "0x496620", VA = "0x180497620")]
	public void FlushEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600155B")]
	[Cpp2IlInjected.Address(RVA = "0x49B2D0", Offset = "0x49A2D0", VA = "0x18049B2D0")]
	public void SendTargettedEvent(NetRoundType type, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600155C")]
	[Cpp2IlInjected.Address(RVA = "0x49B380", Offset = "0x49A380", VA = "0x18049B380")]
	private short GetMessageCodeForRoundType(NetRoundType type)
	{
		return default(short);
	}

	[Cpp2IlInjected.Token(Token = "0x600155D")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetServerRoundOrganiser()
	{
	}
}
