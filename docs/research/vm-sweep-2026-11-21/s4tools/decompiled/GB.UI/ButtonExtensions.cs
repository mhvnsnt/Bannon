using Cpp2IlInjected;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006D3")]
public static class ButtonExtensions
{
	[Cpp2IlInjected.Token(Token = "0x60028E8")]
	[Cpp2IlInjected.Address(RVA = "0x61FDE0", Offset = "0x61EDE0", VA = "0x18061FDE0")]
	public static bool IsButtonActive(this Selectable self)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60028E9")]
	[Cpp2IlInjected.Address(RVA = "0x61FF70", Offset = "0x61EF70", VA = "0x18061FF70")]
	public static Selectable GetSelectableInDirection(this Selectable self, MoveDirection dir)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60028EA")]
	[Cpp2IlInjected.Address(RVA = "0x61FFE0", Offset = "0x61EFE0", VA = "0x18061FFE0")]
	public static Selectable GetSelectableInDirection(this Navigation self, MoveDirection dir)
	{
		return null;
	}
}
