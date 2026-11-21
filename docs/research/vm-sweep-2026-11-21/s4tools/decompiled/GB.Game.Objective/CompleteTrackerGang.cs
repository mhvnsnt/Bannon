using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Networking.Objects;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x200067D")]
public class CompleteTrackerGang : CompleteTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002174")]
	private Dictionary<int, int> _tracker;

	[Cpp2IlInjected.Token(Token = "0x600271E")]
	[Cpp2IlInjected.Address(RVA = "0x606BD0", Offset = "0x605BD0", VA = "0x180606BD0", Slot = "4")]
	public override int Completed(NetBeast beast)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600271F")]
	[Cpp2IlInjected.Address(RVA = "0x606C70", Offset = "0x605C70", VA = "0x180606C70", Slot = "6")]
	public override int CompleteFor(NetBeast beast, ObjectivePart complete)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002720")]
	[Cpp2IlInjected.Address(RVA = "0x606DB0", Offset = "0x605DB0", VA = "0x180606DB0", Slot = "7")]
	public override int RetractFor(NetBeast beast, ObjectivePart remove)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002721")]
	[Cpp2IlInjected.Address(RVA = "0x606ED0", Offset = "0x605ED0", VA = "0x180606ED0", Slot = "8")]
	public override void Award(NetBeast beast, string achievement)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002722")]
	[Cpp2IlInjected.Address(RVA = "0x606FE0", Offset = "0x605FE0", VA = "0x180606FE0")]
	public CompleteTrackerGang()
	{
	}
}
