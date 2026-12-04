using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200023E")]
public class Fan_rotation : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000B26")]
	public float speed;

	[Cpp2IlInjected.Token(Token = "0x6000BA5")]
	[Cpp2IlInjected.Address(RVA = "0x78CB90", Offset = "0x78BB90", VA = "0x18078CB90")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BA6")]
	[Cpp2IlInjected.Address(RVA = "0x38B060", Offset = "0x38A060", VA = "0x18038B060")]
	public Fan_rotation()
	{
	}
}
