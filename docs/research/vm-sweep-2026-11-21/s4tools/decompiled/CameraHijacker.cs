using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002AD")]
public class CameraHijacker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000E30")]
	public Vector3 cameraPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000E31")]
	public Vector3 cameraRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000E32")]
	public bool hijack;

	[Cpp2IlInjected.Token(Token = "0x6000DF0")]
	[Cpp2IlInjected.Address(RVA = "0x7BF480", Offset = "0x7BE480", VA = "0x1807BF480")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DF1")]
	[Cpp2IlInjected.Address(RVA = "0x7BF4D0", Offset = "0x7BE4D0", VA = "0x1807BF4D0")]
	private void HijackCamera()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DF2")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CameraHijacker()
	{
	}
}
