using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006DE")]
public class IntSliderOptionHandler : ButtonOptionHandler<int>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40022CF")]
	[SerializeField]
	private int valueIncrement;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x40022D0")]
	[SerializeField]
	private bool roundClicksToIncrement;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40022D1")]
	[SerializeField]
	private Slider sliderRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40022D2")]
	[SerializeField]
	public IntValueChanged OnValueAltered;

	[Cpp2IlInjected.Token(Token = "0x6002927")]
	[Cpp2IlInjected.Address(RVA = "0x622110", Offset = "0x621110", VA = "0x180622110", Slot = "8")]
	public override void Initialise(int StartValue, bool useUpdateValue = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002928")]
	[Cpp2IlInjected.Address(RVA = "0x6221E0", Offset = "0x6211E0", VA = "0x1806221E0", Slot = "9")]
	public override void Initialise(int startVal, int minVal, int maxVal)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002929")]
	[Cpp2IlInjected.Address(RVA = "0x6222C0", Offset = "0x6212C0", VA = "0x1806222C0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600292A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600292B")]
	[Cpp2IlInjected.Address(RVA = "0x622430", Offset = "0x621430", VA = "0x180622430", Slot = "12")]
	protected override void DecrementValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600292C")]
	[Cpp2IlInjected.Address(RVA = "0x622460", Offset = "0x621460", VA = "0x180622460", Slot = "13")]
	protected override void IncrementValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600292D")]
	[Cpp2IlInjected.Address(RVA = "0x621960", Offset = "0x620960", VA = "0x180621960", Slot = "11")]
	public override void SetValue(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600292E")]
	[Cpp2IlInjected.Address(RVA = "0x622490", Offset = "0x621490", VA = "0x180622490", Slot = "10")]
	protected override void UpdateValueField()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600292F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "15")]
	public override void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002930")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "16")]
	public override void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002931")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "17")]
	public override void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002932")]
	[Cpp2IlInjected.Address(RVA = "0x622500", Offset = "0x621500", VA = "0x180622500")]
	public IntSliderOptionHandler()
	{
	}
}
