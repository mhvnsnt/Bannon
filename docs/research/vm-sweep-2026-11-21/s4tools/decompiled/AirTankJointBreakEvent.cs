using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000049")]
public class AirTankJointBreakEvent : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400010B")]
	public bool StartNoGravity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400010C")]
	public Rigidbody Rigidbody;

	[Cpp2IlInjected.Token(Token = "0x6000185")]
	[Cpp2IlInjected.Address(RVA = "0x3D2D00", Offset = "0x3D1D00", VA = "0x1803D2D00")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000186")]
	[Cpp2IlInjected.Address(RVA = "0x3D2E50", Offset = "0x3D1E50", VA = "0x1803D2E50")]
	private void OnJointBreak(float breakForce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000187")]
	[Cpp2IlInjected.Address(RVA = "0x3D2F10", Offset = "0x3D1F10", VA = "0x1803D2F10")]
	public AirTankJointBreakEvent()
	{
	}
}
