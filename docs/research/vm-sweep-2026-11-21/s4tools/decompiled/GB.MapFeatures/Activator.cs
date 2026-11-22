using Cpp2IlInjected;
using Femur;
using GB.Achievements;
using UnityEngine;
using UnityEngine.Events;

namespace GB.MapFeatures;

[Cpp2IlInjected.Token(Token = "0x20005A1")]
public class Activator : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001D40")]
	[SerializeField]
	private ActivatorTarget[] Targets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001D41")]
	[SerializeField]
	private AchievementTriggerType ActivationType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001D42")]
	[SerializeField]
	private UnityEvent ActivationActions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001D43")]
	[SerializeField]
	private UnityEvent DeactivationActions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001D44")]
	private bool _cachedActivationActionState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001D45")]
	[SerializeField]
	private Collider TriggerEnterCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001D46")]
	[SerializeField]
	private BodyEnum[] ActorListenBodyParts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001D47")]
	[SerializeField]
	private float ReTriggerDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4001D48")]
	private float _currentReTriggerTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001D49")]
	[SerializeField]
	private Collider UniqueTriggerCollider;

	[Cpp2IlInjected.Token(Token = "0x60021AE")]
	[Cpp2IlInjected.Address(RVA = "0x5A60A0", Offset = "0x5A50A0", VA = "0x1805A60A0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021AF")]
	[Cpp2IlInjected.Address(RVA = "0x5A65C0", Offset = "0x5A55C0", VA = "0x1805A65C0")]
	private void ToggleActivation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021B0")]
	[Cpp2IlInjected.Address(RVA = "0x5A6630", Offset = "0x5A5630", VA = "0x1805A6630")]
	private void Activate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021B1")]
	[Cpp2IlInjected.Address(RVA = "0x5A66D0", Offset = "0x5A56D0", VA = "0x1805A66D0")]
	private void Deactivate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021B2")]
	[Cpp2IlInjected.Address(RVA = "0x5A6750", Offset = "0x5A5750", VA = "0x1805A6750")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021B3")]
	[Cpp2IlInjected.Address(RVA = "0x5A6820", Offset = "0x5A5820", VA = "0x1805A6820")]
	public Activator()
	{
	}
}
