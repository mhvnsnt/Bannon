using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

[Cpp2IlInjected.Token(Token = "0x2000043")]
public class VoiceSelectEvent : MonoBehaviour, ISelectHandler, IEventSystemHandler, ISubmitHandler, ICancelHandler, IPointerClickHandler, IPointerEnterHandler
{
	[Cpp2IlInjected.Token(Token = "0x2000044")]
	public delegate void ItemSelected(string voice);

	[Cpp2IlInjected.Token(Token = "0x2000045")]
	public delegate void ItemSubmit(string voice);

	[Cpp2IlInjected.Token(Token = "0x2000046")]
	public delegate void ItemCancel();

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40000FB")]
	public string Voice;

	[Cpp2IlInjected.Token(Token = "0x14000005")]
	public event ItemSelected Selected
	{
		[Cpp2IlInjected.Token(Token = "0x6000159")]
		[Cpp2IlInjected.Address(RVA = "0x3D1F00", Offset = "0x3D0F00", VA = "0x1803D1F00")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600015A")]
		[Cpp2IlInjected.Address(RVA = "0x3D1F90", Offset = "0x3D0F90", VA = "0x1803D1F90")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000006")]
	public event ItemSubmit Submit
	{
		[Cpp2IlInjected.Token(Token = "0x600015B")]
		[Cpp2IlInjected.Address(RVA = "0x3D2020", Offset = "0x3D1020", VA = "0x1803D2020")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600015C")]
		[Cpp2IlInjected.Address(RVA = "0x3D20B0", Offset = "0x3D10B0", VA = "0x1803D20B0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000007")]
	public event ItemCancel Cancel
	{
		[Cpp2IlInjected.Token(Token = "0x600015D")]
		[Cpp2IlInjected.Address(RVA = "0x3D2140", Offset = "0x3D1140", VA = "0x1803D2140")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600015E")]
		[Cpp2IlInjected.Address(RVA = "0x3D21D0", Offset = "0x3D11D0", VA = "0x1803D21D0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600015F")]
	[Cpp2IlInjected.Address(RVA = "0x3D2260", Offset = "0x3D1260", VA = "0x1803D2260", Slot = "4")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000160")]
	[Cpp2IlInjected.Address(RVA = "0x3D2280", Offset = "0x3D1280", VA = "0x1803D2280", Slot = "5")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000161")]
	[Cpp2IlInjected.Address(RVA = "0x3D2280", Offset = "0x3D1280", VA = "0x1803D2280", Slot = "7")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000162")]
	[Cpp2IlInjected.Address(RVA = "0x3C9E00", Offset = "0x3C8E00", VA = "0x1803C9E00", Slot = "6")]
	public void OnCancel(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000163")]
	[Cpp2IlInjected.Address(RVA = "0x3D2260", Offset = "0x3D1260", VA = "0x1803D2260")]
	private void SendSelectedEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000164")]
	[Cpp2IlInjected.Address(RVA = "0x3D2280", Offset = "0x3D1280", VA = "0x1803D2280")]
	private void SendSubmitEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000165")]
	[Cpp2IlInjected.Address(RVA = "0x3C9E00", Offset = "0x3C8E00", VA = "0x1803C9E00")]
	private void SendCancelEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000166")]
	[Cpp2IlInjected.Address(RVA = "0x3D2260", Offset = "0x3D1260", VA = "0x1803D2260", Slot = "8")]
	public void OnPointerEnter(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000167")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public VoiceSelectEvent()
	{
	}
}
