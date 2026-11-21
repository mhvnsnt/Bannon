using Cpp2IlInjected;
using GB.Networking.Objects;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x200067A")]
public abstract class CompleteTracker
{
	[Cpp2IlInjected.Token(Token = "0x6002712")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract int Completed(NetBeast beast);

	[Cpp2IlInjected.Token(Token = "0x6002713")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "5")]
	public virtual bool Completed(NetBeast beast, ObjectivePart checking)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002714")]
	[Cpp2IlInjected.Address(Slot = "6")]
	public abstract int CompleteFor(NetBeast beast, ObjectivePart complete);

	[Cpp2IlInjected.Token(Token = "0x6002715")]
	[Cpp2IlInjected.Address(Slot = "7")]
	public abstract int RetractFor(NetBeast beast, ObjectivePart remove);

	[Cpp2IlInjected.Token(Token = "0x6002716")]
	[Cpp2IlInjected.Address(Slot = "8")]
	public abstract void Award(NetBeast beast, string achievement);

	[Cpp2IlInjected.Token(Token = "0x6002717")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	protected CompleteTracker()
	{
	}
}
