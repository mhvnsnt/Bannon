using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x2000665")]
[AddComponentMenu(null)]
public class EscalationObjectiveJointTrigger : EscalationObjectivePartTrigger
{
	[Cpp2IlInjected.Token(Token = "0x60026BB")]
	[Cpp2IlInjected.Address(RVA = "0xB5B7D0", Offset = "0xB5A7D0", VA = "0x180B5B7D0")]
	public new static string GetDisplayName<T>()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026BC")]
	[Cpp2IlInjected.Address(RVA = "0x602F30", Offset = "0x601F30", VA = "0x180602F30", Slot = "4")]
	protected override void OnInitialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026BD")]
	[Cpp2IlInjected.Address(RVA = "0x602F70", Offset = "0x601F70", VA = "0x180602F70")]
	public EscalationObjectiveJointTrigger()
	{
	}
}
