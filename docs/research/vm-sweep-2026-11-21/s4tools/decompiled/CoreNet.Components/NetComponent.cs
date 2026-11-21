using CoreNet.Model;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Components;

[Cpp2IlInjected.Token(Token = "0x20003F0")]
[RequireComponent(typeof(NetModel))]
public class NetComponent : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40015B0")]
	protected NetModel Model;

	[Cpp2IlInjected.Token(Token = "0x6001518")]
	[Cpp2IlInjected.Address(RVA = "0x497290", Offset = "0x496290", VA = "0x180497290")]
	protected void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001519")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetComponent()
	{
	}
}
