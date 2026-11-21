using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002C7")]
public class FlamableActor : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F39")]
	public Flamable[] flamables;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000F3A")]
	public bool burning;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000F3B")]
	public Actor actor;

	[Cpp2IlInjected.Token(Token = "0x6000E61")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E62")]
	[Cpp2IlInjected.Address(RVA = "0x7D6B80", Offset = "0x7D5B80", VA = "0x1807D6B80")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E63")]
	[Cpp2IlInjected.Address(RVA = "0x7D6B80", Offset = "0x7D5B80", VA = "0x1807D6B80")]
	private void BurnCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E64")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public FlamableActor()
	{
	}
}
