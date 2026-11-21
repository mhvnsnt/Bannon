using System;
using CoreNet.Messages;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.MasterServer;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200039B")]
public class HostedGameInfo
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40014BE")]
	public string IPAddress;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40014BF")]
	public int Port;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40014C0")]
	public string GameName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40014C1")]
	public string ModeName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40014C2")]
	public string MapName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40014C3")]
	public int CurrentPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40014C4")]
	public int MaxPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40014C5")]
	public bool IsPassworded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x40014C6")]
	public bool IsOfficial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40014C7")]
	public float TimeSinceUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40014C8")]
	public NetworkConnection RelatedConnection;

	[Cpp2IlInjected.Token(Token = "0x6001349")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public HostedGameInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600134A")]
	[Cpp2IlInjected.Address(RVA = "0x4870A0", Offset = "0x4860A0", VA = "0x1804870A0")]
	public HostedGameInfo(GameInfoMessage msg)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600134B")]
	[Cpp2IlInjected.Address(RVA = "0x487100", Offset = "0x486100", VA = "0x180487100")]
	public HostedGameInfo(SmallerGameInfoMessage msg)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600134C")]
	[Cpp2IlInjected.Address(RVA = "0x487130", Offset = "0x486130", VA = "0x180487130")]
	public HostedGameInfo(Server serv)
	{
	}
}
