using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Achievements;

[Cpp2IlInjected.Token(Token = "0x20007FC")]
public class AchievementTriggerDetector : AchievementManager
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002895")]
	[Tooltip("The JSON-friendly name for this achievement")]
	[SerializeField]
	private string RelatedAchievementName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002896")]
	[SerializeField]
	private AchievementTrigger[] TriggerRequirements;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002897")]
	[Tooltip("Whether the order the triggers are activated in matters towards achievement progress")]
	[SerializeField]
	private bool OrderImportant;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4002898")]
	[SerializeField]
	[Tooltip("How many of the assigned elements must trigger for this achievement to be unlocked. \r\nFor most 'OrderImportant' triggers, this should be equal to the number of elements.")]
	private int ElementTriggerReqNum;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002899")]
	[SerializeField]
	private List<PostCondition> PostTriggerConditions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400289A")]
	private int receivedPositiveConditions;

	[Cpp2IlInjected.Token(Token = "0x6003101")]
	[Cpp2IlInjected.Address(RVA = "0x6E3800", Offset = "0x6E2800", VA = "0x1806E3800")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003102")]
	[Cpp2IlInjected.Address(RVA = "0x6E3A50", Offset = "0x6E2A50", VA = "0x1806E3A50")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003103")]
	[Cpp2IlInjected.Address(RVA = "0x6E3BE0", Offset = "0x6E2BE0", VA = "0x1806E3BE0")]
	public bool OnFinalConditionComplete([Optional] Actor beastRef)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003104")]
	[Cpp2IlInjected.Address(RVA = "0x6E3F00", Offset = "0x6E2F00", VA = "0x1806E3F00")]
	public bool CheckAllowedTrigger(AchievementTrigger trigger, [Optional] Actor beastRef)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003105")]
	[Cpp2IlInjected.Address(RVA = "0x6E4110", Offset = "0x6E3110", VA = "0x1806E4110")]
	private void OnCompositeComplete([Optional] Actor unlockingBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003106")]
	[Cpp2IlInjected.Address(RVA = "0x6E44C0", Offset = "0x6E34C0", VA = "0x1806E44C0")]
	public void ReceivePostConditionStatus(bool status, Actor beastRef)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003107")]
	[Cpp2IlInjected.Address(RVA = "0x6E46A0", Offset = "0x6E36A0", VA = "0x1806E46A0", Slot = "4")]
	public override void AddPostCondition(PostCondition cond)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003108")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public override void CheckAllConditionsComplete(AchievementCondition lastTrigger, Actor triggeringBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003109")]
	[Cpp2IlInjected.Address(RVA = "0x6E46F0", Offset = "0x6E36F0", VA = "0x1806E46F0")]
	public AchievementTriggerDetector()
	{
	}
}
