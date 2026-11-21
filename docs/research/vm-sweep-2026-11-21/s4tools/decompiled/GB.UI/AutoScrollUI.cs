using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006D1")]
public class AutoScrollUI : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400229D")]
	private RectTransform selfXForm;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400229E")]
	private RectTransform parentXForm;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400229F")]
	private Graphic contentRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40022A0")]
	[SerializeField]
	private float scrollSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40022A1")]
	[SerializeField]
	private float edgeDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40022A2")]
	private bool timerActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40022A3")]
	private float timer;

	[Cpp2IlInjected.Token(Token = "0x60028DA")]
	[Cpp2IlInjected.Address(RVA = "0x61F070", Offset = "0x61E070", VA = "0x18061F070")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028DB")]
	[Cpp2IlInjected.Address(RVA = "0x61F1B0", Offset = "0x61E1B0", VA = "0x18061F1B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028DC")]
	[Cpp2IlInjected.Address(RVA = "0x61F700", Offset = "0x61E700", VA = "0x18061F700")]
	public AutoScrollUI()
	{
	}
}
