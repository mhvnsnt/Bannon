using System.Collections.Generic;
using System.Runtime.InteropServices;
using CoreNet.Components.Server;
using CoreNet.Utils;
using Cpp2IlInjected;
using GB.Networking.Objects;
using GB.Networking.Utils.Spawn;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.Networking.Components.Server;

[Cpp2IlInjected.Token(Token = "0x2000888")]
public class GBServerSpawnManager : NetServerSpawnManager
{
	[Cpp2IlInjected.Token(Token = "0x4002A4E")]
	public static string PATTERN_FILE;

	[Cpp2IlInjected.Token(Token = "0x4002A4F")]
	private static List<GBSpawnPoint> _spawnPoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A50")]
	private SpawnPatternCarrier _spawnInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002A51")]
	private SpawnPatternCarrier.Pattern _activePattern;

	[Cpp2IlInjected.Token(Token = "0x6003422")]
	[Cpp2IlInjected.Address(RVA = "0x715BC0", Offset = "0x714BC0", VA = "0x180715BC0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003423")]
	[Cpp2IlInjected.Address(RVA = "0x715C50", Offset = "0x714C50", VA = "0x180715C50")]
	public static void Register(GBSpawnPoint point)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003424")]
	[Cpp2IlInjected.Address(RVA = "0x715D10", Offset = "0x714D10", VA = "0x180715D10")]
	public static void Unregister(GBSpawnPoint point)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003425")]
	[Cpp2IlInjected.Address(RVA = "0x715D90", Offset = "0x714D90", VA = "0x180715D90")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003426")]
	[Cpp2IlInjected.Address(RVA = "0x715E90", Offset = "0x714E90", VA = "0x180715E90")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003427")]
	[Cpp2IlInjected.Address(RVA = "0x715F30", Offset = "0x714F30", VA = "0x180715F30")]
	private void SceneManager_activeSceneChanged(Scene arg0, Scene arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003428")]
	[Cpp2IlInjected.Address(RVA = "0x715FC0", Offset = "0x714FC0", VA = "0x180715FC0")]
	public void PrepSpawnLayout(List<NetBeast> players)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003429")]
	[Cpp2IlInjected.Address(RVA = "0xB627B0", Offset = "0xB617B0", VA = "0x180B627B0", Slot = "4")]
	public override CoreNetSpawnPosition RetrieveSpawnPointForPlayer<T>(T player, SpawnParams parameters)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600342A")]
	[Cpp2IlInjected.Address(RVA = "0x716820", Offset = "0x715820", VA = "0x180716820", Slot = "5")]
	public override CoreNetSpawnPosition[] RetrieveAllSpawnPoints(SpawnParams parameters)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600342B")]
	[Cpp2IlInjected.Address(RVA = "0xB62110", Offset = "0xB61110", VA = "0x180B62110")]
	public static CoreNetSpawnPosition GetSpawnPoint<T>(T player, SpawnParams parameters)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600342C")]
	[Cpp2IlInjected.Address(RVA = "0x716900", Offset = "0x715900", VA = "0x180716900")]
	public static IEnumerable<GBSpawnPoint> GetMatchingPoints(SpawnParams parameters, bool overrideFree, [Out] GBSpawnPoint.SpawnPointTypes type)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600342D")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBServerSpawnManager()
	{
	}
}
