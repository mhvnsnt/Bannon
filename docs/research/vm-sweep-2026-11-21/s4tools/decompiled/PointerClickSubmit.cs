using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x2000157")]
public class PointerClickSubmit : MonoBehaviour, IPointerClickHandler, IEventSystemHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400056E")]
	public Button ThisButton;

	[Cpp2IlInjected.Token(Token = "0x6000727")]
	[Cpp2IlInjected.Address(RVA = "0x6BA1C0", Offset = "0x6B91C0", VA = "0x1806BA1C0")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000728")]
	[Cpp2IlInjected.Address(RVA = "0x6BA2D0", Offset = "0x6B92D0", VA = "0x1806BA2D0", Slot = "4")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000729")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PointerClickSubmit()
	{
	}
}
