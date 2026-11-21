using System;
using Cpp2IlInjected;
using GB.UI.Beasts;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x200057B")]
public class BeastBasedSelection : MonoBehaviour, ISelectHandler, IEventSystemHandler, IMoveHandler, IDeselectHandler, ISubmitHandler
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200057C")]
	private struct OrderCarrier
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001C99")]
		public int spawnID;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001C9A")]
		public NamebarHandler nameBar;

		[Cpp2IlInjected.Token(Token = "0x6002087")]
		[Cpp2IlInjected.Address(RVA = "0x596EA0", Offset = "0x595EA0", VA = "0x180596EA0")]
		public OrderCarrier(int _id, NamebarHandler _nameBar)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001C89")]
	[SerializeField]
	private OrderCarrier[] _spawnOrders;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001C8A")]
	[SerializeField]
	private BeastMenuManager _beastOwners;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001C8B")]
	private bool _selected;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4001C8C")]
	private int _selectingSpawn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001C8D")]
	private int _lastSelectedPlayerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001C8E")]
	private Camera _cameraRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001C8F")]
	[SerializeField]
	private float _startRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001C90")]
	[SerializeField]
	private Selectable _selectable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001C91")]
	[SerializeField]
	private string _onClickInputCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001C92")]
	[SerializeField]
	private string _kickInputCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001C93")]
	[SerializeField]
	private string _kickTextCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001C94")]
	[SerializeField]
	private bool _showKick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001C95")]
	[SerializeField]
	private string _muteInputCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001C96")]
	[SerializeField]
	private string _muteTextCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001C97")]
	[SerializeField]
	private bool _showMute;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4001C98")]
	private Vector2 _lastMouse;

	[Cpp2IlInjected.Token(Token = "0x170002E1")]
	public int Selection
	{
		[Cpp2IlInjected.Token(Token = "0x6002075")]
		[Cpp2IlInjected.Address(RVA = "0x594620", Offset = "0x593620", VA = "0x180594620")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002076")]
		[Cpp2IlInjected.Address(RVA = "0x594630", Offset = "0x593630", VA = "0x180594630")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002074")]
	[Cpp2IlInjected.Address(RVA = "0x5944D0", Offset = "0x5934D0", VA = "0x1805944D0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002077")]
	[Cpp2IlInjected.Address(RVA = "0x594740", Offset = "0x593740", VA = "0x180594740")]
	public void KickSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002078")]
	[Cpp2IlInjected.Address(RVA = "0x594970", Offset = "0x593970", VA = "0x180594970")]
	public void MuteSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002079")]
	[Cpp2IlInjected.Address(RVA = "0x594C80", Offset = "0x593C80", VA = "0x180594C80")]
	public void InfoSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600207A")]
	[Cpp2IlInjected.Address(RVA = "0x594FA0", Offset = "0x593FA0", VA = "0x180594FA0", Slot = "4")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600207B")]
	[Cpp2IlInjected.Address(RVA = "0x5952A0", Offset = "0x5942A0", VA = "0x1805952A0")]
	private void _beastOwners_OnPositionPlayerChanged(int point, int player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600207C")]
	[Cpp2IlInjected.Address(RVA = "0x5952F0", Offset = "0x5942F0", VA = "0x1805952F0", Slot = "6")]
	public void OnDeselect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600207D")]
	[Cpp2IlInjected.Address(RVA = "0x5955E0", Offset = "0x5945E0", VA = "0x1805955E0")]
	private void UpdateSelectionVisuals()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600207E")]
	[Cpp2IlInjected.Address(RVA = "0x595850", Offset = "0x594850", VA = "0x180595850")]
	private void UpdateUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600207F")]
	[Cpp2IlInjected.Address(RVA = "0x595D40", Offset = "0x594D40", VA = "0x180595D40", Slot = "5")]
	public void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002080")]
	[Cpp2IlInjected.Address(RVA = "0x595DA0", Offset = "0x594DA0", VA = "0x180595DA0")]
	public void ReselectLast()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002081")]
	[Cpp2IlInjected.Address(RVA = "0x595E70", Offset = "0x594E70", VA = "0x180595E70")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002082")]
	[Cpp2IlInjected.Address(RVA = "0x595E90", Offset = "0x594E90", VA = "0x180595E90")]
	private void CheckMouseOver()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002083")]
	[Cpp2IlInjected.Address(RVA = "0x5965C0", Offset = "0x5955C0", VA = "0x1805965C0")]
	private void OnClickCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002084")]
	[Cpp2IlInjected.Address(RVA = "0x596AD0", Offset = "0x595AD0", VA = "0x180596AD0")]
	private void CheckButtonPresses()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002085")]
	[Cpp2IlInjected.Address(RVA = "0x596D70", Offset = "0x595D70", VA = "0x180596D70", Slot = "7")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002086")]
	[Cpp2IlInjected.Address(RVA = "0x596D80", Offset = "0x595D80", VA = "0x180596D80")]
	public BeastBasedSelection()
	{
	}
}
