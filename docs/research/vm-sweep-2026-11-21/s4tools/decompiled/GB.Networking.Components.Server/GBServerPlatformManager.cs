using CS.CorePlatform.Server;
using CoreNet.Components;
using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine.Networking;

namespace GB.Networking.Components.Server;

[Cpp2IlInjected.Token(Token = "0x2000887")]
public class GBServerPlatformManager : NetComponent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A4D")]
	private ServerPlayingWith _serverInfo;

	[Cpp2IlInjected.Token(Token = "0x6003414")]
	[Cpp2IlInjected.Address(RVA = "0x714140", Offset = "0x713140", VA = "0x180714140")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003415")]
	[Cpp2IlInjected.Address(RVA = "0x7145F0", Offset = "0x7135F0", VA = "0x1807145F0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003416")]
	[Cpp2IlInjected.Address(RVA = "0x714910", Offset = "0x713910", VA = "0x180714910")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003417")]
	[Cpp2IlInjected.Address(RVA = "0x714A20", Offset = "0x713A20", VA = "0x180714A20")]
	public void SendUpdatedData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003418")]
	[Cpp2IlInjected.Address(RVA = "0x714B80", Offset = "0x713B80", VA = "0x180714B80")]
	private void OnReceiveNetPlatform(NetPlatform platform, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003419")]
	[Cpp2IlInjected.Address(RVA = "0x714C90", Offset = "0x713C90", VA = "0x180714C90")]
	private void OnReceiveInfoUpdate(NetData message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600341A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnClientConnectionNothing(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600341B")]
	[Cpp2IlInjected.Address(RVA = "0x714DF0", Offset = "0x713DF0", VA = "0x180714DF0")]
	private void OnClientConnectionRemoved(NetConnection connection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600341C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnMemberNothing(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600341D")]
	[Cpp2IlInjected.Address(RVA = "0x714E90", Offset = "0x713E90", VA = "0x180714E90")]
	private void OnMemberRemoved(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600341E")]
	[Cpp2IlInjected.Address(RVA = "0x714F10", Offset = "0x713F10", VA = "0x180714F10")]
	private void CheckUsers(NetPlatform currentplatform, NetPlatform newplatform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600341F")]
	[Cpp2IlInjected.Address(RVA = "0x715300", Offset = "0x714300", VA = "0x180715300")]
	private void AddPlatform(NetPlatform platform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003420")]
	[Cpp2IlInjected.Address(RVA = "0x715760", Offset = "0x714760", VA = "0x180715760")]
	private void LostPlatform(NetPlatform platform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003421")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBServerPlatformManager()
	{
	}
}
