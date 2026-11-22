using System.Collections.Generic;
using CoreNet.Utils;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Objects;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x200060D")]
public class GameMode_BigFight : GameMode
{
	[Cpp2IlInjected.Token(Token = "0x4001F5C")]
	public const string ID = "bigfight";

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001F5D")]
	private float respawnTimeGap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001F5E")]
	private GameModeUtils.RespawnManager _respawnManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001F5F")]
	private int _startLives;

	[Cpp2IlInjected.Token(Token = "0x600249C")]
	[Cpp2IlInjected.Address(RVA = "0x5DB1D0", Offset = "0x5DA1D0", VA = "0x1805DB1D0", Slot = "20")]
	public override void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600249D")]
	[Cpp2IlInjected.Address(RVA = "0x5DB210", Offset = "0x5DA210", VA = "0x1805DB210", Slot = "13")]
	public override void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600249E")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "32")]
	public override bool IsGameOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600249F")]
	[Cpp2IlInjected.Address(RVA = "0x5DB240", Offset = "0x5DA240", VA = "0x1805DB240", Slot = "24")]
	public override void EndRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024A0")]
	[Cpp2IlInjected.Address(RVA = "0x5DB280", Offset = "0x5DA280", VA = "0x1805DB280", Slot = "5")]
	public override string GetID()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024A1")]
	[Cpp2IlInjected.Address(RVA = "0x5DB2B0", Offset = "0x5DA2B0", VA = "0x1805DB2B0", Slot = "19")]
	protected override void InitGang(int gangId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024A2")]
	[Cpp2IlInjected.Address(RVA = "0x5DB2C0", Offset = "0x5DA2C0", VA = "0x1805DB2C0", Slot = "33")]
	public override List<NetGang> GetRoundWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024A3")]
	[Cpp2IlInjected.Address(RVA = "0x5DB2C0", Offset = "0x5DA2C0", VA = "0x1805DB2C0", Slot = "34")]
	public override List<NetGang> GetGameWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024A4")]
	[Cpp2IlInjected.Address(RVA = "0x5DB2D0", Offset = "0x5DA2D0", VA = "0x1805DB2D0")]
	private List<NetGang> CheckWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024A5")]
	[Cpp2IlInjected.Address(RVA = "0x5DB490", Offset = "0x5DA490", VA = "0x1805DB490", Slot = "26")]
	public override bool IsGameValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024A6")]
	[Cpp2IlInjected.Address(RVA = "0x5DB4F0", Offset = "0x5DA4F0", VA = "0x1805DB4F0", Slot = "25")]
	public override bool IsRoundOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024A7")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "10")]
	public override bool UseGameTimer()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024A8")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "35")]
	protected override bool GameWinnerFilter(NetGang beast)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024A9")]
	[Cpp2IlInjected.Address(RVA = "0x5DB7B0", Offset = "0x5DA7B0", VA = "0x1805DB7B0", Slot = "31")]
	public override void OnBeastDeath(NetBeast beast, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024AA")]
	[Cpp2IlInjected.Address(RVA = "0x5DB930", Offset = "0x5DA930", VA = "0x1805DB930")]
	private SpawnParams RespawnParams(NetBeast beast)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024AB")]
	[Cpp2IlInjected.Address(RVA = "0x5DBA70", Offset = "0x5DAA70", VA = "0x1805DBA70")]
	public GameMode_BigFight()
	{
	}
}
