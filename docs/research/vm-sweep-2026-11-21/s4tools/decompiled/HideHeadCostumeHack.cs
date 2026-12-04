using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000015")]
public class HideHeadCostumeHack : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000059")]
	public Rigidbody fish;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400005A")]
	public Rigidbody water;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400005B")]
	private SkinnedMeshRenderer skin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400005C")]
	private Actor actor;

	[Cpp2IlInjected.Token(Token = "0x6000062")]
	[Cpp2IlInjected.Address(RVA = "0x3C57F0", Offset = "0x3C47F0", VA = "0x1803C57F0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000063")]
	[Cpp2IlInjected.Address(RVA = "0x3C5800", Offset = "0x3C4800", VA = "0x1803C5800")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000064")]
	[Cpp2IlInjected.Address(RVA = "0x3C57F0", Offset = "0x3C47F0", VA = "0x1803C57F0")]
	public void OnBecameVisible()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000065")]
	[Cpp2IlInjected.Address(RVA = "0x3C5940", Offset = "0x3C4940", VA = "0x1803C5940")]
	public void OnBecameInvisible()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000066")]
	[Cpp2IlInjected.Address(RVA = "0x3C5A80", Offset = "0x3C4A80", VA = "0x1803C5A80")]
	private void Hide()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000067")]
	[Cpp2IlInjected.Address(RVA = "0x3C6030", Offset = "0x3C5030", VA = "0x1803C6030")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000068")]
	[Cpp2IlInjected.Address(RVA = "0x3C6490", Offset = "0x3C5490", VA = "0x1803C6490")]
	private void AlignToVector(Rigidbody part, Vector3 axis, Vector3 direction, float alignmentStrength)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000069")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public HideHeadCostumeHack()
	{
	}
}
