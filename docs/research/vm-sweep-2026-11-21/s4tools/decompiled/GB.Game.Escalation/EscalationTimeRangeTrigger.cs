using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x2000667")]
[AddComponentMenu(null)]
public class EscalationTimeRangeTrigger : EscalationTimeTriggerBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002137")]
	[Tooltip("Percentage that must be complete before this trigger could potentially invoke.")]
	public float triggerOnPercentMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4002138")]
	[Tooltip("Percentage that this trigger will definately invoke on after reaching.")]
	public float triggerOnPercentMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002139")]
	[Tooltip("Percent chance that the trigger will invoke before reaching triggerOnPercentMax")]
	public float triggerEarlyPercentChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x400213A")]
	private float _activationChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400213B")]
	private float _activationOnRandomPercent;

	[Cpp2IlInjected.Token(Token = "0x60026C4")]
	[Cpp2IlInjected.Address(RVA = "0xB5BA40", Offset = "0xB5AA40", VA = "0x180B5BA40")]
	public new static string GetDisplayName<T>()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026C5")]
	[Cpp2IlInjected.Address(RVA = "0x602FB0", Offset = "0x601FB0", VA = "0x180602FB0", Slot = "4")]
	protected override void OnInitialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026C6")]
	[Cpp2IlInjected.Address(RVA = "0x6030B0", Offset = "0x6020B0", VA = "0x1806030B0", Slot = "6")]
	protected override bool CanActivate()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026C7")]
	[Cpp2IlInjected.Address(RVA = "0x6030E0", Offset = "0x6020E0", VA = "0x1806030E0", Slot = "7")]
	public override void OnUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026C8")]
	[Cpp2IlInjected.Address(RVA = "0x6031E0", Offset = "0x6021E0", VA = "0x1806031E0")]
	public EscalationTimeRangeTrigger()
	{
	}
}
