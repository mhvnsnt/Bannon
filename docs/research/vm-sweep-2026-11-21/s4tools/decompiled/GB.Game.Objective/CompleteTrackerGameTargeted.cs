using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Networking.Objects;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x2000682")]
public class CompleteTrackerGameTargeted : CompleteTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400217A")]
	private List<ObjectivePart> _tracker;

	[Cpp2IlInjected.Token(Token = "0x6002735")]
	[Cpp2IlInjected.Address(RVA = "0x607F10", Offset = "0x606F10", VA = "0x180607F10", Slot = "4")]
	public override int Completed(NetBeast beast)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002736")]
	[Cpp2IlInjected.Address(RVA = "0x607F50", Offset = "0x606F50", VA = "0x180607F50", Slot = "5")]
	public override bool Completed(NetBeast beast, ObjectivePart checking)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002737")]
	[Cpp2IlInjected.Address(RVA = "0x607FE0", Offset = "0x606FE0", VA = "0x180607FE0", Slot = "6")]
	public override int CompleteFor(NetBeast beast, ObjectivePart complete)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002738")]
	[Cpp2IlInjected.Address(RVA = "0x608090", Offset = "0x607090", VA = "0x180608090", Slot = "7")]
	public override int RetractFor(NetBeast beast, ObjectivePart remove)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002739")]
	[Cpp2IlInjected.Address(RVA = "0x608100", Offset = "0x607100", VA = "0x180608100", Slot = "8")]
	public override void Award(NetBeast beast, string achievement)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600273A")]
	[Cpp2IlInjected.Address(RVA = "0x608200", Offset = "0x607200", VA = "0x180608200")]
	public CompleteTrackerGameTargeted()
	{
	}
}
