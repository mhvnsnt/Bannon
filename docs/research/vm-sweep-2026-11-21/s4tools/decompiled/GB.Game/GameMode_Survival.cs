using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Objects;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x200061D")]
public class GameMode_Survival : GameMode
{
	[Cpp2IlInjected.Token(Token = "0x4001FAA")]
	public const string ID = "melee";

	[Cpp2IlInjected.Token(Token = "0x6002536")]
	[Cpp2IlInjected.Address(RVA = "0x5E46D0", Offset = "0x5E36D0", VA = "0x1805E46D0", Slot = "5")]
	public override string GetID()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002537")]
	[Cpp2IlInjected.Address(RVA = "0x5E4700", Offset = "0x5E3700", VA = "0x1805E4700")]
	public GameMode_Survival()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002538")]
	[Cpp2IlInjected.Address(RVA = "0x5D7960", Offset = "0x5D6960", VA = "0x1805D7960", Slot = "20")]
	public override void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002539")]
	[Cpp2IlInjected.Address(RVA = "0x5E47A0", Offset = "0x5E37A0", VA = "0x1805E47A0", Slot = "26")]
	public override bool IsGameValid()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600253A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "24")]
	public override void EndRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600253B")]
	[Cpp2IlInjected.Address(RVA = "0x5E4810", Offset = "0x5E3810", VA = "0x1805E4810", Slot = "25")]
	public override bool IsRoundOver()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600253C")]
	[Cpp2IlInjected.Address(RVA = "0x5E4890", Offset = "0x5E3890", VA = "0x1805E4890", Slot = "30")]
	public override void HandleScore()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600253D")]
	[Cpp2IlInjected.Address(RVA = "0x5E4A70", Offset = "0x5E3A70", VA = "0x1805E4A70", Slot = "33")]
	public override List<NetGang> GetRoundWinners()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600253E")]
	[Cpp2IlInjected.Address(RVA = "0x5E4BB0", Offset = "0x5E3BB0", VA = "0x1805E4BB0", Slot = "12")]
	public override void SendRoundOverMessage(bool mapComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600253F")]
	[Cpp2IlInjected.Address(RVA = "0x5E5090", Offset = "0x5E4090", VA = "0x1805E5090", Slot = "31")]
	public override void OnBeastDeath(NetBeast beast, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002540")]
	[Cpp2IlInjected.Address(RVA = "0x5E5230", Offset = "0x5E4230", VA = "0x1805E5230", Slot = "35")]
	protected override bool GameWinnerFilter(NetGang gang)
	{
		return default(bool);
	}
}
