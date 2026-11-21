using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000226")]
public class CraneSeat : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000A80")]
	public CraneController craneController;

	[Cpp2IlInjected.Token(Token = "0x6000B25")]
	[Cpp2IlInjected.Address(RVA = "0x77E120", Offset = "0x77D120", VA = "0x18077E120")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B26")]
	[Cpp2IlInjected.Address(RVA = "0x77E140", Offset = "0x77D140", VA = "0x18077E140")]
	private void OnTriggerEnter(Collider otherCollider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B27")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CraneSeat()
	{
	}
}
