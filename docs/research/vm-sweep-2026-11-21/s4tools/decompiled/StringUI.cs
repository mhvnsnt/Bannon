using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200013C")]
public class StringUI : MonoBehaviour, ISubmitHandler, IEventSystemHandler, IPointerClickHandler, IMoveHandler
{
	[Cpp2IlInjected.Token(Token = "0x200013D")]
	public delegate void OptionChanged(int intValue);

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40004F0")]
	public string Title;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40004F1")]
	public string[] StringArray;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40004F2")]
	public MoveDirection IncreaseDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40004F3")]
	public MoveDirection DecreaseDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40004F4")]
	public Button ThisButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40004F5")]
	public Text TitleText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40004F6")]
	public Text StringText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40004F8")]
	private int _currentValue;

	[Cpp2IlInjected.Token(Token = "0x1700009B")]
	public int CurrentValue
	{
		[Cpp2IlInjected.Token(Token = "0x600067D")]
		[Cpp2IlInjected.Address(RVA = "0x566F50", Offset = "0x565F50", VA = "0x180566F50")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600067E")]
		[Cpp2IlInjected.Address(RVA = "0x6ADE00", Offset = "0x6ACE00", VA = "0x1806ADE00")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000010")]
	public event OptionChanged OnChange
	{
		[Cpp2IlInjected.Token(Token = "0x600067B")]
		[Cpp2IlInjected.Address(RVA = "0x6ADCE0", Offset = "0x6ACCE0", VA = "0x1806ADCE0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600067C")]
		[Cpp2IlInjected.Address(RVA = "0x6ADD70", Offset = "0x6ACD70", VA = "0x1806ADD70")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600067F")]
	[Cpp2IlInjected.Address(RVA = "0x6ADE70", Offset = "0x6ACE70", VA = "0x1806ADE70", Slot = "4")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000680")]
	[Cpp2IlInjected.Address(RVA = "0x6ADEB0", Offset = "0x6ACEB0", VA = "0x1806ADEB0", Slot = "5")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000681")]
	[Cpp2IlInjected.Address(RVA = "0x6ADF20", Offset = "0x6ACF20", VA = "0x1806ADF20", Slot = "6")]
	public void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000682")]
	[Cpp2IlInjected.Address(RVA = "0x6ADFA0", Offset = "0x6ACFA0", VA = "0x1806ADFA0")]
	public void SetStringArray(string[] stringArray, int stringIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000683")]
	[Cpp2IlInjected.Address(RVA = "0x6ADE70", Offset = "0x6ACE70", VA = "0x1806ADE70")]
	public void IncreaseIndex()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000684")]
	[Cpp2IlInjected.Address(RVA = "0x6ADFF0", Offset = "0x6ACFF0", VA = "0x1806ADFF0")]
	public void DecreaseIndex()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000685")]
	[Cpp2IlInjected.Address(RVA = "0x6AE030", Offset = "0x6AD030", VA = "0x1806AE030")]
	private void SetStringText()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000686")]
	[Cpp2IlInjected.Address(RVA = "0x6AE080", Offset = "0x6AD080", VA = "0x1806AE080")]
	private void SendEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000687")]
	[Cpp2IlInjected.Address(RVA = "0x6AE0A0", Offset = "0x6AD0A0", VA = "0x1806AE0A0")]
	public StringUI()
	{
	}
}
