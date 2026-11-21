using System;
using Cpp2IlInjected;
using UnityEngine;

namespace SuperGenius.Scripts.Fracture.Utilities;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20002EA")]
public class ShardJoint
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001023")]
	public JointType JointType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001024")]
	public FixedJointData FixedJointData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001025")]
	public ConfigurableJointData ConfigurableJointData;

	[Cpp2IlInjected.Token(Token = "0x6000F24")]
	[Cpp2IlInjected.Address(RVA = "0x404FB0", Offset = "0x403FB0", VA = "0x180404FB0")]
	public void CreateJoint(GameObject go, Rigidbody rigidbody)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F25")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public ShardJoint()
	{
	}
}
