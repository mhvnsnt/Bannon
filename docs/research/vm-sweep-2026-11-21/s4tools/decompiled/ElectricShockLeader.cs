using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002BD")]
public class ElectricShockLeader : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000EEA")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000EEB")]
	public Vector3 targetPosition;

	[Cpp2IlInjected.Token(Token = "0x6000E3B")]
	[Cpp2IlInjected.Address(RVA = "0x7D2050", Offset = "0x7D1050", VA = "0x1807D2050")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E3C")]
	[Cpp2IlInjected.Address(RVA = "0x7D20E0", Offset = "0x7D10E0", VA = "0x1807D20E0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E3D")]
	[Cpp2IlInjected.Address(RVA = "0x7D21F0", Offset = "0x7D11F0", VA = "0x1807D21F0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E3E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ElectricShockLeader()
	{
	}
}
