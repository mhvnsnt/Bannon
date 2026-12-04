using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000229")]
public class JoinedRigidbodysStabilizer : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000A90")]
	public Rigidbody supportRoot;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000A91")]
	public JoinedRigidbodysStabilizer[] otherStabilizers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000A92")]
	public bool broken;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000A93")]
	private ConfigurableJoint supportJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000A94")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.Token(Token = "0x6000B2F")]
	[Cpp2IlInjected.Address(RVA = "0x77F5A0", Offset = "0x77E5A0", VA = "0x18077F5A0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B30")]
	[Cpp2IlInjected.Address(RVA = "0x77FC50", Offset = "0x77EC50", VA = "0x18077FC50")]
	private void CheckJoints()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B31")]
	[Cpp2IlInjected.Address(RVA = "0x77FD70", Offset = "0x77ED70", VA = "0x18077FD70")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B32")]
	[Cpp2IlInjected.Address(RVA = "0x77FDD0", Offset = "0x77EDD0", VA = "0x18077FDD0")]
	public void JointDestroyed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B33")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public JoinedRigidbodysStabilizer()
	{
	}
}
