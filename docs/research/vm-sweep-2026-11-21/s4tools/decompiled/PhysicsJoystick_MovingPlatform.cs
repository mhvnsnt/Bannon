using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002CE")]
public class PhysicsJoystick_MovingPlatform : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F72")]
	public Transform joystick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000F73")]
	[Space]
	public Transform positiveTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000F74")]
	public Transform negativeTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F75")]
	public float triggerDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000F76")]
	[Space]
	public Vector3 direction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000F77")]
	[Space]
	public float minValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000F78")]
	public float maxValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000F79")]
	public float change;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000F7A")]
	[Space]
	public float speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000F7B")]
	private Rigidbody platform;

	[Cpp2IlInjected.Token(Token = "0x6000E87")]
	[Cpp2IlInjected.Address(RVA = "0x7D9820", Offset = "0x7D8820", VA = "0x1807D9820")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E88")]
	[Cpp2IlInjected.Address(RVA = "0x7D9860", Offset = "0x7D8860", VA = "0x1807D9860")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E89")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PhysicsJoystick_MovingPlatform()
	{
	}
}
