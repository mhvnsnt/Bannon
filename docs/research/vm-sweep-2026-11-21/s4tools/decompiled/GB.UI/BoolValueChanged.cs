using System;
using Cpp2IlInjected;
using UnityEngine.Events;

namespace GB.UI;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006D8")]
public class BoolValueChanged : UnityEvent<bool>
{
	[Cpp2IlInjected.Token(Token = "0x6002901")]
	[Cpp2IlInjected.Address(RVA = "0x6214F0", Offset = "0x6204F0", VA = "0x1806214F0")]
	public BoolValueChanged()
	{
	}
}
