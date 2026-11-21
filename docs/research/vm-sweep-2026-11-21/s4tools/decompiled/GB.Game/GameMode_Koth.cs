using System.Collections.Generic;
using CoreNet.Utils;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Objects;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x2000616")]
public class GameMode_Koth : GameMode
{
	[Cpp2IlInjected.Token(Token = "0x4001F7F")]
	private static int MAX_TEAMS;

	[Cpp2IlInjected.Token(Token = "0x4001F80")]
	public const string ID = "koth";

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001F81")]
	private List<CoreNetSpawnPosition> _usedFlagSpawns;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001F82")]
	private float respawnTimeGap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001F83")]
	private GameModeUtils.RespawnManager _respawnManager;

	[Cpp2IlInjected.Token(Token = "0x60024FD")]
	[Cpp2IlInjected.Address(RVA = "0x5E02B0", Offset = "0x5DF2B0", VA = "0x1805E02B0", Slot = "5")]
	public override string GetID()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024FE")]
	[Cpp2IlInjected.Address(RVA = "0x5E02E0", Offset = "0x5DF2E0", VA = "0x1805E02E0")]
	public GameMode_Koth()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024FF")]
	[Cpp2IlInjected.Address(RVA = "0x5E0400", Offset = "0x5DF400", VA = "0x1805E0400", Slot = "17")]
	protected override void InitBeast(NetBeast pBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002500")]
	[Cpp2IlInjected.Address(RVA = "0x5E0480", Offset = "0x5DF480", VA = "0x1805E0480", Slot = "20")]
	public override void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002501")]
	[Cpp2IlInjected.Address(RVA = "0x5E0520", Offset = "0x5DF520", VA = "0x1805E0520", Slot = "21")]
	public override void InitRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002502")]
	[Cpp2IlInjected.Address(RVA = "0x5E0590", Offset = "0x5DF590", VA = "0x1805E0590")]
	public void SpawnHill(bool start)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002503")]
	[Cpp2IlInjected.Address(RVA = "0x5E0CB0", Offset = "0x5DFCB0", VA = "0x1805E0CB0")]
	private void RespawnKilledHill(TheHill flagKilled)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002504")]
	[Cpp2IlInjected.Address(RVA = "0x5E0CC0", Offset = "0x5DFCC0", VA = "0x1805E0CC0", Slot = "23")]
	public override void StartRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002505")]
	[Cpp2IlInjected.Address(RVA = "0x5E0DD0", Offset = "0x5DFDD0", VA = "0x1805E0DD0", Slot = "26")]
	public override bool IsGameValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002506")]
	[Cpp2IlInjected.Address(RVA = "0x5E0E40", Offset = "0x5DFE40", VA = "0x1805E0E40", Slot = "24")]
	public override void EndRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002507")]
	[Cpp2IlInjected.Address(RVA = "0x5E0FB0", Offset = "0x5DFFB0", VA = "0x1805E0FB0")]
	private void Tick(TheHill hill, Actor hillOwner)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002508")]
	[Cpp2IlInjected.Address(RVA = "0x5E1170", Offset = "0x5E0170", VA = "0x1805E1170", Slot = "25")]
	public override bool IsRoundOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002509")]
	[Cpp2IlInjected.Address(RVA = "0x5DCEF0", Offset = "0x5DBEF0", VA = "0x1805DCEF0", Slot = "33")]
	public override List<NetGang> GetRoundWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600250A")]
	[Cpp2IlInjected.Address(RVA = "0x5DCEF0", Offset = "0x5DBEF0", VA = "0x1805DCEF0", Slot = "34")]
	public override List<NetGang> GetGameWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600250B")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "35")]
	protected override bool GameWinnerFilter(NetGang gang)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600250C")]
	[Cpp2IlInjected.Address(RVA = "0x5E1340", Offset = "0x5E0340", VA = "0x1805E1340", Slot = "31")]
	public override void OnBeastDeath(NetBeast beast, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600250D")]
	[Cpp2IlInjected.Address(RVA = "0x5E1460", Offset = "0x5E0460", VA = "0x1805E1460")]
	private SpawnParams RespawnParams(NetBeast beast)
	{
		return null;
	}
}
