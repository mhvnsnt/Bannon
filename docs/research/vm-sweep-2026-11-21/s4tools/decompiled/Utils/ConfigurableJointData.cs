using Cpp2IlInjected;
using UnityEngine;

namespace Utils;

[Cpp2IlInjected.Token(Token = "0x2000318")]
public class ConfigurableJointData : JointData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001108")]
	public Vector3 secondaryAxis;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4001109")]
	public ConfigurableJointMotion xMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400110A")]
	public ConfigurableJointMotion yMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x400110B")]
	public ConfigurableJointMotion zMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400110C")]
	public ConfigurableJointMotion angularXMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x400110D")]
	public ConfigurableJointMotion angularYMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400110E")]
	public ConfigurableJointMotion angularZMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x400110F")]
	public SoftJointLimitSpring linearLimitSpring;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4001110")]
	public SoftJointLimitSpring angularXLimitSpring;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4001111")]
	public SoftJointLimitSpring angularYZLimitSpring;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x4001112")]
	public SoftJointLimit linearLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001113")]
	public SoftJointLimit lowAngularXLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x4001114")]
	public SoftJointLimit highAngularXLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001115")]
	public SoftJointLimit angularYLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xCC")]
	[Cpp2IlInjected.Token(Token = "0x4001116")]
	public SoftJointLimit angularZLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4001117")]
	public Vector3 targetPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x4001118")]
	public Vector3 targetVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4001119")]
	public JointDrive xDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0xFC")]
	[Cpp2IlInjected.Token(Token = "0x400111A")]
	public JointDrive yDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x400111B")]
	public JointDrive zDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x114")]
	[Cpp2IlInjected.Token(Token = "0x400111C")]
	public Quaternion targetRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x124")]
	[Cpp2IlInjected.Token(Token = "0x400111D")]
	public Vector3 targetAngularVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x400111E")]
	public RotationDriveMode rotationDriveMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x134")]
	[Cpp2IlInjected.Token(Token = "0x400111F")]
	public JointDrive angularXDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x4001120")]
	public JointDrive angularYZDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14C")]
	[Cpp2IlInjected.Token(Token = "0x4001121")]
	public JointDrive slerpDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x4001122")]
	public JointProjectionMode projectionMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x15C")]
	[Cpp2IlInjected.Token(Token = "0x4001123")]
	public float projectionDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x4001124")]
	public float projectionAngle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x164")]
	[Cpp2IlInjected.Token(Token = "0x4001125")]
	public bool configuredInWorldSpace;

	[Cpp2IlInjected.FieldOffset(Offset = "0x165")]
	[Cpp2IlInjected.Token(Token = "0x4001126")]
	public bool swapBodies;

	[Cpp2IlInjected.Token(Token = "0x6000FCE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public ConfigurableJointData()
	{
	}
}
