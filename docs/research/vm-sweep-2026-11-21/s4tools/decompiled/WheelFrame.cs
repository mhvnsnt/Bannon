using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000290")]
public class WheelFrame : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000D6B")]
	[SerializeField]
	private Joint _connectingTo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000D6C")]
	[SerializeField]
	private Joint _connectedFrom;

	[Cpp2IlInjected.Token(Token = "0x6000D6C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D6D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D6E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void TestIfSeperate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D6F")]
	[Cpp2IlInjected.Address(RVA = "0x7B53C0", Offset = "0x7B43C0", VA = "0x1807B53C0")]
	[ContextMenu("Find Connected")]
	private void FindConnected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D70")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public WheelFrame()
	{
	}
}
