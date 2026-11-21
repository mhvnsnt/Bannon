using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002C4")]
public class MoveGondola : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F27")]
	public float speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000F28")]
	public Vector3 startPositionOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000F29")]
	public float maxOffsetX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000F2A")]
	public float maxOffsetY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F2B")]
	public float maxOffsetZ;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000F2C")]
	private Vector3 startPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000F2D")]
	private Vector3 targetPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000F2E")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.Token(Token = "0x6000E53")]
	[Cpp2IlInjected.Address(RVA = "0x7D5D00", Offset = "0x7D4D00", VA = "0x1807D5D00")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E54")]
	[Cpp2IlInjected.Address(RVA = "0x7D5FD0", Offset = "0x7D4FD0", VA = "0x1807D5FD0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E55")]
	[Cpp2IlInjected.Address(RVA = "0x7D6130", Offset = "0x7D5130", VA = "0x1807D6130")]
	public void MoveX(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E56")]
	[Cpp2IlInjected.Address(RVA = "0x7D6190", Offset = "0x7D5190", VA = "0x1807D6190")]
	public void MoveY(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E57")]
	[Cpp2IlInjected.Address(RVA = "0x7D61F0", Offset = "0x7D51F0", VA = "0x1807D61F0")]
	public void MoveZ(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E58")]
	[Cpp2IlInjected.Address(RVA = "0x7D6250", Offset = "0x7D5250", VA = "0x1807D6250")]
	public void Stop()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E59")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public MoveGondola()
	{
	}
}
