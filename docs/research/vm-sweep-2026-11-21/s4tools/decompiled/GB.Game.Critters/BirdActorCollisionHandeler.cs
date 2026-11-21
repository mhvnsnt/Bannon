using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Critters;

[Cpp2IlInjected.Token(Token = "0x2000633")]
public class BirdActorCollisionHandeler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400207E")]
	public BirdActor birdActor;

	[Cpp2IlInjected.Token(Token = "0x60025EA")]
	[Cpp2IlInjected.Address(RVA = "0x5F7690", Offset = "0x5F6690", VA = "0x1805F7690")]
	public void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025EB")]
	[Cpp2IlInjected.Address(RVA = "0x5F77E0", Offset = "0x5F67E0", VA = "0x1805F77E0")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025EC")]
	[Cpp2IlInjected.Address(RVA = "0x5F7940", Offset = "0x5F6940", VA = "0x1805F7940")]
	private void OnJointBreak(float breakForce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025ED")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BirdActorCollisionHandeler()
	{
	}
}
