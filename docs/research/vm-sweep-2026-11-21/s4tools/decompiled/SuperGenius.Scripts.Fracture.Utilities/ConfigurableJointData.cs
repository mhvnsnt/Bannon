using System;
using Cpp2IlInjected;
using UnityEngine;

namespace SuperGenius.Scripts.Fracture.Utilities;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20002ED")]
public class ConfigurableJointData : JointData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001030")]
	public Vector3 secondaryAxis;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4001031")]
	public ConfigurableJointMotion xMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001032")]
	public ConfigurableJointMotion yMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4001033")]
	public ConfigurableJointMotion zMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001034")]
	public ConfigurableJointMotion angularXMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4001035")]
	public ConfigurableJointMotion angularYMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001036")]
	public ConfigurableJointMotion angularZMotion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001037")]
	public SoftJointLimitSpring linearLimitSpring;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4001038")]
	public SoftJointLimitSpring angularXLimitSpring;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4001039")]
	public SoftJointLimitSpring angularYZLimitSpring;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x400103A")]
	public SoftJointLimit linearLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x400103B")]
	public SoftJointLimit lowAngularXLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA4")]
	[Cpp2IlInjected.Token(Token = "0x400103C")]
	public SoftJointLimit highAngularXLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x400103D")]
	public SoftJointLimit angularYLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x400103E")]
	public SoftJointLimit angularZLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x400103F")]
	public Vector3 targetPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4001040")]
	public Vector3 targetVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4001041")]
	public JointDrive xDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
	[Cpp2IlInjected.Token(Token = "0x4001042")]
	public JointDrive yDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4001043")]
	public JointDrive zDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x104")]
	[Cpp2IlInjected.Token(Token = "0x4001044")]
	public Quaternion targetRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x114")]
	[Cpp2IlInjected.Token(Token = "0x4001045")]
	public Vector3 targetAngularVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x4001046")]
	public RotationDriveMode rotationDriveMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x124")]
	[Cpp2IlInjected.Token(Token = "0x4001047")]
	public JointDrive angularXDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x4001048")]
	public JointDrive angularYZDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x13C")]
	[Cpp2IlInjected.Token(Token = "0x4001049")]
	public JointDrive slerpDrive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x400104A")]
	public JointProjectionMode projectionMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14C")]
	[Cpp2IlInjected.Token(Token = "0x400104B")]
	public float projectionDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x400104C")]
	public float projectionAngle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x154")]
	[Cpp2IlInjected.Token(Token = "0x400104D")]
	public bool configuredInWorldSpace;

	[Cpp2IlInjected.FieldOffset(Offset = "0x155")]
	[Cpp2IlInjected.Token(Token = "0x400104E")]
	public bool swapBodies;

	[Cpp2IlInjected.Token(Token = "0x6000F2B")]
	[Cpp2IlInjected.Address(RVA = "0x4054C0", Offset = "0x4044C0", VA = "0x1804054C0", Slot = "4")]
	public override void CreateFixedJoint(GameObject go, Rigidbody connectedRigidbody)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F2C")]
	[Cpp2IlInjected.Address(RVA = "0x405FD0", Offset = "0x404FD0", VA = "0x180405FD0")]
	public ConfigurableJointData()
	{
	}
}
