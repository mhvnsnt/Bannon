using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

[Cpp2IlInjected.Token(Token = "0x200001D")]
public class ColorSelectEvent : MonoBehaviour, ISelectHandler, IEventSystemHandler, ISubmitHandler, ICancelHandler, IPointerClickHandler, IPointerEnterHandler
{
	[Cpp2IlInjected.Token(Token = "0x200001E")]
	public delegate void ItemSelected(ushort uid);

	[Cpp2IlInjected.Token(Token = "0x200001F")]
	public delegate void ItemSubmit(ushort uid);

	[Cpp2IlInjected.Token(Token = "0x2000020")]
	public delegate void ItemCancel();

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000082")]
	public ushort ColorDatabaseUID;

	[Cpp2IlInjected.Token(Token = "0x14000001")]
	public event ItemSelected Selected
	{
		[Cpp2IlInjected.Token(Token = "0x60000A0")]
		[Cpp2IlInjected.Address(RVA = "0x3C9A60", Offset = "0x3C8A60", VA = "0x1803C9A60")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60000A1")]
		[Cpp2IlInjected.Address(RVA = "0x3C9AF0", Offset = "0x3C8AF0", VA = "0x1803C9AF0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000002")]
	public event ItemSubmit Submit
	{
		[Cpp2IlInjected.Token(Token = "0x60000A2")]
		[Cpp2IlInjected.Address(RVA = "0x3C9B80", Offset = "0x3C8B80", VA = "0x1803C9B80")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60000A3")]
		[Cpp2IlInjected.Address(RVA = "0x3C9C10", Offset = "0x3C8C10", VA = "0x1803C9C10")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000003")]
	public event ItemCancel Cancel
	{
		[Cpp2IlInjected.Token(Token = "0x60000A4")]
		[Cpp2IlInjected.Address(RVA = "0x3C9CA0", Offset = "0x3C8CA0", VA = "0x1803C9CA0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60000A5")]
		[Cpp2IlInjected.Address(RVA = "0x3C9D30", Offset = "0x3C8D30", VA = "0x1803C9D30")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60000A6")]
	[Cpp2IlInjected.Address(RVA = "0x3C9DC0", Offset = "0x3C8DC0", VA = "0x1803C9DC0", Slot = "4")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000A7")]
	[Cpp2IlInjected.Address(RVA = "0x3C9DE0", Offset = "0x3C8DE0", VA = "0x1803C9DE0", Slot = "5")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000A8")]
	[Cpp2IlInjected.Address(RVA = "0x3C9DE0", Offset = "0x3C8DE0", VA = "0x1803C9DE0", Slot = "7")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000A9")]
	[Cpp2IlInjected.Address(RVA = "0x3C9E00", Offset = "0x3C8E00", VA = "0x1803C9E00", Slot = "6")]
	public void OnCancel(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000AA")]
	[Cpp2IlInjected.Address(RVA = "0x3C9DC0", Offset = "0x3C8DC0", VA = "0x1803C9DC0")]
	private void SendSelectedEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000AB")]
	[Cpp2IlInjected.Address(RVA = "0x3C9DE0", Offset = "0x3C8DE0", VA = "0x1803C9DE0")]
	private void SendSubmitEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000AC")]
	[Cpp2IlInjected.Address(RVA = "0x3C9E00", Offset = "0x3C8E00", VA = "0x1803C9E00")]
	private void SendCancelEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000AD")]
	[Cpp2IlInjected.Address(RVA = "0x3C9DC0", Offset = "0x3C8DC0", VA = "0x1803C9DC0", Slot = "8")]
	public void OnPointerEnter(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60000AE")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ColorSelectEvent()
	{
	}
}
