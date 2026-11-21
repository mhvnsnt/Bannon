using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.UI;

[Cpp2IlInjected.Token(Token = "0x2000766")]
public class UIControllerFallback : UIController
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40025F9")]
	[SerializeField]
	private Vector3 _vrMorphSize;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x40025FA")]
	[SerializeField]
	private Vector2 _vrMorphDelta;

	[Cpp2IlInjected.Token(Token = "0x6002D35")]
	[Cpp2IlInjected.Address(RVA = "0x67A040", Offset = "0x679040", VA = "0x18067A040")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D36")]
	[Cpp2IlInjected.Address(RVA = "0x67A4A0", Offset = "0x6794A0", VA = "0x18067A4A0")]
	public UIControllerFallback()
	{
	}
}
