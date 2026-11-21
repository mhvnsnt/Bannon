using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Networking.Objects;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x200067F")]
public class CompleteTrackerSoloTargeted : CompleteTracker
{
	[Cpp2IlInjected.Token(Token = "0x2000680")]
	private struct Tracker
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002177")]
		public int connection;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4002178")]
		public int controller;

		[Cpp2IlInjected.Token(Token = "0x600272E")]
		[Cpp2IlInjected.Address(RVA = "0x3E16D0", Offset = "0x3E06D0", VA = "0x1803E16D0")]
		public Tracker(int conn, int cont)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002176")]
	private Dictionary<Tracker, List<ObjectivePart>> _tracker;

	[Cpp2IlInjected.Token(Token = "0x6002728")]
	[Cpp2IlInjected.Address(RVA = "0x607190", Offset = "0x606190", VA = "0x180607190", Slot = "4")]
	public override int Completed(NetBeast beast)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002729")]
	[Cpp2IlInjected.Address(RVA = "0x607260", Offset = "0x606260", VA = "0x180607260", Slot = "5")]
	public override bool Completed(NetBeast beast, ObjectivePart checking)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600272A")]
	[Cpp2IlInjected.Address(RVA = "0x607370", Offset = "0x606370", VA = "0x180607370", Slot = "6")]
	public override int CompleteFor(NetBeast beast, ObjectivePart complete)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600272B")]
	[Cpp2IlInjected.Address(RVA = "0x607550", Offset = "0x606550", VA = "0x180607550", Slot = "7")]
	public override int RetractFor(NetBeast beast, ObjectivePart remove)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600272C")]
	[Cpp2IlInjected.Address(RVA = "0x607660", Offset = "0x606660", VA = "0x180607660", Slot = "8")]
	public override void Award(NetBeast beast, string achievement)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600272D")]
	[Cpp2IlInjected.Address(RVA = "0x6077B0", Offset = "0x6067B0", VA = "0x1806077B0")]
	public CompleteTrackerSoloTargeted()
	{
	}
}
