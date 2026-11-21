using Cpp2IlInjected;

namespace GB.Achievements;

[Cpp2IlInjected.Token(Token = "0x20007EA")]
public abstract class AchievementCondition
{
	[Cpp2IlInjected.Token(Token = "0x60030B5")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract void Initialise(AchievementManager manager);

	[Cpp2IlInjected.Token(Token = "0x60030B6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	protected AchievementCondition()
	{
	}
}
