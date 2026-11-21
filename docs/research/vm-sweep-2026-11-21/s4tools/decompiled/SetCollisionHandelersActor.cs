using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000069")]
public class SetCollisionHandelersActor : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000167")]
	public Actor Actor;

	[Cpp2IlInjected.Token(Token = "0x600020F")]
	[Cpp2IlInjected.Address(RVA = "0x3D8EE0", Offset = "0x3D7EE0", VA = "0x1803D8EE0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000210")]
	[Cpp2IlInjected.Address(RVA = "0x3D9190", Offset = "0x3D8190", VA = "0x1803D9190")]
	private void SetActor(Transform transform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000211")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SetCollisionHandelersActor()
	{
	}
}
