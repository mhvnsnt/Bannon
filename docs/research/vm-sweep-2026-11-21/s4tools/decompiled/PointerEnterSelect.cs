using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x2000158")]
public class PointerEnterSelect : MonoBehaviour, IPointerEnterHandler, IEventSystemHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400056F")]
	private Selectable selectable;

	[Cpp2IlInjected.Token(Token = "0x600072A")]
	[Cpp2IlInjected.Address(RVA = "0x6BA300", Offset = "0x6B9300", VA = "0x1806BA300")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600072B")]
	[Cpp2IlInjected.Address(RVA = "0x6BA340", Offset = "0x6B9340", VA = "0x1806BA340", Slot = "4")]
	public void OnPointerEnter(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600072C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PointerEnterSelect()
	{
	}
}
