using System;
using System.Collections.Generic;
using CoreNet.Messaging.Permissions;
using CoreNet.Model;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Messaging;

[Cpp2IlInjected.Token(Token = "0x20003D9")]
public static class NetMessenger
{
	[Cpp2IlInjected.Token(Token = "0x20003DA")]
	public delegate void MessageCallback<T>(T message, NetworkConnection conn) where T : MessageBase, new();

	[Cpp2IlInjected.Token(Token = "0x4001587")]
	public const int MESSENGER_CHANNEL = 0;

	[Cpp2IlInjected.Token(Token = "0x4001588")]
	private static NetModel _Model;

	[Cpp2IlInjected.Token(Token = "0x4001589")]
	private static NetConnection _ServerConnection;

	[Cpp2IlInjected.Token(Token = "0x400158A")]
	private static List<NetConnection> _ClientConnections;

	[Cpp2IlInjected.Token(Token = "0x400158B")]
	private static Dictionary<short, Permission> _Permissions;

	[Cpp2IlInjected.Token(Token = "0x400158C")]
	private static List<Action> _FromClientHandlerBacklog;

	[Cpp2IlInjected.Token(Token = "0x400158D")]
	private static List<Action> _FromServerHandlerBacklog;

	[Cpp2IlInjected.Token(Token = "0x170001A2")]
	public static NetModel Model
	{
		[Cpp2IlInjected.Token(Token = "0x60014B2")]
		[Cpp2IlInjected.Address(RVA = "0x493F00", Offset = "0x492F00", VA = "0x180493F00")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60014B3")]
		[Cpp2IlInjected.Address(RVA = "0x494010", Offset = "0x493010", VA = "0x180494010")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001A3")]
	public static NetConnection ServerConnection
	{
		[Cpp2IlInjected.Token(Token = "0x60014B4")]
		[Cpp2IlInjected.Address(RVA = "0x494120", Offset = "0x493120", VA = "0x180494120")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001A4")]
	public static List<NetConnection> ClientConnections
	{
		[Cpp2IlInjected.Token(Token = "0x60014B5")]
		[Cpp2IlInjected.Address(RVA = "0x4941B0", Offset = "0x4931B0", VA = "0x1804941B0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60014B6")]
	[Cpp2IlInjected.Address(RVA = "0x494240", Offset = "0x493240", VA = "0x180494240")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014B7")]
	[Cpp2IlInjected.Address(RVA = "0x4943F0", Offset = "0x4933F0", VA = "0x1804943F0")]
	public static void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014B8")]
	[Cpp2IlInjected.Address(RVA = "0x494510", Offset = "0x493510", VA = "0x180494510")]
	public static void RegisterBackloggedFromClientHandlers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014B9")]
	[Cpp2IlInjected.Address(RVA = "0x494570", Offset = "0x493570", VA = "0x180494570")]
	public static void RegisterBackloggedFromServerHandlers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014BA")]
	[Cpp2IlInjected.Address(RVA = "0x4945D0", Offset = "0x4935D0", VA = "0x1804945D0")]
	private static void RegisterBackloggedHandlers(List<Action> handlers)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014BB")]
	[Cpp2IlInjected.Address(RVA = "0xB93B40", Offset = "0xB92B40", VA = "0x180B93B40")]
	public static void RegisterFromClientHandler<T>(short messageCode, MessageCallback<T> handler) where T : MessageBase, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014BC")]
	[Cpp2IlInjected.Address(RVA = "0xB93DF0", Offset = "0xB92DF0", VA = "0x180B93DF0")]
	public static void RegisterFromServerHandler<T>(short messageCode, MessageCallback<T> handler) where T : MessageBase, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014BD")]
	[Cpp2IlInjected.Address(RVA = "0xB93BB0", Offset = "0xB92BB0", VA = "0x180B93BB0")]
	public static void RegisterFromClientHandler<T1, T2>(short messageCode, MessageCallback<T1> handler) where T1 : MessageBase, new() where T2 : Permission, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014BE")]
	[Cpp2IlInjected.Address(RVA = "0xB93E60", Offset = "0xB92E60", VA = "0x180B93E60")]
	public static void RegisterFromServerHandler<T1, T2>(short messageCode, MessageCallback<T1> handler) where T1 : MessageBase, new() where T2 : Permission, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014BF")]
	[Cpp2IlInjected.Address(RVA = "0x494670", Offset = "0x493670", VA = "0x180494670")]
	public static void OpenHandToServer(short messageCode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014C0")]
	[Cpp2IlInjected.Address(RVA = "0x494780", Offset = "0x493780", VA = "0x180494780")]
	public static void OpenHandTo(NetConnection connection, short messageCode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014C1")]
	[Cpp2IlInjected.Address(RVA = "0x4947F0", Offset = "0x4937F0", VA = "0x1804947F0")]
	public static void OpenHandTo(NetworkConnection conn, short messageCode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014C2")]
	[Cpp2IlInjected.Address(RVA = "0x494980", Offset = "0x493980", VA = "0x180494980")]
	public static bool PermitMessage(int connectionId, short messageCode)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60014C3")]
	[Cpp2IlInjected.Address(RVA = "0x494AA0", Offset = "0x493AA0", VA = "0x180494AA0")]
	public static void SendAsServer(short messageCode, MessageBase message, bool sendToSelf = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014C4")]
	[Cpp2IlInjected.Address(RVA = "0x494CB0", Offset = "0x493CB0", VA = "0x180494CB0")]
	public static void SendAsClient(short messageCode, MessageBase message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014C5")]
	[Cpp2IlInjected.Address(RVA = "0x494DD0", Offset = "0x493DD0", VA = "0x180494DD0")]
	public static void Send(NetConnection connection, short messageCode, MessageBase message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014C6")]
	[Cpp2IlInjected.Address(RVA = "0x494E50", Offset = "0x493E50", VA = "0x180494E50")]
	public static void Send(NetworkConnection conn, short messageCode, MessageBase message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014C7")]
	[Cpp2IlInjected.Address(RVA = "0x495000", Offset = "0x494000", VA = "0x180495000")]
	private static void ListHandlers(NetworkConnection conn, string debugString)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014C8")]
	[Cpp2IlInjected.Address(RVA = "0xB93A80", Offset = "0xB92A80", VA = "0x180B93A80")]
	private static NetworkMessageDelegate GenerateHandler<T>(MessageCallback<T> handler) where T : MessageBase, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60014C9")]
	[Cpp2IlInjected.Address(RVA = "0x495140", Offset = "0x494140", VA = "0x180495140")]
	public static void PrintHandlerAndPermissionStatus()
	{
	}
}
