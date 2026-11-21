using Cpp2IlInjected;
using TMPro;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000F7")]
public class PingDisplay : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40003DD")]
	public TMP_Text _valueText;

	[Cpp2IlInjected.Token(Token = "0x6000521")]
	[Cpp2IlInjected.Address(RVA = "0x5496D0", Offset = "0x5486D0", VA = "0x1805496D0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000522")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PingDisplay()
	{
	}
}
