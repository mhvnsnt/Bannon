using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006D9")]
public class BoolOptionHandler : ButtonOptionHandler<bool>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40022BD")]
	[SerializeField]
	private string trueText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40022BE")]
	[SerializeField]
	private string falseText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40022BF")]
	[SerializeField]
	public BoolValueChanged OnValueAltered;

	[Cpp2IlInjected.Token(Token = "0x6002902")]
	[Cpp2IlInjected.Address(RVA = "0x621530", Offset = "0x620530", VA = "0x180621530", Slot = "8")]
	public override void Initialise(bool StartValue, bool useUpdateValue = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002903")]
	[Cpp2IlInjected.Address(RVA = "0x6215B0", Offset = "0x6205B0", VA = "0x1806215B0", Slot = "9")]
	public override void Initialise(bool startVal, bool minVal, bool maxVal)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002904")]
	[Cpp2IlInjected.Address(RVA = "0x621640", Offset = "0x620640", VA = "0x180621640", Slot = "12")]
	protected override void DecrementValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002905")]
	[Cpp2IlInjected.Address(RVA = "0x6216A0", Offset = "0x6206A0", VA = "0x1806216A0", Slot = "13")]
	protected override void IncrementValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002906")]
	[Cpp2IlInjected.Address(RVA = "0x621700", Offset = "0x620700", VA = "0x180621700", Slot = "11")]
	public override void SetValue(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002907")]
	[Cpp2IlInjected.Address(RVA = "0x621720", Offset = "0x620720", VA = "0x180621720", Slot = "10")]
	protected override void UpdateValueField()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002908")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "15")]
	public override void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002909")]
	[Cpp2IlInjected.Address(RVA = "0x6218D0", Offset = "0x6208D0", VA = "0x1806218D0")]
	public BoolOptionHandler()
	{
	}
}
