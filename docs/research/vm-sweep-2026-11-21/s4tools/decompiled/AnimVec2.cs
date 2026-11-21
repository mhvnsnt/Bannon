using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200007C")]
public class AnimVec2 : AnimValue<Vector2>
{
	[Cpp2IlInjected.Token(Token = "0x6000262")]
	[Cpp2IlInjected.Address(RVA = "0x3DEE60", Offset = "0x3DDE60", VA = "0x1803DEE60", Slot = "4")]
	public override Vector2 Update(float step)
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x6000263")]
	[Cpp2IlInjected.Address(RVA = "0x3DEF30", Offset = "0x3DDF30", VA = "0x1803DEF30")]
	public AnimVec2()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000264")]
	[Cpp2IlInjected.Address(RVA = "0x3DEF90", Offset = "0x3DDF90", VA = "0x1803DEF90")]
	public AnimVec2(Vector2 value)
	{
	}
}
