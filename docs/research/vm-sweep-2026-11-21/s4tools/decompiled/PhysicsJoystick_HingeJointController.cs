using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002CD")]
public class PhysicsJoystick_HingeJointController : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F69")]
	public Transform joystick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000F6A")]
	[Space]
	public Transform positiveTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000F6B")]
	public Transform negativeTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F6C")]
	public float triggerDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000F6D")]
	[Space]
	public HingeJoint joint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000F6E")]
	[Space]
	public float minValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000F6F")]
	public float maxValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000F70")]
	public float change;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000F71")]
	[Space]
	public float speed;

	[Cpp2IlInjected.Token(Token = "0x6000E85")]
	[Cpp2IlInjected.Address(RVA = "0x7D9370", Offset = "0x7D8370", VA = "0x1807D9370")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E86")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PhysicsJoystick_HingeJointController()
	{
	}
}
