using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000232")]
public class Elevators_Chunk : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000233")]
	public enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4000AE7")]
		Stop,
		[Cpp2IlInjected.Token(Token = "0x4000AE8")]
		ForcedStop,
		[Cpp2IlInjected.Token(Token = "0x4000AE9")]
		Up,
		[Cpp2IlInjected.Token(Token = "0x4000AEA")]
		Down,
		[Cpp2IlInjected.Token(Token = "0x4000AEB")]
		Fall
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000ADE")]
	public float startHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000ADF")]
	public float endHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000AE0")]
	public float speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000AE1")]
	public float speedMod;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000AE2")]
	public State state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000AE3")]
	private Vector3 heightModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000AE4")]
	public State lastDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000AE5")]
	private Transform thisTransform;

	[Cpp2IlInjected.Token(Token = "0x6000B7A")]
	[Cpp2IlInjected.Address(RVA = "0x7879C0", Offset = "0x7869C0", VA = "0x1807879C0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B7B")]
	[Cpp2IlInjected.Address(RVA = "0x787A40", Offset = "0x786A40", VA = "0x180787A40")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B7C")]
	[Cpp2IlInjected.Address(RVA = "0x787FC0", Offset = "0x786FC0", VA = "0x180787FC0")]
	public Elevators_Chunk()
	{
	}
}
