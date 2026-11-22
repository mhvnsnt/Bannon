using System.Collections.Generic;
using CoreNet.Utils;
using Cpp2IlInjected;
using Femur;
using GB.Gamemodes.CTF;
using GB.Networking.Objects;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x200060E")]
public class GameMode_CTF : GameMode
{
	[Cpp2IlInjected.Token(Token = "0x4001F60")]
	public const string ID = "ctf";

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001F61")]
	private List<CoreNetSpawnPosition> usedSpawns;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001F62")]
	private float respawnTimeGap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001F63")]
	private GameModeUtils.RespawnManager _respawnManager;

	[Cpp2IlInjected.Token(Token = "0x60024AC")]
	[Cpp2IlInjected.Address(RVA = "0x5DBB50", Offset = "0x5DAB50", VA = "0x1805DBB50")]
	public GameMode_CTF()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024AD")]
	[Cpp2IlInjected.Address(RVA = "0x5DBC70", Offset = "0x5DAC70", VA = "0x1805DBC70", Slot = "5")]
	public override string GetID()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024AE")]
	[Cpp2IlInjected.Address(RVA = "0x5D7920", Offset = "0x5D6920", VA = "0x1805D7920", Slot = "17")]
	protected override void InitBeast(NetBeast pBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024AF")]
	[Cpp2IlInjected.Address(RVA = "0x5DBCA0", Offset = "0x5DACA0", VA = "0x1805DBCA0", Slot = "20")]
	public override void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024B0")]
	[Cpp2IlInjected.Address(RVA = "0x5DBCE0", Offset = "0x5DACE0", VA = "0x1805DBCE0", Slot = "21")]
	public override void InitRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024B1")]
	[Cpp2IlInjected.Address(RVA = "0x5DBD70", Offset = "0x5DAD70", VA = "0x1805DBD70")]
	public void SpawnFlags(bool start, int count)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024B2")]
	[Cpp2IlInjected.Address(RVA = "0x5DBF70", Offset = "0x5DAF70", VA = "0x1805DBF70")]
	public void SpawnFlag(int gangID, bool start)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024B3")]
	[Cpp2IlInjected.Address(RVA = "0x5DC0D0", Offset = "0x5DB0D0", VA = "0x1805DC0D0")]
	public void SpawnFlag(int gangID, SpawnParams flagSpawnParams)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024B4")]
	[Cpp2IlInjected.Address(RVA = "0x5DC740", Offset = "0x5DB740", VA = "0x1805DC740")]
	private void RespawnKilledFlag(Flag flagKilled)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024B5")]
	[Cpp2IlInjected.Address(RVA = "0x5DC770", Offset = "0x5DB770", VA = "0x1805DC770", Slot = "23")]
	public override void StartRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024B6")]
	[Cpp2IlInjected.Address(RVA = "0x5DC8E0", Offset = "0x5DB8E0", VA = "0x1805DC8E0", Slot = "26")]
	public override bool IsGameValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024B7")]
	[Cpp2IlInjected.Address(RVA = "0x5DC950", Offset = "0x5DB950", VA = "0x1805DC950", Slot = "24")]
	public override void EndRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024B8")]
	[Cpp2IlInjected.Address(RVA = "0x5DCBC0", Offset = "0x5DBBC0", VA = "0x1805DCBC0")]
	private void FlagCapture(FlagCapturePoint flagCP, Flag flag)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024B9")]
	[Cpp2IlInjected.Address(RVA = "0x5DCD20", Offset = "0x5DBD20", VA = "0x1805DCD20", Slot = "25")]
	public override bool IsRoundOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024BA")]
	[Cpp2IlInjected.Address(RVA = "0x5DCEF0", Offset = "0x5DBEF0", VA = "0x1805DCEF0", Slot = "33")]
	public override List<NetGang> GetRoundWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024BB")]
	[Cpp2IlInjected.Address(RVA = "0x5DCEF0", Offset = "0x5DBEF0", VA = "0x1805DCEF0", Slot = "34")]
	public override List<NetGang> GetGameWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024BC")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "35")]
	protected override bool GameWinnerFilter(NetGang gang)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024BD")]
	[Cpp2IlInjected.Address(RVA = "0x5DCF00", Offset = "0x5DBF00", VA = "0x1805DCF00", Slot = "31")]
	public override void OnBeastDeath(NetBeast beast, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024BE")]
	[Cpp2IlInjected.Address(RVA = "0x5DD020", Offset = "0x5DC020", VA = "0x1805DD020")]
	private SpawnParams RespawnParams(NetBeast beast)
	{
		return null;
	}
}
