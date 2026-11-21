using System;
using Cpp2IlInjected;
using UnityEngine.Events;

namespace GB.UI;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006DC")]
public class IntValueChanged : UnityEvent<int>
{
	[Cpp2IlInjected.Token(Token = "0x600291E")]
	[Cpp2IlInjected.Address(RVA = "0x621B80", Offset = "0x620B80", VA = "0x180621B80")]
	public IntValueChanged()
	{
	}
}
