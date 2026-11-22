using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Utils.Animation;

[Cpp2IlInjected.Token(Token = "0x20003B9")]
[RequireComponent(typeof(TextMesh))]
public class TextSwapOnControllerType : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400151A")]
	public string xBoxControllerText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400151B")]
	public string keyboardMouseText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400151C")]
	private TextMesh textMesh;

	[Cpp2IlInjected.Token(Token = "0x6001401")]
	[Cpp2IlInjected.Address(RVA = "0x490090", Offset = "0x48F090", VA = "0x180490090")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001402")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public TextSwapOnControllerType()
	{
	}
}
