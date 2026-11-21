using System;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Achievements;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20007F7")]
public class AchievementTrigger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002881")]
	[SerializeField]
	[Tooltip("The trigger condition of this trigger - NOTE: HOLD TRIGGERS NOT SUPPORTED FOR ACHIEVEMENTS YET")]
	private AchievementTriggerType TriggerType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002882")]
	[SerializeField]
	[Tooltip("The trigger collider to listen to")]
	private Collider TriggerCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002883")]
	[SerializeField]
	[Tooltip("collection of trigger colliders to listen to, if this is not 0 'TriggerCollider' will not be used")]
	private Collider[] TriggerColliders;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002884")]
	[SerializeField]
	[Tooltip("Unique game object to listen for collisions on. Ignored if trigger type does not require a unique object.")]
	private GameObject TriggerListenObj;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002885")]
	[Tooltip("Particular beast body part to listen on. Ignored if the trigger type does not require a particular body part")]
	[SerializeField]
	private BodyEnum[] ActorListenPart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002886")]
	[Tooltip("The period of time it takes this trigger to 'unset' itself. A value of -1 means the trigger will never unset.")]
	[SerializeField]
	private float TriggerCancelTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4002887")]
	[SerializeField]
	[Tooltip("Whether the beast in question must be alive to trigger this achievement")]
	private bool AliveBeastsOnly;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3D")]
	[Cpp2IlInjected.Token(Token = "0x4002888")]
	private bool _isLastTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002889")]
	private AchievementTriggerDetector _parentTrig;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400288A")]
	private TriggerBeastTracker[] beastTrackers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400288B")]
	private float _lastTriggerTime;

	[Cpp2IlInjected.Token(Token = "0x60030E8")]
	[Cpp2IlInjected.Address(RVA = "0x6E0FD0", Offset = "0x6DFFD0", VA = "0x1806E0FD0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030E9")]
	[Cpp2IlInjected.Address(RVA = "0x6E1220", Offset = "0x6E0220", VA = "0x1806E1220")]
	public void Init(AchievementTriggerDetector handler, bool isLast = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030EA")]
	[Cpp2IlInjected.Address(RVA = "0x6E1D60", Offset = "0x6E0D60", VA = "0x1806E1D60")]
	private void OnNetRoundOrganiserStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030EB")]
	[Cpp2IlInjected.Address(RVA = "0x6E1EE0", Offset = "0x6E0EE0", VA = "0x1806E1EE0")]
	private void SetupBeastTracking()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030EC")]
	[Cpp2IlInjected.Address(RVA = "0x6E2300", Offset = "0x6E1300", VA = "0x1806E2300")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030ED")]
	[Cpp2IlInjected.Address(RVA = "0x6E2410", Offset = "0x6E1410", VA = "0x1806E2410")]
	public bool IsActive()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60030EE")]
	[Cpp2IlInjected.Address(RVA = "0x6E24D0", Offset = "0x6E14D0", VA = "0x1806E24D0")]
	public bool IsActive(Actor beastRef)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60030EF")]
	[Cpp2IlInjected.Address(RVA = "0x6E2820", Offset = "0x6E1820", VA = "0x1806E2820")]
	private void OnTriggered()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030F0")]
	[Cpp2IlInjected.Address(RVA = "0x6E2900", Offset = "0x6E1900", VA = "0x1806E2900")]
	private void OnTriggered(Actor beastRef)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030F1")]
	[Cpp2IlInjected.Address(RVA = "0x6E2B90", Offset = "0x6E1B90", VA = "0x1806E2B90")]
	public void AlertBeastFailed(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030F2")]
	[Cpp2IlInjected.Address(RVA = "0x6E2C60", Offset = "0x6E1C60", VA = "0x1806E2C60")]
	public AchievementTrigger()
	{
	}
}
