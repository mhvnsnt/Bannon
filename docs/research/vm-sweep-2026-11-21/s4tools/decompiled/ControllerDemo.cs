using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002B7")]
public class ControllerDemo : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000E93")]
	public Color glowColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000E94")]
	private Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000E95")]
	private Rigidbody rb_controller;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000E96")]
	private Rigidbody rb_cross;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000E97")]
	private Rigidbody rb_circle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000E98")]
	private Rigidbody rb_square;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000E99")]
	private Rigidbody rb_triangle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000E9A")]
	private Rigidbody rb_up;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000E9B")]
	private Rigidbody rb_down;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000E9C")]
	private Rigidbody rb_left;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000E9D")]
	private Rigidbody rb_right;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000E9E")]
	private Rigidbody rb_l1;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000E9F")]
	private Rigidbody rb_l2;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000EA0")]
	private Rigidbody rb_r1;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000EA1")]
	private Rigidbody rb_r2;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000EA2")]
	private Rigidbody rb_share;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000EA3")]
	private Rigidbody rb_options;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4000EA4")]
	private Rigidbody rb_PS;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000EA5")]
	private Rigidbody rb_touchPad;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4000EA6")]
	private Rigidbody rb_leftStick;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4000EA7")]
	private Rigidbody rb_rightStick;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000EA8")]
	private Rigidbody rb_leftStickTip;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4000EA9")]
	private Rigidbody rb_leftStickBase;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4000EAA")]
	private Renderer rend_controller;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4000EAB")]
	private Renderer rend_cross;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4000EAC")]
	private Renderer rend_circle;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4000EAD")]
	private Renderer rend_square;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4000EAE")]
	private Renderer rend_triangle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4000EAF")]
	private Renderer rend_up;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4000EB0")]
	private Renderer rend_down;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4000EB1")]
	private Renderer rend_left;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x4000EB2")]
	private Renderer rend_right;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x4000EB3")]
	private Renderer rend_l1;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x4000EB4")]
	private Renderer rend_l2;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x4000EB5")]
	private Renderer rend_r1;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x4000EB6")]
	private Renderer rend_r2;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x4000EB7")]
	private Renderer rend_share;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x4000EB8")]
	private Renderer rend_options;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x4000EB9")]
	private Renderer rend_PS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x4000EBA")]
	private Renderer rend_touchPad;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x4000EBB")]
	private Renderer rend_leftStick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
	[Cpp2IlInjected.Token(Token = "0x4000EBC")]
	private Renderer rend_rightStick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
	[Cpp2IlInjected.Token(Token = "0x4000EBD")]
	private Vector3 leftStickDefaultPos;

	[Cpp2IlInjected.Token(Token = "0x6000E1D")]
	[Cpp2IlInjected.Address(RVA = "0x7C8AD0", Offset = "0x7C7AD0", VA = "0x1807C8AD0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E1E")]
	[Cpp2IlInjected.Address(RVA = "0x7CA610", Offset = "0x7C9610", VA = "0x1807CA610")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E1F")]
	[Cpp2IlInjected.Address(RVA = "0x7CC510", Offset = "0x7CB510", VA = "0x1807CC510")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E20")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ControllerDemo()
	{
	}
}
