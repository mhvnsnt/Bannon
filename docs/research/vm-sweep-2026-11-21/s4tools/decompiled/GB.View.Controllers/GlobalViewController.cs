using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.Controllers;

[Cpp2IlInjected.Token(Token = "0x2000773")]
public class GlobalViewController : ViewController
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002611")]
	private float platformForwardOffset;

	[Cpp2IlInjected.Token(Token = "0x6002D6C")]
	[Cpp2IlInjected.Address(RVA = "0x67D140", Offset = "0x67C140", VA = "0x18067D140", Slot = "4")]
	public override Vector3 GetForward()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6002D6D")]
	[Cpp2IlInjected.Address(RVA = "0x67D480", Offset = "0x67C480", VA = "0x18067D480", Slot = "5")]
	public override Vector3 GetUIPosition(float forwardOffset = 1.2f)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6002D6E")]
	[Cpp2IlInjected.Address(RVA = "0x67D840", Offset = "0x67C840", VA = "0x18067D840", Slot = "6")]
	public override Quaternion GetUIRotation()
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x6002D6F")]
	[Cpp2IlInjected.Address(RVA = "0x67DBF0", Offset = "0x67CBF0", VA = "0x18067DBF0", Slot = "7")]
	protected override void AddEffects()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D70")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	protected override void AddGraphicalElement()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D71")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	protected override void SetGraphicsLimiters()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D72")]
	[Cpp2IlInjected.Address(RVA = "0x67DF70", Offset = "0x67CF70", VA = "0x18067DF70")]
	public GlobalViewController()
	{
	}
}
