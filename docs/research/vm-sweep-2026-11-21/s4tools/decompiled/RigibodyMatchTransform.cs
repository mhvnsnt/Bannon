using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000055")]
public class RigibodyMatchTransform : MonoBehaviour, IRigCombine
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400012D")]
	public Rigidbody ThisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400012E")]
	public Rigidbody TargetRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400012F")]
	private string TargetName;

	[Cpp2IlInjected.Token(Token = "0x60001AC")]
	[Cpp2IlInjected.Address(RVA = "0x3D5380", Offset = "0x3D4380", VA = "0x1803D5380")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001AD")]
	[Cpp2IlInjected.Address(RVA = "0x3D5530", Offset = "0x3D4530", VA = "0x1803D5530", Slot = "4")]
	public void PreCombineAction()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001AE")]
	[Cpp2IlInjected.Address(RVA = "0x3D55B0", Offset = "0x3D45B0", VA = "0x1803D55B0", Slot = "5")]
	public void PostCombineAction(Transform rootTransform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001AF")]
	[Cpp2IlInjected.Address(RVA = "0x3D5620", Offset = "0x3D4620", VA = "0x1803D5620")]
	private Transform FindTransformViaName(Transform trans, string transformName)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60001B0")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public RigibodyMatchTransform()
	{
	}
}
