using Cpp2IlInjected;
using GB.Networking.Objects;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x200067E")]
public class CompleteTrackerGame : CompleteTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002175")]
	private int _tracker;

	[Cpp2IlInjected.Token(Token = "0x6002723")]
	[Cpp2IlInjected.Address(RVA = "0x3DE4C0", Offset = "0x3DD4C0", VA = "0x1803DE4C0", Slot = "4")]
	public override int Completed(NetBeast beast)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002724")]
	[Cpp2IlInjected.Address(RVA = "0x607070", Offset = "0x606070", VA = "0x180607070", Slot = "6")]
	public override int CompleteFor(NetBeast beast, ObjectivePart complete)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002725")]
	[Cpp2IlInjected.Address(RVA = "0x607080", Offset = "0x606080", VA = "0x180607080", Slot = "7")]
	public override int RetractFor(NetBeast beast, ObjectivePart remove)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002726")]
	[Cpp2IlInjected.Address(RVA = "0x607090", Offset = "0x606090", VA = "0x180607090", Slot = "8")]
	public override void Award(NetBeast beast, string achievement)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002727")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public CompleteTrackerGame()
	{
	}
}
