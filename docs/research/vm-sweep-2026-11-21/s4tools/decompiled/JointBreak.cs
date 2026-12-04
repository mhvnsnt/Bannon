using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000162")]
public class JointBreak : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400058D")]
	public float health;

	[Cpp2IlInjected.Token(Token = "0x6000759")]
	[Cpp2IlInjected.Address(RVA = "0x71EC20", Offset = "0x71DC20", VA = "0x18071EC20")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600075A")]
	[Cpp2IlInjected.Address(RVA = "0x71EE60", Offset = "0x71DE60", VA = "0x18071EE60")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600075B")]
	[Cpp2IlInjected.Address(RVA = "0x71EF00", Offset = "0x71DF00", VA = "0x18071EF00")]
	public JointBreak()
	{
	}
}
