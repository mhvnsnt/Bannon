using System;
using Cpp2IlInjected;
using UnityEngine;

namespace SuperGenius.Scripts.Fracture.Utilities;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20002EC")]
public class FixedJointData : JointData
{
	[Cpp2IlInjected.Token(Token = "0x6000F29")]
	[Cpp2IlInjected.Address(RVA = "0x405450", Offset = "0x404450", VA = "0x180405450", Slot = "4")]
	public override void CreateFixedJoint(GameObject go, Rigidbody connectedRigidbody)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F2A")]
	[Cpp2IlInjected.Address(RVA = "0x4053C0", Offset = "0x4043C0", VA = "0x1804053C0")]
	public FixedJointData()
	{
	}
}
