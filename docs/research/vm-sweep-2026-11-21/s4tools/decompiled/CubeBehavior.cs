using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200029D")]
public class CubeBehavior : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DCC")]
	private Animator anim;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DCD")]
	private BeatObserver beatObserver;

	[Cpp2IlInjected.Token(Token = "0x6000DB7")]
	[Cpp2IlInjected.Address(RVA = "0x7B8FD0", Offset = "0x7B7FD0", VA = "0x1807B8FD0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DB8")]
	[Cpp2IlInjected.Address(RVA = "0x7B9030", Offset = "0x7B8030", VA = "0x1807B9030")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DB9")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CubeBehavior()
	{
	}
}
