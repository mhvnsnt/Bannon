using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Networking.Objects;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x2000681")]
public class CompleteTrackerGangTargeted : CompleteTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002179")]
	private Dictionary<int, List<ObjectivePart>> _tracker;

	[Cpp2IlInjected.Token(Token = "0x600272F")]
	[Cpp2IlInjected.Address(RVA = "0x607840", Offset = "0x606840", VA = "0x180607840", Slot = "4")]
	public override int Completed(NetBeast beast)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002730")]
	[Cpp2IlInjected.Address(RVA = "0x607900", Offset = "0x606900", VA = "0x180607900", Slot = "5")]
	public override bool Completed(NetBeast beast, ObjectivePart checking)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002731")]
	[Cpp2IlInjected.Address(RVA = "0x607A10", Offset = "0x606A10", VA = "0x180607A10", Slot = "6")]
	public override int CompleteFor(NetBeast beast, ObjectivePart complete)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002732")]
	[Cpp2IlInjected.Address(RVA = "0x607C00", Offset = "0x606C00", VA = "0x180607C00", Slot = "7")]
	public override int RetractFor(NetBeast beast, ObjectivePart remove)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002733")]
	[Cpp2IlInjected.Address(RVA = "0x607D10", Offset = "0x606D10", VA = "0x180607D10", Slot = "8")]
	public override void Award(NetBeast beast, string achievement)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002734")]
	[Cpp2IlInjected.Address(RVA = "0x607E80", Offset = "0x606E80", VA = "0x180607E80")]
	public CompleteTrackerGangTargeted()
	{
	}
}
