using Cpp2IlInjected;
using UnityEngine;

namespace GB.Utils;

[Cpp2IlInjected.Token(Token = "0x20007DD")]
public abstract class BreakListener : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x6003050")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract void BreakTriggered();

	[Cpp2IlInjected.Token(Token = "0x6003051")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected BreakListener()
	{
	}
}
