using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002E4")]
[AddComponentMenu("Camera-Control/Mouse Look")]
public class MouseLook : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20002E5")]
	public enum RotationAxes
	{
		[Cpp2IlInjected.Token(Token = "0x4001012")]
		MouseXAndY,
		[Cpp2IlInjected.Token(Token = "0x4001013")]
		MouseX,
		[Cpp2IlInjected.Token(Token = "0x4001014")]
		MouseY
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001009")]
	public RotationAxes axes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400100A")]
	public float sensitivityX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400100B")]
	public float sensitivityY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x400100C")]
	public float minimumX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400100D")]
	public float maximumX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x400100E")]
	public float minimumY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400100F")]
	public float maximumY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001010")]
	private float rotationY;

	[Cpp2IlInjected.Token(Token = "0x6000F13")]
	[Cpp2IlInjected.Address(RVA = "0x403DC0", Offset = "0x402DC0", VA = "0x180403DC0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F14")]
	[Cpp2IlInjected.Address(RVA = "0x4042A0", Offset = "0x4032A0", VA = "0x1804042A0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F15")]
	[Cpp2IlInjected.Address(RVA = "0x404380", Offset = "0x403380", VA = "0x180404380")]
	public MouseLook()
	{
	}
}
