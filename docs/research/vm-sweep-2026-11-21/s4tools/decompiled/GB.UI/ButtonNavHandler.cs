using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006D4")]
public class ButtonNavHandler : MonoBehaviour, IMoveHandler, IEventSystemHandler, ISelectHandler, IDeselectHandler, IPointerEnterHandler
{
	[Cpp2IlInjected.Token(Token = "0x20006D5")]
	[CompilerGenerated]
	private sealed class _003CDelayedSelectRoutine_003Ed__25 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40022B4")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40022B5")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40022B6")]
		public Selectable selection;

		[Cpp2IlInjected.Token(Token = "0x1700043A")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60028FB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700043B")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60028FD")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60028F8")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayedSelectRoutine_003Ed__25(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60028F9")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60028FA")]
		[Cpp2IlInjected.Address(RVA = "0x6212A0", Offset = "0x6202A0", VA = "0x1806212A0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60028FC")]
		[Cpp2IlInjected.Address(RVA = "0x6212F0", Offset = "0x6202F0", VA = "0x1806212F0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40022A6")]
	[SerializeField]
	[Tooltip("Add a reference to a disabled GameObject here, that will be enabled when this button is selected")]
	private GameObject onSelectAdditionalGameObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40022A7")]
	[SerializeField]
	[Tooltip("As above, but for component references")]
	private MonoBehaviour[] onSelectAdditionalComponents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40022A8")]
	[SerializeField]
	private float sizeIncreasePercentOnSelect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40022A9")]
	[SerializeField]
	private float sizeIncreaseWobbleOnSelect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40022AA")]
	[SerializeField]
	private float sizeIncreaseWobbleSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40022AB")]
	[SerializeField]
	private bool allowNonButtonMoveActions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x35")]
	[Cpp2IlInjected.Token(Token = "0x40022AC")]
	[SerializeField]
	private bool handleSelectionWhenDisabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40022AD")]
	[SerializeField]
	private GameObject overrideWobbleGO;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40022AE")]
	private Transform _wobbleTransformCached;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40022AF")]
	private bool isSelected;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x40022B0")]
	private Vector3 cachedStartingScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40022B1")]
	private Selectable selectable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40022B2")]
	private Navigation storedNavigation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40022B3")]
	private IMoveHandler[] nonButtonMoveHandlers;

	[Cpp2IlInjected.Token(Token = "0x17000439")]
	public Transform WobbleTransformCached
	{
		[Cpp2IlInjected.Token(Token = "0x60028EB")]
		[Cpp2IlInjected.Address(RVA = "0x620010", Offset = "0x61F010", VA = "0x180620010")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60028EC")]
	[Cpp2IlInjected.Address(RVA = "0x620230", Offset = "0x61F230", VA = "0x180620230")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028ED")]
	[Cpp2IlInjected.Address(RVA = "0x620420", Offset = "0x61F420", VA = "0x180620420")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028EE")]
	[Cpp2IlInjected.Address(RVA = "0x620430", Offset = "0x61F430", VA = "0x180620430")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028EF")]
	[Cpp2IlInjected.Address(RVA = "0x6205E0", Offset = "0x61F5E0", VA = "0x1806205E0")]
	public Selectable GetNextSelectable(AxisEventData eventData)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60028F0")]
	[Cpp2IlInjected.Address(RVA = "0x620830", Offset = "0x61F830", VA = "0x180620830")]
	private Selectable GetNextAvailableButton(MoveDirection direction)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60028F1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void TriggerMoveHandlers(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028F2")]
	[Cpp2IlInjected.Address(RVA = "0x620AE0", Offset = "0x61FAE0", VA = "0x180620AE0", Slot = "4")]
	public void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028F3")]
	[Cpp2IlInjected.Address(RVA = "0x620BF0", Offset = "0x61FBF0", VA = "0x180620BF0", Slot = "7")]
	public void OnPointerEnter(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028F4")]
	[Cpp2IlInjected.Address(RVA = "0x620D10", Offset = "0x61FD10", VA = "0x180620D10", Slot = "5")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028F5")]
	[Cpp2IlInjected.Address(RVA = "0x620F90", Offset = "0x61FF90", VA = "0x180620F90")]
	[IteratorStateMachine(typeof(_003CDelayedSelectRoutine_003Ed__25))]
	private IEnumerator DelayedSelectRoutine(Selectable selection)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60028F6")]
	[Cpp2IlInjected.Address(RVA = "0x620FE0", Offset = "0x61FFE0", VA = "0x180620FE0", Slot = "6")]
	public void OnDeselect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028F7")]
	[Cpp2IlInjected.Address(RVA = "0x621240", Offset = "0x620240", VA = "0x180621240")]
	public ButtonNavHandler()
	{
	}
}
