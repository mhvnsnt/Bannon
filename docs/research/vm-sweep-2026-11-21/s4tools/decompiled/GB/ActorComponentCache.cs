using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB;

[Cpp2IlInjected.Token(Token = "0x2000502")]
public class ActorComponentCache
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40019D3")]
	public Actor actorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40019D4")]
	public Rigidbody[] rbComponents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40019D5")]
	public Collider[] collComponents;

	[Cpp2IlInjected.Token(Token = "0x6001C8D")]
	[Cpp2IlInjected.Address(RVA = "0x51C3E0", Offset = "0x51B3E0", VA = "0x18051C3E0")]
	public ActorComponentCache(Actor actor)
	{
	}
}
