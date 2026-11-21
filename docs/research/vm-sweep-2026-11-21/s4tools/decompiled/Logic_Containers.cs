using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200021D")]
public class Logic_Containers : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200021E")]
	public enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4000A0D")]
		idle,
		[Cpp2IlInjected.Token(Token = "0x4000A0E")]
		rotateLeft,
		[Cpp2IlInjected.Token(Token = "0x4000A0F")]
		rotateRight
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000A02")]
	public float stateChangeDelayMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000A03")]
	public float stateChangeDelayMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000A04")]
	public float forceMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000A05")]
	public float forceMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000A06")]
	public Rigidbody crainARigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000A07")]
	public State crainAState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000A08")]
	public float crainAForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000A09")]
	public Rigidbody crainBRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000A0A")]
	public State crainBState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000A0B")]
	public float crainBForce;

	[Cpp2IlInjected.Token(Token = "0x6000AEA")]
	[Cpp2IlInjected.Address(RVA = "0x773A00", Offset = "0x772A00", VA = "0x180773A00")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AEB")]
	[Cpp2IlInjected.Address(RVA = "0x773AA0", Offset = "0x772AA0", VA = "0x180773AA0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AEC")]
	[Cpp2IlInjected.Address(RVA = "0x773E60", Offset = "0x772E60", VA = "0x180773E60")]
	private void ChangeCrainAState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AED")]
	[Cpp2IlInjected.Address(RVA = "0x773F50", Offset = "0x772F50", VA = "0x180773F50")]
	private void ChangeCrainBState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AEE")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Logic_Containers()
	{
	}
}
