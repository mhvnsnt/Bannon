using Cpp2IlInjected;
using UnityEngine;

namespace Utils;

[Cpp2IlInjected.Token(Token = "0x2000317")]
public class HingeJointData : JointData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001102")]
	public bool useSpring;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4001103")]
	public JointSpring spring;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001104")]
	public bool useMotor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001105")]
	public JointMotor motor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001106")]
	public bool useLimits;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4001107")]
	public JointLimits limits;

	[Cpp2IlInjected.Token(Token = "0x6000FCD")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public HingeJointData()
	{
	}
}
