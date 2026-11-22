using System.Collections.Generic;
using CoreNet.Components;
using Cpp2IlInjected;
using GB.Networking.Messages;
using GB.Networking.Objects;
using UnityEngine.Networking;

namespace GB.Networking.Components.Server;

[Cpp2IlInjected.Token(Token = "0x2000883")]
public class GBServerItemSpawner : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x4002A44")]
	private static readonly ulong[] DEVELOPER_IDS;

	[Cpp2IlInjected.Token(Token = "0x4002A45")]
	private static int AI_CONTROLLER_STARTIDEX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A46")]
	private List<NetBeast> _aiNetPlayers;

	[Cpp2IlInjected.Token(Token = "0x60033F1")]
	[Cpp2IlInjected.Address(RVA = "0x70F660", Offset = "0x70E660", VA = "0x18070F660")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033F2")]
	[Cpp2IlInjected.Address(RVA = "0x70F850", Offset = "0x70E850", VA = "0x18070F850")]
	private void ReceiveSpawnRequest(NetSpawnObjectMessage msg, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033F3")]
	[Cpp2IlInjected.Address(RVA = "0x70FF90", Offset = "0x70EF90", VA = "0x18070FF90")]
	private void ReceiveSpawnActorRequest(NetSpawnObjectMessage msg, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033F4")]
	[Cpp2IlInjected.Address(RVA = "0x710BB0", Offset = "0x70FBB0", VA = "0x180710BB0")]
	public void CleanupSpawnedAI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033F5")]
	[Cpp2IlInjected.Address(RVA = "0x710C90", Offset = "0x70FC90", VA = "0x180710C90")]
	private bool AuthenticateRequest(NetworkConnection conn)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60033F6")]
	[Cpp2IlInjected.Address(RVA = "0x710DF0", Offset = "0x70FDF0", VA = "0x180710DF0")]
	public GBServerItemSpawner()
	{
	}
}
