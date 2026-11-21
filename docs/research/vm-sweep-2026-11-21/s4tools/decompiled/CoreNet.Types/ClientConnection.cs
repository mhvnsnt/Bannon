using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Types;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200038E")]
public class ClientConnection
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001485")]
	public NetworkConnection Connection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001486")]
	public List<ClientPlayer> PlayersOnThisConnection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001487")]
	public Coroutine ReadyTimeoutCoroutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001488")]
	public bool loadedScene;

	[Cpp2IlInjected.FieldOffset(Offset = "0x29")]
	[Cpp2IlInjected.Token(Token = "0x4001489")]
	public bool IsReady;

	[Cpp2IlInjected.Token(Token = "0x60012F8")]
	[Cpp2IlInjected.Address(RVA = "0x483C50", Offset = "0x482C50", VA = "0x180483C50")]
	public ClientConnection(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012F9")]
	[Cpp2IlInjected.Address(RVA = "0x483CD0", Offset = "0x482CD0", VA = "0x180483CD0")]
	public void AddClientPlayerInfo(int playerID, short controlID = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012FA")]
	[Cpp2IlInjected.Address(RVA = "0x483DF0", Offset = "0x482DF0", VA = "0x180483DF0")]
	public bool RemoveClientPlayer(int playerID)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60012FB")]
	[Cpp2IlInjected.Address(RVA = "0x483EC0", Offset = "0x482EC0", VA = "0x180483EC0")]
	public bool RemoveClientPlayer(short controlID)
	{
		return default(bool);
	}
}
