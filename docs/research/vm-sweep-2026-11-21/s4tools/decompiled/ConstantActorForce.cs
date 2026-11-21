using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000100")]
[RequireComponent(typeof(BoxCollider))]
public class ConstantActorForce : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40003F1")]
	public Vector3 ForcePerSecond;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40003F2")]
	public Vector3 ForceTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40003F3")]
	public bool OnlyActors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x40003F4")]
	public bool AddSpin;

	[Cpp2IlInjected.Token(Token = "0x6000536")]
	[Cpp2IlInjected.Address(RVA = "0x54AF80", Offset = "0x549F80", VA = "0x18054AF80")]
	private void OnTriggerStay(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000537")]
	[Cpp2IlInjected.Address(RVA = "0x54B890", Offset = "0x54A890", VA = "0x18054B890")]
	private float FindChange(float currentValue, float targetValue, float changeAmount)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000538")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ConstantActorForce()
	{
	}
}
