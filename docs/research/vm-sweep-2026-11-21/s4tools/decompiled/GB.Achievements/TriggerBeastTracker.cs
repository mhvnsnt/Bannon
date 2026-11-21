using Cpp2IlInjected;
using Femur;

namespace GB.Achievements;

[Cpp2IlInjected.Token(Token = "0x20007F6")]
internal class TriggerBeastTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400287E")]
	public Actor beastRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400287F")]
	public float lastTriggerTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002880")]
	public bool achievementUnlocked;

	[Cpp2IlInjected.Token(Token = "0x60030E7")]
	[Cpp2IlInjected.Address(RVA = "0x6E0FC0", Offset = "0x6DFFC0", VA = "0x1806E0FC0")]
	public TriggerBeastTracker(Actor beast, float startTime)
	{
	}
}
