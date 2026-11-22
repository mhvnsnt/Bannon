using Cpp2IlInjected;
using UnityEngine;

namespace GB;

[Cpp2IlInjected.Token(Token = "0x2000504")]
public class LinearTransformLimiter : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40019D7")]
	public Vector3 UpperLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40019D8")]
	public Vector3 LowerLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40019D9")]
	public bool UpdateOnFixed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40019DA")]
	private Vector3 adjustedUpper;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40019DB")]
	private Vector3 adjustedLower;

	[Cpp2IlInjected.Token(Token = "0x6001C92")]
	[Cpp2IlInjected.Address(RVA = "0x51CF80", Offset = "0x51BF80", VA = "0x18051CF80")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C93")]
	[Cpp2IlInjected.Address(RVA = "0x51D180", Offset = "0x51C180", VA = "0x18051D180")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C94")]
	[Cpp2IlInjected.Address(RVA = "0x51D870", Offset = "0x51C870", VA = "0x18051D870")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C95")]
	[Cpp2IlInjected.Address(RVA = "0x51DF60", Offset = "0x51CF60", VA = "0x18051DF60")]
	private void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C96")]
	[Cpp2IlInjected.Address(RVA = "0x51F180", Offset = "0x51E180", VA = "0x18051F180")]
	public LinearTransformLimiter()
	{
	}
}
