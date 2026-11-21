using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000190")]
[RequireComponent(typeof(Rigidbody))]
public class AntiKinematic : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000665")]
	public bool IgnoreCollision;

	[Cpp2IlInjected.Token(Token = "0x6000860")]
	[Cpp2IlInjected.Address(RVA = "0x731EF0", Offset = "0x730EF0", VA = "0x180731EF0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000861")]
	[Cpp2IlInjected.Address(RVA = "0x7320F0", Offset = "0x7310F0", VA = "0x1807320F0")]
	public void SetClientsideIgnoreLayer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000862")]
	[Cpp2IlInjected.Address(RVA = "0x3D2F10", Offset = "0x3D1F10", VA = "0x1803D2F10")]
	public AntiKinematic()
	{
	}
}
