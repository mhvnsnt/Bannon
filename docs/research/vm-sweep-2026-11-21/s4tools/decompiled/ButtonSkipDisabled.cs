using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200001B")]
public class ButtonSkipDisabled : MonoBehaviour, IMoveHandler, IEventSystemHandler, ISelectHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000077")]
	private Selectable _selectableItem;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000078")]
	private Navigation _navigation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000079")]
	private ButtonSkipDisabled[] _otherSelectablesCach;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400007A")]
	[SerializeField]
	public bool _doEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x51")]
	[Cpp2IlInjected.Token(Token = "0x400007B")]
	private bool _setup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x400007C")]
	[SerializeField]
	private int _maxRecurseCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400007D")]
	private IMoveHandler[] _moveEffecter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400007E")]
	[SerializeField]
	private MoveDirection _selectedFallbackDirection;

	[Cpp2IlInjected.Token(Token = "0x1700000A")]
	public Selectable SelectableItem
	{
		[Cpp2IlInjected.Token(Token = "0x600008D")]
		[Cpp2IlInjected.Address(RVA = "0x3C7E80", Offset = "0x3C6E80", VA = "0x1803C7E80")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700000B")]
	public Navigation navigation
	{
		[Cpp2IlInjected.Token(Token = "0x600008E")]
		[Cpp2IlInjected.Address(RVA = "0x3C8090", Offset = "0x3C7090", VA = "0x1803C8090")]
		get
		{
			return default(Navigation);
		}
		[Cpp2IlInjected.Token(Token = "0x600008F")]
		[Cpp2IlInjected.Address(RVA = "0x3C80B0", Offset = "0x3C70B0", VA = "0x1803C80B0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000090")]
	[Cpp2IlInjected.Address(RVA = "0x3C8610", Offset = "0x3C7610", VA = "0x1803C8610")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000091")]
	[Cpp2IlInjected.Address(RVA = "0x3C8620", Offset = "0x3C7620", VA = "0x1803C8620")]
	public void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000092")]
	[Cpp2IlInjected.Address(RVA = "0x3C8990", Offset = "0x3C7990", VA = "0x1803C8990", Slot = "4")]
	public void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000093")]
	[Cpp2IlInjected.Address(RVA = "0x3C8AC0", Offset = "0x3C7AC0", VA = "0x1803C8AC0", Slot = "5")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000094")]
	[Cpp2IlInjected.Address(RVA = "0x3C8BF0", Offset = "0x3C7BF0", VA = "0x1803C8BF0")]
	public void TryToSelect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000095")]
	[Cpp2IlInjected.Address(RVA = "0x3C8D50", Offset = "0x3C7D50", VA = "0x1803C8D50")]
	private void SelectFallback()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000096")]
	[Cpp2IlInjected.Address(RVA = "0x3C8E70", Offset = "0x3C7E70", VA = "0x1803C8E70")]
	public static bool ActiveAndInteractable(Selectable selectable)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000097")]
	[Cpp2IlInjected.Address(RVA = "0x3C9010", Offset = "0x3C8010", VA = "0x1803C9010")]
	public bool ActiveAndInteractable()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000098")]
	[Cpp2IlInjected.Address(RVA = "0x3C9030", Offset = "0x3C8030", VA = "0x1803C9030")]
	public Selectable GetNextSelectable(MoveDirection direction)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000099")]
	[Cpp2IlInjected.Address(RVA = "0x3C9060", Offset = "0x3C8060", VA = "0x1803C9060")]
	public ButtonSkipDisabled GetNextSelectableSkipComponent(MoveDirection direction)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600009A")]
	[Cpp2IlInjected.Address(RVA = "0x3C90A0", Offset = "0x3C80A0", VA = "0x1803C90A0")]
	protected Selectable GetAvalibleButtonOrCallEffect(MoveDirection direction, AxisEventData eventData, int recalls = 10)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600009B")]
	[Cpp2IlInjected.Address(RVA = "0x3C9520", Offset = "0x3C8520", VA = "0x1803C9520")]
	public ButtonSkipDisabled()
	{
	}
}
