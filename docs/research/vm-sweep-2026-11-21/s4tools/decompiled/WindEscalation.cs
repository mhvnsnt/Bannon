using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002C5")]
public class WindEscalation : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F2F")]
	public EscalationSystem escalationSystem;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000F30")]
	[Space]
	public float defaultWindModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000F31")]
	public float minorWindModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000F32")]
	public float majorWindModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000F33")]
	public float finalWindModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F34")]
	[Space]
	public Vector3 gravity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000F35")]
	public Vector3 windDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000F36")]
	public float minWindChangeDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000F37")]
	public float maxWindChangeDelay;

	[Cpp2IlInjected.Token(Token = "0x6000E5A")]
	[Cpp2IlInjected.Address(RVA = "0x7D62E0", Offset = "0x7D52E0", VA = "0x1807D62E0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E5B")]
	[Cpp2IlInjected.Address(RVA = "0x7D63A0", Offset = "0x7D53A0", VA = "0x1807D63A0")]
	private void ChangeWindDirection()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E5C")]
	[Cpp2IlInjected.Address(RVA = "0x7D6490", Offset = "0x7D5490", VA = "0x1807D6490")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E5D")]
	[Cpp2IlInjected.Address(RVA = "0x7D6B20", Offset = "0x7D5B20", VA = "0x1807D6B20")]
	public WindEscalation()
	{
	}
}
