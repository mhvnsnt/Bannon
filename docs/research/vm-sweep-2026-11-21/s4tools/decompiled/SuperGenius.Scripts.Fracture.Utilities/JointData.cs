using System;
using Cpp2IlInjected;
using UnityEngine;

namespace SuperGenius.Scripts.Fracture.Utilities;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20002EB")]
public abstract class JointData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001026")]
	public Vector3 axis;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001027")]
	public Vector3 anchor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001028")]
	public Vector3 connectedAnchor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001029")]
	public bool autoConfigureConnectedAnchor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400102A")]
	public float breakForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400102B")]
	public float breakTorque;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400102C")]
	public bool enableCollision;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x400102D")]
	public bool enablePreprocessing;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x400102E")]
	public float massScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400102F")]
	public float connectedMassScale;

	[Cpp2IlInjected.Token(Token = "0x6000F26")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract void CreateFixedJoint(GameObject go, Rigidbody connectedRigidbosy);

	[Cpp2IlInjected.Token(Token = "0x6000F27")]
	[Cpp2IlInjected.Address(RVA = "0x405000", Offset = "0x404000", VA = "0x180405000")]
	protected void JointSetup(Joint joint, Rigidbody connectedRigidbody)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F28")]
	[Cpp2IlInjected.Address(RVA = "0x4053C0", Offset = "0x4043C0", VA = "0x1804053C0")]
	protected JointData()
	{
	}
}
