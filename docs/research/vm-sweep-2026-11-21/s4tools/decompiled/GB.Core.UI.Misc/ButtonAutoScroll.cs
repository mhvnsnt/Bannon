using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

namespace GB.Core.UI.Misc;

[Cpp2IlInjected.Token(Token = "0x20007B0")]
internal class ButtonAutoScroll : MonoBehaviour, ISelectHandler, IEventSystemHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400271E")]
	public RectTransform viewport;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400271F")]
	public RectTransform contents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002720")]
	public RectTransform otherEffecter;

	[Cpp2IlInjected.Token(Token = "0x6002F1F")]
	[Cpp2IlInjected.Address(RVA = "0x6BCDB0", Offset = "0x6BBDB0", VA = "0x1806BCDB0", Slot = "4")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F20")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ButtonAutoScroll()
	{
	}
}
