using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002CB")]
public class MovePlatform : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F5E")]
	public float delay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000F5F")]
	public float targetPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000F60")]
	public float speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000F61")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F62")]
	private bool go;

	[Cpp2IlInjected.Token(Token = "0x6000E7C")]
	[Cpp2IlInjected.Address(RVA = "0x7D8670", Offset = "0x7D7670", VA = "0x1807D8670")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E7D")]
	[Cpp2IlInjected.Address(RVA = "0x485750", Offset = "0x484750", VA = "0x180485750")]
	private void Go()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E7E")]
	[Cpp2IlInjected.Address(RVA = "0x7D86C0", Offset = "0x7D76C0", VA = "0x1807D86C0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E7F")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public MovePlatform()
	{
	}
}
