using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Environment;

[Cpp2IlInjected.Token(Token = "0x2000815")]
public class CustomBreakEvent : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400290D")]
	[SerializeField]
	private UnityEvent OnBreakOccured;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400290E")]
	[SerializeField]
	private bool RunClientside;

	[Cpp2IlInjected.Token(Token = "0x6003198")]
	[Cpp2IlInjected.Address(RVA = "0x6EAF60", Offset = "0x6E9F60", VA = "0x1806EAF60")]
	private void OnJointBreak(float force)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003199")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CustomBreakEvent()
	{
	}
}
