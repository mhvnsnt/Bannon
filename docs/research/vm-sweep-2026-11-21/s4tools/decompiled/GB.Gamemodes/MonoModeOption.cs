using Cpp2IlInjected;
using UnityEngine;

namespace GB.Gamemodes;

[Cpp2IlInjected.Token(Token = "0x20005C6")]
public abstract class MonoModeOption<T> : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x6002253")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract string GetOptionName();

	[Cpp2IlInjected.Token(Token = "0x6002254")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract T GetOptionValue();

	[Cpp2IlInjected.Token(Token = "0x6002255")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected MonoModeOption()
	{
	}
}
