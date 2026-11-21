using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Networking.Objects;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x200067B")]
public class CompleteTrackerSolo : CompleteTracker
{
	[Cpp2IlInjected.Token(Token = "0x200067C")]
	private struct Tracker
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002172")]
		public int connection;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4002173")]
		public int controller;

		[Cpp2IlInjected.Token(Token = "0x600271D")]
		[Cpp2IlInjected.Address(RVA = "0x3E16D0", Offset = "0x3E06D0", VA = "0x1803E16D0")]
		public Tracker(int conn, int cont)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002171")]
	private Dictionary<Tracker, int> _tracker;

	[Cpp2IlInjected.Token(Token = "0x6002718")]
	[Cpp2IlInjected.Address(RVA = "0x606720", Offset = "0x605720", VA = "0x180606720", Slot = "4")]
	public override int Completed(NetBeast beast)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002719")]
	[Cpp2IlInjected.Address(RVA = "0x6067D0", Offset = "0x6057D0", VA = "0x1806067D0", Slot = "6")]
	public override int CompleteFor(NetBeast beast, ObjectivePart complete)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600271A")]
	[Cpp2IlInjected.Address(RVA = "0x606920", Offset = "0x605920", VA = "0x180606920", Slot = "7")]
	public override int RetractFor(NetBeast beast, ObjectivePart remove)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600271B")]
	[Cpp2IlInjected.Address(RVA = "0x606A50", Offset = "0x605A50", VA = "0x180606A50", Slot = "8")]
	public override void Award(NetBeast beast, string achievement)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600271C")]
	[Cpp2IlInjected.Address(RVA = "0x606B40", Offset = "0x605B40", VA = "0x180606B40")]
	public CompleteTrackerSolo()
	{
	}
}
