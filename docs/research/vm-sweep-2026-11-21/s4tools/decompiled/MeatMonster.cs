using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002AF")]
public class MeatMonster : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000E39")]
	public Rigidbody[] chunks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000E3A")]
	public float force;

	[Cpp2IlInjected.Token(Token = "0x6000DF7")]
	[Cpp2IlInjected.Address(RVA = "0x7C00D0", Offset = "0x7BF0D0", VA = "0x1807C00D0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DF8")]
	[Cpp2IlInjected.Address(RVA = "0x7C0150", Offset = "0x7BF150", VA = "0x1807C0150")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DF9")]
	[Cpp2IlInjected.Address(RVA = "0x7C02C0", Offset = "0x7BF2C0", VA = "0x1807C02C0")]
	private void RandomMovement(Rigidbody chunk)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DFA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public MeatMonster()
	{
	}
}
