using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Events;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200018B")]
[RequireComponent(typeof(ButtonBack))]
public class Menu_Base : MonoBehaviour, IPointerExitHandler, IEventSystemHandler, IPointerEnterHandler, ISelectHandler, IDeselectHandler
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200018C")]
	public class ButtonChangeEvent : UnityEvent<Menu_Base>
	{
		[Cpp2IlInjected.Token(Token = "0x6000855")]
		[Cpp2IlInjected.Address(RVA = "0x730FF0", Offset = "0x72FFF0", VA = "0x180730FF0")]
		public ButtonChangeEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000656")]
	private Button btn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000657")]
	public Text rightText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000658")]
	private Text leftText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000659")]
	protected GlobalManager manager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400065A")]
	public object[] Values;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400065B")]
	public int CurrentValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x400065C")]
	public Color hoverColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x400065D")]
	public Color selectedColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x400065E")]
	public Color defaultColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400065F")]
	public ButtonChangeEvent OnChange;

	[Cpp2IlInjected.Token(Token = "0x6000844")]
	[Cpp2IlInjected.Address(RVA = "0x730430", Offset = "0x72F430", VA = "0x180730430", Slot = "8")]
	public virtual void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000845")]
	[Cpp2IlInjected.Address(RVA = "0x730680", Offset = "0x72F680", VA = "0x180730680")]
	public void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000846")]
	[Cpp2IlInjected.Address(RVA = "0x730760", Offset = "0x72F760", VA = "0x180730760")]
	private void NextValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000847")]
	[Cpp2IlInjected.Address(RVA = "0x7307D0", Offset = "0x72F7D0", VA = "0x1807307D0", Slot = "9")]
	public virtual object GetValue()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000848")]
	[Cpp2IlInjected.Address(RVA = "0x730800", Offset = "0x72F800", VA = "0x180730800")]
	private void PrevValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000849")]
	[Cpp2IlInjected.Address(RVA = "0x730860", Offset = "0x72F860", VA = "0x180730860", Slot = "10")]
	protected virtual void UpdateValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600084A")]
	[Cpp2IlInjected.Address(RVA = "0x730950", Offset = "0x72F950", VA = "0x180730950", Slot = "11")]
	public virtual string GetRightString(object value)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600084B")]
	[Cpp2IlInjected.Address(RVA = "0x730760", Offset = "0x72F760", VA = "0x180730760")]
	public void OnClick()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600084C")]
	[Cpp2IlInjected.Address(RVA = "0x730800", Offset = "0x72F800", VA = "0x180730800")]
	public void OnAlternateClick()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600084D")]
	[Cpp2IlInjected.Address(RVA = "0x730980", Offset = "0x72F980", VA = "0x180730980", Slot = "4")]
	public void OnPointerExit(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600084E")]
	[Cpp2IlInjected.Address(RVA = "0x7309F0", Offset = "0x72F9F0", VA = "0x1807309F0", Slot = "5")]
	public void OnPointerEnter(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600084F")]
	[Cpp2IlInjected.Address(RVA = "0x730A60", Offset = "0x72FA60", VA = "0x180730A60", Slot = "6")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000850")]
	[Cpp2IlInjected.Address(RVA = "0x730980", Offset = "0x72F980", VA = "0x180730980", Slot = "7")]
	public void OnDeselect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000851")]
	[Cpp2IlInjected.Address(RVA = "0x730AD0", Offset = "0x72FAD0", VA = "0x180730AD0")]
	public void SetValue(object value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000852")]
	[Cpp2IlInjected.Address(RVA = "0x730C00", Offset = "0x72FC00", VA = "0x180730C00", Slot = "12")]
	public virtual void RefreshValues()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000853")]
	[Cpp2IlInjected.Address(RVA = "0x730C50", Offset = "0x72FC50", VA = "0x180730C50")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000854")]
	[Cpp2IlInjected.Address(RVA = "0x730F90", Offset = "0x72FF90", VA = "0x180730F90")]
	public Menu_Base()
	{
	}
}
