using System.Collections.Generic;
using System.Runtime.InteropServices;
using CS.CorePlatform;
using CoreNet.Model;
using CoreNet.Objects;
using CoreNet.Utils;
using Cpp2IlInjected;
using Femur;
using GB.Gamemodes;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Utils;

[Cpp2IlInjected.Token(Token = "0x2000827")]
public static class GBNetUtils
{
	[Cpp2IlInjected.Token(Token = "0x4002940")]
	public const string PLAYER_PREFAB = "Player";

	[Cpp2IlInjected.Token(Token = "0x4002941")]
	private static NetModel _Model;

	[Cpp2IlInjected.Token(Token = "0x4002942")]
	private static NetMember localMember;

	[Cpp2IlInjected.Token(Token = "0x4002943")]
	private static NetPlatform localPlatform;

	[Cpp2IlInjected.Token(Token = "0x4002944")]
	private static NetChat localChat;

	[Cpp2IlInjected.Token(Token = "0x17000519")]
	public static NetModel Model
	{
		[Cpp2IlInjected.Token(Token = "0x60031EE")]
		[Cpp2IlInjected.Address(RVA = "0x6F0590", Offset = "0x6EF590", VA = "0x1806F0590")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60031ED")]
	[Cpp2IlInjected.Address(RVA = "0x6F0520", Offset = "0x6EF520", VA = "0x1806F0520")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031EF")]
	[Cpp2IlInjected.Address(RVA = "0x6F06F0", Offset = "0x6EF6F0", VA = "0x1806F06F0")]
	public static NetMember GetLocalMember()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60031F0")]
	[Cpp2IlInjected.Address(RVA = "0x6F0950", Offset = "0x6EF950", VA = "0x1806F0950")]
	public static NetPlatform GetLocalPlatform()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60031F1")]
	[Cpp2IlInjected.Address(RVA = "0x6F0A50", Offset = "0x6EFA50", VA = "0x1806F0A50")]
	public static NetChat GetLocalChat()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60031F2")]
	[Cpp2IlInjected.Address(RVA = "0x6F0BC0", Offset = "0x6EFBC0", VA = "0x1806F0BC0")]
	public static NetMember GetMember(NetPlayer player)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60031F3")]
	[Cpp2IlInjected.Address(RVA = "0x6F0CA0", Offset = "0x6EFCA0", VA = "0x1806F0CA0")]
	public static void DisconnectSelf()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031F4")]
	[Cpp2IlInjected.Address(RVA = "0x6F0FA0", Offset = "0x6EFFA0", VA = "0x1806F0FA0")]
	public static void ForceDisconnectSelf()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031F5")]
	[Cpp2IlInjected.Address(RVA = "0x6F12C0", Offset = "0x6F02C0", VA = "0x1806F12C0")]
	public static void AttachInstanceToPlayer(NetworkBehaviour netBehaviour)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031F6")]
	[Cpp2IlInjected.Address(RVA = "0x6F13E0", Offset = "0x6F03E0", VA = "0x1806F13E0")]
	public static bool SpawnPlayers([Out] CoreNetSpawnPosition[] points, [Optional] SpawnParams param)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60031F7")]
	[Cpp2IlInjected.Address(RVA = "0x6F1610", Offset = "0x6F0610", VA = "0x1806F1610")]
	public static GameObject SpawnPlayer(NetBeast beast, [Out] CoreNetSpawnPosition point, [Optional] SpawnParams param)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60031F8")]
	[Cpp2IlInjected.Address(RVA = "0x6F16F0", Offset = "0x6F06F0", VA = "0x1806F16F0")]
	public static GameObject SpawnPlayer(NetBeast beast, Transform point)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60031F9")]
	[Cpp2IlInjected.Address(RVA = "0x6F17C0", Offset = "0x6F07C0", VA = "0x1806F17C0")]
	public static void DestroyBeasts()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031FA")]
	[Cpp2IlInjected.Address(RVA = "0x6F1980", Offset = "0x6F0980", VA = "0x1806F1980")]
	public static bool RespawnPlayers([Out] CoreNetSpawnPosition[] points, [Optional] SpawnParams param)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60031FB")]
	[Cpp2IlInjected.Address(RVA = "0x6F1B90", Offset = "0x6F0B90", VA = "0x1806F1B90")]
	public static GameObject RespawnPlayer(NetBeast player, [Out] CoreNetSpawnPosition point, [Optional] SpawnParams param)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60031FC")]
	[Cpp2IlInjected.Address(RVA = "0x6F1C70", Offset = "0x6F0C70", VA = "0x1806F1C70")]
	private static void DestroyOfflineBeasts()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031FD")]
	[Cpp2IlInjected.Address(RVA = "0x6F1E40", Offset = "0x6F0E40", VA = "0x1806F1E40")]
	private static List<NetBeast> GetRelevantBeasts()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60031FE")]
	[Cpp2IlInjected.Address(RVA = "0x6F1E80", Offset = "0x6F0E80", VA = "0x1806F1E80")]
	public static int GetConnectionPlayerIndex(int connectionID, int controllerID)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60031FF")]
	[Cpp2IlInjected.Address(RVA = "0x6F2060", Offset = "0x6F1060", VA = "0x1806F2060")]
	public static NetPlatform GetPlatformForBeast(NetBeast beast)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003200")]
	[Cpp2IlInjected.Address(RVA = "0x6F2320", Offset = "0x6F1320", VA = "0x1806F2320")]
	public static NetPlatform GetPlatform(NetworkConnection conn)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003201")]
	[Cpp2IlInjected.Address(RVA = "0x6F2420", Offset = "0x6F1420", VA = "0x1806F2420")]
	public static NetPlatform GetPlatform(int connID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003202")]
	[Cpp2IlInjected.Address(RVA = "0x6F2520", Offset = "0x6F1520", VA = "0x1806F2520")]
	public static NetChat GetChat(int connID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003203")]
	[Cpp2IlInjected.Address(RVA = "0x6F2620", Offset = "0x6F1620", VA = "0x1806F2620")]
	public static List<NetPlatform> GetPlatforms()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003204")]
	[Cpp2IlInjected.Address(RVA = "0x6F2680", Offset = "0x6F1680", VA = "0x1806F2680")]
	public static List<NetChat> GetChats()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003205")]
	[Cpp2IlInjected.Address(RVA = "0x6F26E0", Offset = "0x6F16E0", VA = "0x1806F26E0")]
	public static NetPlatform GetPlatform(BaseUserInfo platform)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003206")]
	[Cpp2IlInjected.Address(RVA = "0x6F2880", Offset = "0x6F1880", VA = "0x1806F2880")]
	public static NetChat GetChat(BaseUserInfo platform)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003207")]
	[Cpp2IlInjected.Address(RVA = "0x6F28D0", Offset = "0x6F18D0", VA = "0x1806F28D0")]
	public static NetPlatform GetPlatformForMember(NetMember member)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003208")]
	[Cpp2IlInjected.Address(RVA = "0x6F29F0", Offset = "0x6F19F0", VA = "0x1806F29F0")]
	public static NetPlatform GetPlatformForBeast(BaseUserInfo user)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003209")]
	[Cpp2IlInjected.Address(RVA = "0x6F2A50", Offset = "0x6F1A50", VA = "0x1806F2A50")]
	public static NetMember GetMemberForPlatform(BaseUserInfo platform)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600320A")]
	[Cpp2IlInjected.Address(RVA = "0x6F2BE0", Offset = "0x6F1BE0", VA = "0x1806F2BE0")]
	public static List<NetBeast> GetBeastsForPlatform(NetPlatform platform)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600320B")]
	[Cpp2IlInjected.Address(RVA = "0x6F2C40", Offset = "0x6F1C40", VA = "0x1806F2C40")]
	public static NetBeast GetBeastForActor(Actor actor)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600320C")]
	[Cpp2IlInjected.Address(RVA = "0x6F2CA0", Offset = "0x6F1CA0", VA = "0x1806F2CA0")]
	public static Actor GetActor(int playerID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600320D")]
	[Cpp2IlInjected.Address(RVA = "0x6F2D50", Offset = "0x6F1D50", VA = "0x1806F2D50")]
	public static string GetFriendlyPlatformName(NetPlatform platform, int controllerID, int lengthLimiter = -1)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600320E")]
	[Cpp2IlInjected.Address(RVA = "0x6F2FF0", Offset = "0x6F1FF0", VA = "0x1806F2FF0")]
	public static List<NetBeast> GetBeastsInGang(int gangId, bool onlyAlive = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600320F")]
	[Cpp2IlInjected.Address(RVA = "0x6F3160", Offset = "0x6F2160", VA = "0x1806F3160")]
	public static List<NetBeast> GetAllBeasts(bool onlyAlive = false, bool onlyPlayers = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003210")]
	[Cpp2IlInjected.Address(RVA = "0x6F32D0", Offset = "0x6F22D0", VA = "0x1806F32D0")]
	public static List<NetBeast> GetAllAIBeasts(bool onlyAlive = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003211")]
	[Cpp2IlInjected.Address(RVA = "0x6F3440", Offset = "0x6F2440", VA = "0x1806F3440")]
	public static List<NetBeast> GetAllAIBeastsFree()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003212")]
	[Cpp2IlInjected.Address(RVA = "0x6F35F0", Offset = "0x6F25F0", VA = "0x1806F35F0")]
	public static void SetGangPlayersToGameOver(int gangId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003213")]
	[Cpp2IlInjected.Address(RVA = "0x6F3810", Offset = "0x6F2810", VA = "0x1806F3810")]
	public static List<int> GetActiveGangIDs()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003214")]
	[Cpp2IlInjected.Address(RVA = "0x6F3880", Offset = "0x6F2880", VA = "0x1806F3880")]
	public static void GetActiveGangIDs(List<int> gangIds)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003215")]
	[Cpp2IlInjected.Address(RVA = "0x6F39D0", Offset = "0x6F29D0", VA = "0x1806F39D0")]
	public static NetGang GetGangByID(int id, bool createIfNotFound = true)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003216")]
	[Cpp2IlInjected.Address(RVA = "0x6F3DA0", Offset = "0x6F2DA0", VA = "0x1806F3DA0")]
	private static Color GetGangColour(int gangId)
	{
		return default(Color);
	}

	[Cpp2IlInjected.Token(Token = "0x6003217")]
	[Cpp2IlInjected.Address(RVA = "0x6F3E10", Offset = "0x6F2E10", VA = "0x1806F3E10")]
	public static void SetBeastsGang(NetBeast[] beasts)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003218")]
	[Cpp2IlInjected.Address(RVA = "0x6F4090", Offset = "0x6F3090", VA = "0x1806F4090")]
	public static void SetBeastsGang(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003219")]
	[Cpp2IlInjected.Address(RVA = "0x6F42B0", Offset = "0x6F32B0", VA = "0x1806F42B0")]
	public static void RemoveBeastFromGang(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600321A")]
	[Cpp2IlInjected.Address(RVA = "0x6F45A0", Offset = "0x6F35A0", VA = "0x1806F45A0")]
	public static bool SetGangMapScore(int gangId, int newScore)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600321B")]
	[Cpp2IlInjected.Address(RVA = "0x6F4630", Offset = "0x6F3630", VA = "0x1806F4630")]
	public static int GetGangMapScore(int gangId)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600321C")]
	[Cpp2IlInjected.Address(RVA = "0x6F4660", Offset = "0x6F3660", VA = "0x1806F4660")]
	public static bool SetGangPlaylistScore(int gangId, int newScore)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600321D")]
	[Cpp2IlInjected.Address(RVA = "0x6F46F0", Offset = "0x6F36F0", VA = "0x1806F46F0")]
	public static void ResetGangScores()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600321E")]
	[Cpp2IlInjected.Address(RVA = "0x6F48D0", Offset = "0x6F38D0", VA = "0x1806F48D0")]
	public static int GetGangPlaylistScore(int gangId)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600321F")]
	[Cpp2IlInjected.Address(RVA = "0xB61ED0", Offset = "0xB60ED0", VA = "0x180B61ED0")]
	public static T GetAI<T>(int aiControllerId) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003220")]
	[Cpp2IlInjected.Address(RVA = "0xB61FE0", Offset = "0xB60FE0", VA = "0x180B61FE0")]
	public static T GetAI<T>(NetworkInstanceId netId) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003221")]
	[Cpp2IlInjected.Address(RVA = "0x6F4900", Offset = "0x6F3900", VA = "0x1806F4900")]
	public static List<NetBeast> GetParticipatingPlayers(bool includeAI = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003222")]
	[Cpp2IlInjected.Address(RVA = "0x6F4A20", Offset = "0x6F3A20", VA = "0x1806F4A20")]
	public static GameModeEnum GetCurrentMode()
	{
		return default(GameModeEnum);
	}

	[Cpp2IlInjected.Token(Token = "0x6003223")]
	[Cpp2IlInjected.Address(RVA = "0x6F4D90", Offset = "0x6F3D90", VA = "0x1806F4D90")]
	public static void FloodActorDigitalInput(string input, bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003224")]
	[Cpp2IlInjected.Address(RVA = "0x6F4ED0", Offset = "0x6F3ED0", VA = "0x1806F4ED0")]
	public static void FloodActorAnalogueInput(string input, float value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003225")]
	[Cpp2IlInjected.Address(RVA = "0x6F4FF0", Offset = "0x6F3FF0", VA = "0x1806F4FF0")]
	public static void LockActorInputs()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003226")]
	[Cpp2IlInjected.Address(RVA = "0x6F51E0", Offset = "0x6F41E0", VA = "0x1806F51E0")]
	public static void FlushActorInputs()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003227")]
	[Cpp2IlInjected.Address(RVA = "0x6F52F0", Offset = "0x6F42F0", VA = "0x1806F52F0")]
	public static void UnlockActorInputs()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003228")]
	[Cpp2IlInjected.Address(RVA = "0x6F54E0", Offset = "0x6F44E0", VA = "0x1806F54E0")]
	public static bool PlayersFullySetup()
	{
		return default(bool);
	}
}
