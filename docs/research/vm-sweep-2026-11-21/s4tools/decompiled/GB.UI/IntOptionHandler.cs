using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006DD")]
public class IntOptionHandler : ButtonOptionHandler<int>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40022CB")]
	[SerializeField]
	private int valueIncrement;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x40022CC")]
	[SerializeField]
	private bool loop;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40022CD")]
	[SerializeField]
	public string[] valueNameOverrides;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40022CE")]
	[SerializeField]
	public IntValueChanged OnValueAltered;

	[Cpp2IlInjected.Token(Token = "0x600291F")]
	[Cpp2IlInjected.Address(RVA = "0x621BC0", Offset = "0x620BC0", VA = "0x180621BC0", Slot = "8")]
	public override void Initialise(int StartValue, bool useUpdateValue = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002920")]
	[Cpp2IlInjected.Address(RVA = "0x621C40", Offset = "0x620C40", VA = "0x180621C40", Slot = "9")]
	public override void Initialise(int startVal, int minVal, int maxVal)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002921")]
	[Cpp2IlInjected.Address(RVA = "0x621CD0", Offset = "0x620CD0", VA = "0x180621CD0", Slot = "12")]
	protected override void DecrementValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002922")]
	[Cpp2IlInjected.Address(RVA = "0x621D40", Offset = "0x620D40", VA = "0x180621D40", Slot = "13")]
	protected override void IncrementValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002923")]
	[Cpp2IlInjected.Address(RVA = "0x621960", Offset = "0x620960", VA = "0x180621960", Slot = "11")]
	public override void SetValue(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002924")]
	[Cpp2IlInjected.Address(RVA = "0x621DB0", Offset = "0x620DB0", VA = "0x180621DB0", Slot = "10")]
	protected override void UpdateValueField()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002925")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "15")]
	public override void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002926")]
	[Cpp2IlInjected.Address(RVA = "0x6220A0", Offset = "0x6210A0", VA = "0x1806220A0")]
	public IntOptionHandler()
	{
	}
}
