using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006DA")]
public abstract class ButtonOptionHandler<T> : MonoBehaviour, IMoveHandler, IEventSystemHandler, ISelectHandler, IPointerClickHandler, ISubmitHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40022C0")]
	[SerializeField]
	protected string prefSerializeString;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40022C1")]
	[SerializeField]
	protected TextMeshProUGUI valueField;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40022C2")]
	[SerializeField]
	protected LocalisedText locValueField;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40022C3")]
	private Selectable _selectable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40022C4")]
	protected T currentValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40022C5")]
	[SerializeField]
	protected T defaultValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40022C6")]
	[SerializeField]
	protected T minimumValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40022C7")]
	[SerializeField]
	protected T maximumValue;

	[Cpp2IlInjected.Token(Token = "0x1700043C")]
	protected Selectable Selectable
	{
		[Cpp2IlInjected.Token(Token = "0x600290A")]
		[Cpp2IlInjected.Address(RVA = "0xE5D2F0", Offset = "0xE5C2F0", VA = "0x180E5D2F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600290B")]
	[Cpp2IlInjected.Address(RVA = "0xE5D400", Offset = "0xE5C400", VA = "0x180E5D400", Slot = "8")]
	public virtual void Initialise(T startVal, bool useUpdateValue = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600290C")]
	[Cpp2IlInjected.Address(RVA = "0xE5D420", Offset = "0xE5C420", VA = "0x180E5D420", Slot = "9")]
	public virtual void Initialise(T startVal, T minVal, T maxVal)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600290D")]
	[Cpp2IlInjected.Address(Slot = "10")]
	protected abstract void UpdateValueField();

	[Cpp2IlInjected.Token(Token = "0x600290E")]
	[Cpp2IlInjected.Address(RVA = "0x551330", Offset = "0x550330", VA = "0x180551330")]
	public T GetValue()
	{
		return (T)null;
	}

	[Cpp2IlInjected.Token(Token = "0x600290F")]
	[Cpp2IlInjected.Address(Slot = "11")]
	public abstract void SetValue(T value);

	[Cpp2IlInjected.Token(Token = "0x6002910")]
	[Cpp2IlInjected.Address(Slot = "12")]
	protected abstract void DecrementValue();

	[Cpp2IlInjected.Token(Token = "0x6002911")]
	[Cpp2IlInjected.Address(Slot = "13")]
	protected abstract void IncrementValue();

	[Cpp2IlInjected.Token(Token = "0x6002912")]
	[Cpp2IlInjected.Address(RVA = "0xE5D440", Offset = "0xE5C440", VA = "0x180E5D440", Slot = "14")]
	public virtual void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002913")]
	[Cpp2IlInjected.Address(Slot = "15")]
	public abstract void OnSelect(BaseEventData eventData);

	[Cpp2IlInjected.Token(Token = "0x6002914")]
	[Cpp2IlInjected.Address(RVA = "0xE5D4E0", Offset = "0xE5C4E0", VA = "0x180E5D4E0", Slot = "16")]
	public virtual void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002915")]
	[Cpp2IlInjected.Address(RVA = "0xE5D640", Offset = "0xE5C640", VA = "0x180E5D640", Slot = "17")]
	public virtual void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002916")]
	[Cpp2IlInjected.Address(RVA = "0xE5D7E0", Offset = "0xE5C7E0", VA = "0x180E5D7E0")]
	protected void PlayValueChangeAudio()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002917")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected ButtonOptionHandler()
	{
	}
}
