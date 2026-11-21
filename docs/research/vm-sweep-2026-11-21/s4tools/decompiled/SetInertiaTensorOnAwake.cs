using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001DE")]
public class SetInertiaTensorOnAwake : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400081A")]
	public float modifier;

	[Cpp2IlInjected.Token(Token = "0x60009B7")]
	[Cpp2IlInjected.Address(RVA = "0x751C70", Offset = "0x750C70", VA = "0x180751C70")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009B8")]
	[Cpp2IlInjected.Address(RVA = "0x38B060", Offset = "0x38A060", VA = "0x18038B060")]
	public SetInertiaTensorOnAwake()
	{
	}
}
