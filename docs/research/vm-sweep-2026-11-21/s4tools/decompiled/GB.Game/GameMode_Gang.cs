using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Objects;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x2000615")]
public class GameMode_Gang : GameMode
{
	[Cpp2IlInjected.Token(Token = "0x4001F7E")]
	public const string ID = "gang";

	[Cpp2IlInjected.Token(Token = "0x60024F1")]
	[Cpp2IlInjected.Address(RVA = "0x5DF760", Offset = "0x5DE760", VA = "0x1805DF760", Slot = "5")]
	public override string GetID()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024F2")]
	[Cpp2IlInjected.Address(RVA = "0x5DF790", Offset = "0x5DE790", VA = "0x1805DF790")]
	public GameMode_Gang()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024F3")]
	[Cpp2IlInjected.Address(RVA = "0x5D7960", Offset = "0x5D6960", VA = "0x1805D7960", Slot = "20")]
	public override void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024F4")]
	[Cpp2IlInjected.Address(RVA = "0x5DF830", Offset = "0x5DE830", VA = "0x1805DF830", Slot = "26")]
	public override bool IsGameValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024F5")]
	[Cpp2IlInjected.Address(RVA = "0x5DF890", Offset = "0x5DE890", VA = "0x1805DF890", Slot = "15")]
	public override void SetupGangIDsForOnlineSession(int totalPlayers, bool privateGame)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024F6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "24")]
	public override void EndRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024F7")]
	[Cpp2IlInjected.Address(RVA = "0x5DF930", Offset = "0x5DE930", VA = "0x1805DF930", Slot = "25")]
	public override bool IsRoundOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60024F8")]
	[Cpp2IlInjected.Address(RVA = "0x5DF9B0", Offset = "0x5DE9B0", VA = "0x1805DF9B0", Slot = "33")]
	public override List<NetGang> GetRoundWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60024F9")]
	[Cpp2IlInjected.Address(RVA = "0x5DFAF0", Offset = "0x5DEAF0", VA = "0x1805DFAF0", Slot = "12")]
	public override void SendRoundOverMessage(bool mapComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024FA")]
	[Cpp2IlInjected.Address(RVA = "0x5DFE70", Offset = "0x5DEE70", VA = "0x1805DFE70", Slot = "31")]
	public override void OnBeastDeath(NetBeast beast, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024FB")]
	[Cpp2IlInjected.Address(RVA = "0x5E0010", Offset = "0x5DF010", VA = "0x1805E0010", Slot = "30")]
	public override void HandleScore()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60024FC")]
	[Cpp2IlInjected.Address(RVA = "0x5E01F0", Offset = "0x5DF1F0", VA = "0x1805E01F0", Slot = "35")]
	protected override bool GameWinnerFilter(NetGang gang)
	{
		return default(bool);
	}
}
