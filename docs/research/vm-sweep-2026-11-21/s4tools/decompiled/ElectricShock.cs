using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002BC")]
public class ElectricShock : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000ED6")]
	public bool active;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000ED7")]
	public int minJumps;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000ED8")]
	public int maxJumps;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000ED9")]
	public float jumpRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000EDA")]
	public float searchRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000EDB")]
	public float knockback;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000EDC")]
	public float endKnockback;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000EDD")]
	public float damage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000EDE")]
	public AudioClip zapSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000EDF")]
	public LayerMask targetLayerMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000EE0")]
	public ElectricShockPool electricShockPool;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000EE1")]
	private Vector3 lastJump;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000EE2")]
	private Vector3 thisJump;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000EE3")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000EE4")]
	private int jumpCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4000EE5")]
	private int totalJumps;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000EE6")]
	private Collider[] results;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000EE7")]
	private ParticleSystem trail;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000EE8")]
	private bool grounded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4000EE9")]
	private Vector3 origin;

	[Cpp2IlInjected.Token(Token = "0x6000E32")]
	[Cpp2IlInjected.Address(RVA = "0x7D0B00", Offset = "0x7CFB00", VA = "0x1807D0B00")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E33")]
	[Cpp2IlInjected.Address(RVA = "0x7D0CC0", Offset = "0x7CFCC0", VA = "0x1807D0CC0")]
	public void CalculateJumps(Vector3 startPosition)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E34")]
	[Cpp2IlInjected.Address(RVA = "0x7D1070", Offset = "0x7D0070", VA = "0x1807D1070")]
	private void EndJump()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E35")]
	[Cpp2IlInjected.Address(RVA = "0x7D1080", Offset = "0x7D0080", VA = "0x1807D1080")]
	private void Jump()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E36")]
	[Cpp2IlInjected.Address(RVA = "0x7D1090", Offset = "0x7D0090", VA = "0x1807D1090")]
	private void Jump(bool endJump)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E37")]
	[Cpp2IlInjected.Address(RVA = "0x7D1510", Offset = "0x7D0510", VA = "0x1807D1510")]
	private void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E38")]
	[Cpp2IlInjected.Address(RVA = "0x7D1690", Offset = "0x7D0690", VA = "0x1807D1690")]
	private void BlindJump()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E39")]
	[Cpp2IlInjected.Address(RVA = "0x7D17D0", Offset = "0x7D07D0", VA = "0x1807D17D0")]
	private void TargetedJump(Collider target, bool endJump)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E3A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ElectricShock()
	{
	}
}
