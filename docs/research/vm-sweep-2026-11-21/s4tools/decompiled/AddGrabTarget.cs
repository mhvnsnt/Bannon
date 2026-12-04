using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000003")]
public class AddGrabTarget : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000003")]
	public Vector3 offset;

	[Cpp2IlInjected.Token(Token = "0x6000007")]
	[Cpp2IlInjected.Address(RVA = "0x3BE100", Offset = "0x3BD100", VA = "0x1803BE100")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000008")]
	[Cpp2IlInjected.Address(RVA = "0x3BE4D0", Offset = "0x3BD4D0", VA = "0x1803BE4D0")]
	public AddGrabTarget()
	{
	}
}
