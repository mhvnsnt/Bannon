using Cpp2IlInjected;
using UnityEngine;

namespace Utils;

[Cpp2IlInjected.Token(Token = "0x2000315")]
public class JointData
{
	[Cpp2IlInjected.Token(Token = "0x2000316")]
	public enum JointType
	{
		[Cpp2IlInjected.Token(Token = "0x40010FF")]
		Fixed,
		[Cpp2IlInjected.Token(Token = "0x4001100")]
		Hinge,
		[Cpp2IlInjected.Token(Token = "0x4001101")]
		Configurable
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40010F2")]
	public JointType jointType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40010F3")]
	public Rigidbody connectedBody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40010F4")]
	public Vector3 axis;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40010F5")]
	public Vector3 anchor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40010F6")]
	public Vector3 connectedAnchor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40010F7")]
	public bool autoConfigureConnectedAnchor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40010F8")]
	public float breakForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x40010F9")]
	public float breakTorque;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40010FA")]
	public bool enableCollision;

	[Cpp2IlInjected.FieldOffset(Offset = "0x51")]
	[Cpp2IlInjected.Token(Token = "0x40010FB")]
	public bool enablePreprocessing;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x40010FC")]
	public float massScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40010FD")]
	public float connectedMassScale;

	[Cpp2IlInjected.Token(Token = "0x6000FC9")]
	[Cpp2IlInjected.Address(RVA = "0x416FF0", Offset = "0x415FF0", VA = "0x180416FF0")]
	public static JointData CreateInstance(Joint oldJoint)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FCA")]
	[Cpp2IlInjected.Address(RVA = "0x4186B0", Offset = "0x4176B0", VA = "0x1804186B0")]
	public static Joint CreateJointFromOtherJoint(Joint joint, GameObject gameObject)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FCB")]
	[Cpp2IlInjected.Address(RVA = "0x4186E0", Offset = "0x4176E0", VA = "0x1804186E0")]
	public static Joint CreateJointFromData(JointData jointData, GameObject gameObject)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FCC")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public JointData()
	{
	}
}
