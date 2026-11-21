using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x2000668")]
[AddComponentMenu(null)]
public class EscalationTimeTrigger : EscalationTimeTriggerBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400213C")]
	[Tooltip("The round time completed in percent that this trigger will invoke on.")]
	public float triggerOnPercent;

	[Cpp2IlInjected.Token(Token = "0x60026C9")]
	[Cpp2IlInjected.Address(RVA = "0xB5BA70", Offset = "0xB5AA70", VA = "0x180B5BA70")]
	public new static string GetDisplayName<T>()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026CA")]
	[Cpp2IlInjected.Address(RVA = "0x603200", Offset = "0x602200", VA = "0x180603200", Slot = "6")]
	protected override bool CanActivate()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026CB")]
	[Cpp2IlInjected.Address(RVA = "0x603210", Offset = "0x602210", VA = "0x180603210")]
	public EscalationTimeTrigger()
	{
	}
}
