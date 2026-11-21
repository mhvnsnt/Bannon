using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x200066A")]
[AddComponentMenu(null)]
public abstract class EscalationTriggerable : EscalationBase
{
	[Cpp2IlInjected.Token(Token = "0x60026CF")]
	[Cpp2IlInjected.Address(RVA = "0xB5BAA0", Offset = "0xB5AAA0", VA = "0x180B5BAA0")]
	public static string GetDisplayName<T>() where T : EscalationTriggerable
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026D0")]
	[Cpp2IlInjected.Address(RVA = "0x600E20", Offset = "0x5FFE20", VA = "0x180600E20")]
	protected EscalationTriggerable()
	{
	}
}
