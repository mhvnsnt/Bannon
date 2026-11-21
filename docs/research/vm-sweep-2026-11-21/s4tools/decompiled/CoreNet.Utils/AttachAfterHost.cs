using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003A6")]
public class AttachAfterHost : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40014F1")]
	public GameObject ObjectToAttachTo;

	[Cpp2IlInjected.Token(Token = "0x60013AF")]
	[Cpp2IlInjected.Address(RVA = "0x48C930", Offset = "0x48B930", VA = "0x18048C930")]
	public void Attach()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013B0")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public AttachAfterHost()
	{
	}
}
