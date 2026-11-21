using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Events;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006DB")]
public class ImageOptionButton : ButtonOptionHandler<int>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40022C8")]
	[SerializeField]
	private LocalizeTextureWithAspectRatioEvent _image;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40022C9")]
	[SerializeField]
	private string _codeStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40022CA")]
	[SerializeField]
	private UnityEvent onChange;

	[Cpp2IlInjected.Token(Token = "0x6002918")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "15")]
	public override void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002919")]
	[Cpp2IlInjected.Address(RVA = "0x621960", Offset = "0x620960", VA = "0x180621960", Slot = "11")]
	public override void SetValue(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600291A")]
	[Cpp2IlInjected.Address(RVA = "0x621980", Offset = "0x620980", VA = "0x180621980", Slot = "12")]
	protected override void DecrementValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600291B")]
	[Cpp2IlInjected.Address(RVA = "0x6219B0", Offset = "0x6209B0", VA = "0x1806219B0", Slot = "13")]
	protected override void IncrementValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600291C")]
	[Cpp2IlInjected.Address(RVA = "0x6219E0", Offset = "0x6209E0", VA = "0x1806219E0", Slot = "10")]
	protected override void UpdateValueField()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600291D")]
	[Cpp2IlInjected.Address(RVA = "0x621B20", Offset = "0x620B20", VA = "0x180621B20")]
	public ImageOptionButton()
	{
	}
}
