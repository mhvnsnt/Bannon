using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002AE")]
public class HijackedCameraTracker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000E33")]
	public Actor[] actors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000E34")]
	public Vector3 position;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000E35")]
	public Vector3 rotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000E36")]
	public float FOV;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000E37")]
	[Space]
	public bool track;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000E38")]
	public Vector3 offset;

	[Cpp2IlInjected.Token(Token = "0x6000DF3")]
	[Cpp2IlInjected.Address(RVA = "0x7BF800", Offset = "0x7BE800", VA = "0x1807BF800")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DF4")]
	[Cpp2IlInjected.Address(RVA = "0x7BF850", Offset = "0x7BE850", VA = "0x1807BF850")]
	private void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DF5")]
	[Cpp2IlInjected.Address(RVA = "0x7C0070", Offset = "0x7BF070", VA = "0x1807C0070")]
	private void GetActors()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DF6")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public HijackedCameraTracker()
	{
	}
}
