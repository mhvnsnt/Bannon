using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Achievements;

[Cpp2IlInjected.Token(Token = "0x20007FA")]
public class AchievementBreakDetector : AchievementManager
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400288E")]
	[SerializeField]
	private string RelatedAchievementName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400288F")]
	[Tooltip("Break groups referenced by this achievement")]
	[SerializeField]
	private CompositeBreak[] ReferencedBreakDetectGroups;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002890")]
	[Tooltip("Number of referenced break groups that must be satisfied for the achievement to trigger")]
	[SerializeField]
	private int GroupCompletionsRequired;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002891")]
	[SerializeField]
	private List<PostCondition> PostBreakConditions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002892")]
	private int receivedPositiveConditions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4002893")]
	private int _numGroupCompleted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002894")]
	private bool _groupCompleted;

	[Cpp2IlInjected.Token(Token = "0x60030F7")]
	[Cpp2IlInjected.Address(RVA = "0x6E2FF0", Offset = "0x6E1FF0", VA = "0x1806E2FF0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030F8")]
	[Cpp2IlInjected.Address(RVA = "0x6E31D0", Offset = "0x6E21D0", VA = "0x1806E31D0")]
	public void AlertGroupCompleted(CompositeBreak composite, Actor breakingBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030F9")]
	[Cpp2IlInjected.Address(RVA = "0x6E3370", Offset = "0x6E2370", VA = "0x1806E3370")]
	public void OnCompositeComplete(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030FA")]
	[Cpp2IlInjected.Address(RVA = "0x6E3720", Offset = "0x6E2720", VA = "0x1806E3720")]
	public void ReceivePostConditionStatus(bool status, Actor beastRef)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030FB")]
	[Cpp2IlInjected.Address(RVA = "0x6E37B0", Offset = "0x6E27B0", VA = "0x1806E37B0", Slot = "4")]
	public override void AddPostCondition(PostCondition cond)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030FC")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public override void CheckAllConditionsComplete(AchievementCondition lastTrigger, Actor triggeringBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030FD")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public AchievementBreakDetector()
	{
	}
}
