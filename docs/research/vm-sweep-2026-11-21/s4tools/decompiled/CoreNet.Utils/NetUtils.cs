using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using CoreNet.Components.Server;
using CoreNet.Model;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003A5")]
public static class NetUtils
{
	[Cpp2IlInjected.Token(Token = "0x40014ED")]
	private static UnityEngine.Networking.NetworkManager _NManager;

	[Cpp2IlInjected.Token(Token = "0x40014EE")]
	private static NetModel _Model;

	[Cpp2IlInjected.Token(Token = "0x40014EF")]
	private static NetServerExit _Exit;

	[Cpp2IlInjected.Token(Token = "0x40014F0")]
	private static NetServerSpawnManager _SpawnManager;

	[Cpp2IlInjected.Token(Token = "0x17000192")]
	public static UnityEngine.Networking.NetworkManager NManager
	{
		[Cpp2IlInjected.Token(Token = "0x6001376")]
		[Cpp2IlInjected.Address(RVA = "0x48ACC0", Offset = "0x489CC0", VA = "0x18048ACC0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000193")]
	public static NetModel Model
	{
		[Cpp2IlInjected.Token(Token = "0x6001377")]
		[Cpp2IlInjected.Address(RVA = "0x48AE10", Offset = "0x489E10", VA = "0x18048AE10")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001378")]
		[Cpp2IlInjected.Address(RVA = "0x48B050", Offset = "0x48A050", VA = "0x18048B050")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000194")]
	public static NetServerExit Exit
	{
		[Cpp2IlInjected.Token(Token = "0x6001379")]
		[Cpp2IlInjected.Address(RVA = "0x48B090", Offset = "0x48A090", VA = "0x18048B090")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600137A")]
		[Cpp2IlInjected.Address(RVA = "0x48B1E0", Offset = "0x48A1E0", VA = "0x18048B1E0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000195")]
	public static NetServerSpawnManager SpawnManager
	{
		[Cpp2IlInjected.Token(Token = "0x600137B")]
		[Cpp2IlInjected.Address(RVA = "0x48B220", Offset = "0x48A220", VA = "0x18048B220")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001375")]
	[Cpp2IlInjected.Address(RVA = "0x48AC50", Offset = "0x489C50", VA = "0x18048AC50")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600137C")]
	[Cpp2IlInjected.Address(RVA = "0x48B370", Offset = "0x48A370", VA = "0x18048B370")]
	public static void DisconnectPlayer(NetworkConnection conn, string reason = "DISCONNECT_DEFAULT")
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600137D")]
	[Cpp2IlInjected.Address(RVA = "0x48B4F0", Offset = "0x48A4F0", VA = "0x18048B4F0")]
	public static void DisconnectAllPlayers(string reason = "DISCONNECT_DEFAULT")
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600137E")]
	[Cpp2IlInjected.Address(RVA = "0x48B6C0", Offset = "0x48A6C0", VA = "0x18048B6C0")]
	public static void DisconnectAllUnreadyConnections(string reason)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600137F")]
	[Cpp2IlInjected.Address(RVA = "0x48B8A0", Offset = "0x48A8A0", VA = "0x18048B8A0")]
	public static void DisconnectAllLoadingUsers(string reason)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001380")]
	[Cpp2IlInjected.Address(RVA = "0xB97720", Offset = "0xB96720", VA = "0x180B97720")]
	public static void AttachInstanceToPlayer<T>(NetworkBehaviour netBehaviour) where T : NetPlayer, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001381")]
	[Cpp2IlInjected.Address(RVA = "0x48BA80", Offset = "0x48AA80", VA = "0x18048BA80")]
	public static int GetConnectionIDFromNetBehaviour(NetworkBehaviour netBehaviour)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001382")]
	[Cpp2IlInjected.Address(RVA = "0xB97810", Offset = "0xB96810", VA = "0x180B97810")]
	public static void DestroyPlayers<T>() where T : NetPlayer, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001383")]
	[Cpp2IlInjected.Address(RVA = "0xB979F0", Offset = "0xB969F0", VA = "0x180B979F0")]
	public static List<T> GetCollection<T>(string key, int connectionId) where T : NetConnectionAssociation, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001384")]
	[Cpp2IlInjected.Address(RVA = "0x48BAF0", Offset = "0x48AAF0", VA = "0x18048BAF0")]
	public static NetworkConnection GetConnection(NetMember member)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001385")]
	[Cpp2IlInjected.Address(RVA = "0x48BB10", Offset = "0x48AB10", VA = "0x18048BB10")]
	public static NetworkConnection GetConnection(int connectionId)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001386")]
	[Cpp2IlInjected.Address(RVA = "0x48BC00", Offset = "0x48AC00", VA = "0x18048BC00")]
	public static NetConnection GetNetConnection(NetworkConnection conn)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001387")]
	[Cpp2IlInjected.Address(RVA = "0x48BCF0", Offset = "0x48ACF0", VA = "0x18048BCF0")]
	public static List<NetConnection> GetConnections()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001388")]
	[Cpp2IlInjected.Address(RVA = "0x48BD50", Offset = "0x48AD50", VA = "0x18048BD50")]
	public static bool IsLocalGame()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001389")]
	[Cpp2IlInjected.Address(RVA = "0x48BE10", Offset = "0x48AE10", VA = "0x18048BE10")]
	public static bool IsLocalServerGame()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600138A")]
	[Cpp2IlInjected.Address(RVA = "0x48BEF0", Offset = "0x48AEF0", VA = "0x18048BEF0")]
	public static NetMember GetLocalNetMember()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600138B")]
	[Cpp2IlInjected.Address(RVA = "0x48BF60", Offset = "0x48AF60", VA = "0x18048BF60")]
	public static NetMember GetMember(NetConnection connection)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600138C")]
	[Cpp2IlInjected.Address(RVA = "0x48BF80", Offset = "0x48AF80", VA = "0x18048BF80")]
	public static NetMember GetMember(NetworkConnection conn)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600138D")]
	[Cpp2IlInjected.Address(RVA = "0x48C070", Offset = "0x48B070", VA = "0x18048C070")]
	public static NetMember GetMember(NetPlayer player)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600138E")]
	[Cpp2IlInjected.Address(RVA = "0x48C150", Offset = "0x48B150", VA = "0x18048C150")]
	public static List<NetMember> GetMembers()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600138F")]
	[Cpp2IlInjected.Address(RVA = "0x48C1B0", Offset = "0x48B1B0", VA = "0x18048C1B0")]
	public static List<NetMember> GetParticipatingMembers()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001390")]
	[Cpp2IlInjected.Address(RVA = "0xB983C0", Offset = "0xB973C0", VA = "0x180B983C0")]
	public static T GetPlayer<T>(NetworkInstanceId netId) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001391")]
	[Cpp2IlInjected.Address(RVA = "0xB984D0", Offset = "0xB974D0", VA = "0x180B984D0")]
	public static T GetPlayer<T>(int playerControllerId, int connectionId) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001392")]
	[Cpp2IlInjected.Address(RVA = "0xB98790", Offset = "0xB97790", VA = "0x180B98790")]
	public static List<T> GetPlayers<T>(NetMember member) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001393")]
	[Cpp2IlInjected.Address(RVA = "0xB98640", Offset = "0xB97640", VA = "0x180B98640")]
	public static List<T> GetPlayers<T>(int connectionID) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001394")]
	[Cpp2IlInjected.Address(RVA = "0xB985E0", Offset = "0xB975E0", VA = "0x180B985E0")]
	public static List<T> GetPlayers<T>() where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001395")]
	[Cpp2IlInjected.Address(RVA = "0xB98090", Offset = "0xB97090", VA = "0x180B98090")]
	public static List<T> GetParticipatingPlayers<T>(bool includeGameOver = false) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001396")]
	[Cpp2IlInjected.Address(RVA = "0xB97DC0", Offset = "0xB96DC0", VA = "0x180B97DC0")]
	public static List<T> GetHumanPlayers<T>() where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001397")]
	[Cpp2IlInjected.Address(RVA = "0xB97B40", Offset = "0xB96B40", VA = "0x180B97B40")]
	public static int GetHumanPlayerCount<T>() where T : NetPlayer, new()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001398")]
	[Cpp2IlInjected.Address(RVA = "0x48C210", Offset = "0x48B210", VA = "0x18048C210")]
	public static int GetCurrentPlayerCount()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001399")]
	[Cpp2IlInjected.Address(RVA = "0x48C260", Offset = "0x48B260", VA = "0x18048C260")]
	public static bool InvolveSpectators()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600139A")]
	[Cpp2IlInjected.Address(RVA = "0x48C380", Offset = "0x48B380", VA = "0x18048C380")]
	public static bool InvolveSpectator(NetMember member)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600139B")]
	[Cpp2IlInjected.Address(RVA = "0x48C3F0", Offset = "0x48B3F0", VA = "0x18048C3F0")]
	public static bool IsSceneObject(NetworkIdentity identity)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600139C")]
	[Cpp2IlInjected.Address(RVA = "0x48C410", Offset = "0x48B410", VA = "0x18048C410")]
	public static void SetAllMembersNotLoaded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600139D")]
	[Cpp2IlInjected.Address(RVA = "0xB99D00", Offset = "0xB98D00", VA = "0x180B99D00")]
	public static bool SpawnPlayers<T>(GameObject playerPrefab, [Out] CoreNetSpawnPosition[] points, [Optional] SpawnParams param, bool respawning = false) where T : NetPlayer, new()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600139E")]
	[Cpp2IlInjected.Address(RVA = "0xB9A280", Offset = "0xB99280", VA = "0x180B9A280")]
	public static bool SpawnPlayers<T>(NetMember member, GameObject playerPrefab, [Out] CoreNetSpawnPosition[] points, [Optional] SpawnParams param, bool respawning = false) where T : NetPlayer, new()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600139F")]
	[Cpp2IlInjected.Address(RVA = "0xB99E80", Offset = "0xB98E80", VA = "0x180B99E80")]
	public static bool SpawnPlayers<T>(List<T> players, GameObject playerPrefab, [Out] CoreNetSpawnPosition[] points, [Optional] SpawnParams param, bool respawning = false) where T : NetPlayer, new()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60013A0")]
	[Cpp2IlInjected.Address(RVA = "0xB998B0", Offset = "0xB988B0", VA = "0x180B998B0")]
	public static GameObject SpawnPlayer<T>(T player, GameObject playerPrefab, [Out] CoreNetSpawnPosition point, [Optional] SpawnParams param) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013A1")]
	[Cpp2IlInjected.Address(RVA = "0xB99480", Offset = "0xB98480", VA = "0x180B99480")]
	public static GameObject SpawnPlayer<T>(T player, GameObject playerPrefab, Transform point) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013A2")]
	[Cpp2IlInjected.Address(RVA = "0xB99430", Offset = "0xB98430", VA = "0x180B99430")]
	public static bool RespawnPlayers<T>(GameObject playerPrefab, [Out] CoreNetSpawnPosition[] point, [Optional] SpawnParams param) where T : NetPlayer, new()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60013A3")]
	[Cpp2IlInjected.Address(RVA = "0xB99450", Offset = "0xB98450", VA = "0x180B99450")]
	public static bool RespawnPlayers<T>(List<T> players, GameObject playerPrefab, [Out] CoreNetSpawnPosition[] point, [Optional] SpawnParams param) where T : NetPlayer, new()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60013A4")]
	[Cpp2IlInjected.Address(RVA = "0xB98FF0", Offset = "0xB97FF0", VA = "0x180B98FF0")]
	public static GameObject RespawnPlayer<T>(T player, GameObject playerPrefab, [Out] CoreNetSpawnPosition point, [Optional] SpawnParams param) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013A5")]
	[Cpp2IlInjected.Address(RVA = "0xB98DE0", Offset = "0xB97DE0", VA = "0x180B98DE0")]
	public static void Remove<T>(string key, int connectionId) where T : NetConnectionAssociation, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013A6")]
	[Cpp2IlInjected.Address(RVA = "0xB98B70", Offset = "0xB97B70", VA = "0x180B98B70")]
	private static GameObject InstantiateServerPlayer<T>(T player, GameObject playerPrefab, [Out] CoreNetSpawnPosition spawnPoint, [Optional] SpawnParams spawnParams)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013A7")]
	[Cpp2IlInjected.Address(RVA = "0xB989B0", Offset = "0xB979B0", VA = "0x180B989B0")]
	private static GameObject InstantiateServerPlayer<T>(T player, GameObject playerPrefab, Transform spawnPoint)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013A8")]
	[Cpp2IlInjected.Address(RVA = "0x48C550", Offset = "0x48B550", VA = "0x18048C550")]
	public static string GetNetStringItem(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60013A9")]
	[Cpp2IlInjected.Address(RVA = "0x48C5D0", Offset = "0x48B5D0", VA = "0x18048C5D0")]
	public static void LogDebugMessageInfo(string message, params object[] data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013AA")]
	[Cpp2IlInjected.Address(RVA = "0x48C670", Offset = "0x48B670", VA = "0x18048C670")]
	public static void LogDebugMessageAlways(string message, params object[] data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013AB")]
	[Cpp2IlInjected.Address(RVA = "0x48C710", Offset = "0x48B710", VA = "0x18048C710")]
	public static void LogDebugMessageWarn(string message, params object[] data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013AC")]
	[Cpp2IlInjected.Address(RVA = "0x48C7B0", Offset = "0x48B7B0", VA = "0x18048C7B0")]
	public static void LogDebugMessageErro(string message, params object[] data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013AD")]
	[Cpp2IlInjected.Address(RVA = "0x48C850", Offset = "0x48B850", VA = "0x18048C850")]
	public static void LogDebugMessageExc(string message, Exception exc, params object[] data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013AE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public static void LogDebugMessage(string message, params object[] data)
	{
	}
}
