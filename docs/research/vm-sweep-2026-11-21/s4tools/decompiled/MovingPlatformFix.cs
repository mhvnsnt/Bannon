using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002CC")]
public class MovingPlatformFix : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F63")]
	public float forceAdjustment;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000F64")]
	public Rigidbody[] rigidbodyParts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000F65")]
	public Transform[] proxyParts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F66")]
	public Transform proxyParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000F67")]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000F68")]
	private float forceFalloff;

	[Cpp2IlInjected.Token(Token = "0x6000E80")]
	[Cpp2IlInjected.Address(RVA = "0x7D8A20", Offset = "0x7D7A20", VA = "0x1807D8A20")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E81")]
	[Cpp2IlInjected.Address(RVA = "0x7D8E70", Offset = "0x7D7E70", VA = "0x1807D8E70")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E82")]
	[Cpp2IlInjected.Address(RVA = "0x7D8EC0", Offset = "0x7D7EC0", VA = "0x1807D8EC0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E83")]
	[Cpp2IlInjected.Address(RVA = "0x7D9200", Offset = "0x7D8200", VA = "0x1807D9200")]
	private void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E84")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public MovingPlatformFix()
	{
	}
}
