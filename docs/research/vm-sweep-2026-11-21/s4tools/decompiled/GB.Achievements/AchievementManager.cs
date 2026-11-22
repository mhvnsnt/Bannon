using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Achievements;

[Cpp2IlInjected.Token(Token = "0x20007FB")]
public abstract class AchievementManager : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x60030FE")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract void AddPostCondition(PostCondition cond);

	[Cpp2IlInjected.Token(Token = "0x60030FF")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract void CheckAllConditionsComplete(AchievementCondition lastTrigger, Actor triggeringBeast);

	[Cpp2IlInjected.Token(Token = "0x6003100")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected AchievementManager()
	{
	}
}
