using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002C8")]
public class Launchpad : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F3C")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000F3D")]
	public float activeForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000F3E")]
	public float idleForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000F3F")]
	private bool touched;

	[Cpp2IlInjected.FieldOffset(Offset = "0x29")]
	[Cpp2IlInjected.Token(Token = "0x4000F40")]
	private bool live;

	[Cpp2IlInjected.Token(Token = "0x6000E65")]
	[Cpp2IlInjected.Address(RVA = "0x7D6C40", Offset = "0x7D5C40", VA = "0x1807D6C40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E66")]
	[Cpp2IlInjected.Address(RVA = "0x7D6C90", Offset = "0x7D5C90", VA = "0x1807D6C90")]
	private void Active()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E67")]
	[Cpp2IlInjected.Address(RVA = "0x7D6CA0", Offset = "0x7D5CA0", VA = "0x1807D6CA0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E68")]
	[Cpp2IlInjected.Address(RVA = "0x7D6E90", Offset = "0x7D5E90", VA = "0x1807D6E90")]
	private void OnCollisionStay()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E69")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Launchpad()
	{
	}
}
