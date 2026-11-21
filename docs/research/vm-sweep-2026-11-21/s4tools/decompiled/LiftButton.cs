using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000A2")]
public class LiftButton : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20000A3")]
	public enum Action
	{
		[Cpp2IlInjected.Token(Token = "0x4000222")]
		Up,
		[Cpp2IlInjected.Token(Token = "0x4000223")]
		Down,
		[Cpp2IlInjected.Token(Token = "0x4000224")]
		Target
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400021D")]
	public Action action;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400021E")]
	public Lift[] targetLifts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400021F")]
	public int targetFloor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000220")]
	private bool ignoreCollisions;

	[Cpp2IlInjected.Token(Token = "0x60002F7")]
	[Cpp2IlInjected.Address(RVA = "0x3E4D70", Offset = "0x3E3D70", VA = "0x1803E4D70")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002F8")]
	[Cpp2IlInjected.Address(RVA = "0x3E4E70", Offset = "0x3E3E70", VA = "0x1803E4E70")]
	private void CheckCollisions()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002F9")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LiftButton()
	{
	}
}
