using System;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000291")]
public class WheelRotator : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000D6D")]
	public Action _OnEsclation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000D6E")]
	public float speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000D6F")]
	public float wheelState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000D70")]
	public float wheelTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000D71")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000D72")]
	public float secondsUntilStartEsclationMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000D73")]
	public float secondsUntilStartEsclationMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000D74")]
	public float MaxSpeed;

	[Cpp2IlInjected.Token(Token = "0x6000D71")]
	[Cpp2IlInjected.Address(RVA = "0x7B5730", Offset = "0x7B4730", VA = "0x1807B5730")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D72")]
	[Cpp2IlInjected.Address(RVA = "0x7B5820", Offset = "0x7B4820", VA = "0x1807B5820")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D73")]
	[Cpp2IlInjected.Address(RVA = "0x7B5860", Offset = "0x7B4860", VA = "0x1807B5860")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D74")]
	[Cpp2IlInjected.Address(RVA = "0x7B5900", Offset = "0x7B4900", VA = "0x1807B5900")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D75")]
	[Cpp2IlInjected.Address(RVA = "0x7B5B90", Offset = "0x7B4B90", VA = "0x1807B5B90")]
	private void MoveWheel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D76")]
	[Cpp2IlInjected.Address(RVA = "0x7B6060", Offset = "0x7B5060", VA = "0x1807B6060")]
	public WheelRotator()
	{
	}
}
