using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cinemachine;
using Cpp2IlInjected;
using GB.Menu;
using GB.Platform.Utils;
using GB.View;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Events;
using UnityEngine.UI;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x200071C")]
public class BaseMenuScreen : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200071D")]
	public class CancelEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6002B75")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public CancelEvent()
		{
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200071E")]
	public class SubmitEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6002B76")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public SubmitEvent()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200071F")]
	[CompilerGenerated]
	private sealed class _003CDelayedSelectRoutine_003Ed__51 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400245C")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400245D")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400245E")]
		public Selectable selection;

		[Cpp2IlInjected.Token(Token = "0x17000472")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002B7A")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000473")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002B7C")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002B77")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayedSelectRoutine_003Ed__51(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002B78")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002B79")]
		[Cpp2IlInjected.Address(RVA = "0x6212A0", Offset = "0x6202A0", VA = "0x1806212A0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002B7B")]
		[Cpp2IlInjected.Address(RVA = "0x6560A0", Offset = "0x6550A0", VA = "0x1806560A0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400243A")]
	[SerializeField]
	public Selectable defaultSelection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400243B")]
	[SerializeField]
	public Selectable defaultSelectionFallback;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400243C")]
	public Selectable previousSelection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400243D")]
	[SerializeField]
	private bool _selectOnEnable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400243E")]
	protected MenuController _currentController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400243F")]
	[SerializeField]
	private bool ShowConfirmButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4002440")]
	[SerializeField]
	private PlatformBools ShowCancelButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002441")]
	[SerializeField]
	private string overrideAcceptString;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002442")]
	[SerializeField]
	private string overrideCancelString;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002443")]
	[SerializeField]
	private GameObject cameraTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002444")]
	[SerializeField]
	private bool alwaysShow;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4002445")]
	private float posSmoothTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4002446")]
	private Vector3 velocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4002447")]
	private Vector3 velocity2;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4002448")]
	private Transform followTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4002449")]
	private Vector3 followStartPos;

	[Cpp2IlInjected.Token(Token = "0x400244A")]
	private const float kInputLockTime = 0.55f;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA4")]
	[Cpp2IlInjected.Token(Token = "0x400244B")]
	private bool inputEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x400244C")]
	private float inputLockTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x400244D")]
	private AnimFloat alphaAnim;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x400244E")]
	private float fadeTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x400244F")]
	private CanvasGroup cg;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4002450")]
	public CancelEvent cancelEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4002451")]
	public SubmitEvent submitEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4002452")]
	private Quaternion startRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4002453")]
	private float rotLerpVal;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
	[Cpp2IlInjected.Token(Token = "0x4002454")]
	private float rotLerpSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4002455")]
	public Vector3 cameraOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4002456")]
	private CinemachineVirtualCamera activeCam;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4002457")]
	private CinemachineTransposer camFollowSettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4002458")]
	private Vector3 camFollowOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x4002459")]
	[SerializeField]
	private CameraAnchor _vrAnchorPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x400245A")]
	private bool _selectionActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x129")]
	[Cpp2IlInjected.Token(Token = "0x400245B")]
	private bool _selectLast;

	[Cpp2IlInjected.Token(Token = "0x1700046E")]
	public bool HasFocus
	{
		[Cpp2IlInjected.Token(Token = "0x6002B5E")]
		[Cpp2IlInjected.Address(RVA = "0x652AD0", Offset = "0x651AD0", VA = "0x180652AD0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700046F")]
	public bool IsInputEnabled
	{
		[Cpp2IlInjected.Token(Token = "0x6002B5F")]
		[Cpp2IlInjected.Address(RVA = "0x652BC0", Offset = "0x651BC0", VA = "0x180652BC0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000470")]
	public bool LastSelectLast
	{
		[Cpp2IlInjected.Token(Token = "0x6002B60")]
		[Cpp2IlInjected.Address(RVA = "0x652BD0", Offset = "0x651BD0", VA = "0x180652BD0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000471")]
	public bool SelectionActive
	{
		[Cpp2IlInjected.Token(Token = "0x6002B65")]
		[Cpp2IlInjected.Address(RVA = "0x653A20", Offset = "0x652A20", VA = "0x180653A20")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6002B66")]
		[Cpp2IlInjected.Address(RVA = "0x653A30", Offset = "0x652A30", VA = "0x180653A30")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002B61")]
	[Cpp2IlInjected.Address(RVA = "0x652BE0", Offset = "0x651BE0", VA = "0x180652BE0", Slot = "4")]
	public virtual void OnFocusGained(MenuController controller, bool lastSelect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B62")]
	[Cpp2IlInjected.Address(RVA = "0x653550", Offset = "0x652550", VA = "0x180653550")]
	private void SetupButtoms(bool show)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B63")]
	[Cpp2IlInjected.Address(RVA = "0x6536D0", Offset = "0x6526D0", VA = "0x1806536D0")]
	private void HandleButton(bool show, InputMapActions button, string overrideString)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B64")]
	[Cpp2IlInjected.Address(RVA = "0x653830", Offset = "0x652830", VA = "0x180653830", Slot = "5")]
	public virtual void OnFocusLost()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B67")]
	[Cpp2IlInjected.Address(RVA = "0x653A40", Offset = "0x652A40", VA = "0x180653A40")]
	public void SelectDefault(bool lastSelect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B68")]
	[Cpp2IlInjected.Address(RVA = "0x654410", Offset = "0x653410", VA = "0x180654410")]
	public void Select(Selectable selection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B69")]
	[Cpp2IlInjected.Address(RVA = "0x654620", Offset = "0x653620", VA = "0x180654620")]
	[IteratorStateMachine(typeof(_003CDelayedSelectRoutine_003Ed__51))]
	private IEnumerator DelayedSelectRoutine(Selectable selection)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002B6A")]
	[Cpp2IlInjected.Address(RVA = "0x654670", Offset = "0x653670", VA = "0x180654670")]
	public void Deselect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B6B")]
	[Cpp2IlInjected.Address(RVA = "0x654710", Offset = "0x653710", VA = "0x180654710")]
	private void OnCancel(GBUIInputHandler handler, BaseEventData obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B6C")]
	[Cpp2IlInjected.Address(RVA = "0x654760", Offset = "0x653760", VA = "0x180654760")]
	private void OnSubmit(GBUIInputHandler handler, BaseEventData obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B6D")]
	[Cpp2IlInjected.Address(RVA = "0x654780", Offset = "0x653780", VA = "0x180654780", Slot = "6")]
	protected virtual void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B6E")]
	[Cpp2IlInjected.Address(RVA = "0x6547A0", Offset = "0x6537A0", VA = "0x1806547A0", Slot = "7")]
	protected virtual void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B6F")]
	[Cpp2IlInjected.Address(RVA = "0x6548B0", Offset = "0x6538B0", VA = "0x1806548B0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B70")]
	[Cpp2IlInjected.Address(RVA = "0x6548C0", Offset = "0x6538C0", VA = "0x1806548C0")]
	public void UpdateLastSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B71")]
	[Cpp2IlInjected.Address(RVA = "0x654AD0", Offset = "0x653AD0", VA = "0x180654AD0", Slot = "8")]
	public virtual void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B72")]
	[Cpp2IlInjected.Address(RVA = "0x655290", Offset = "0x654290", VA = "0x180655290")]
	public string DEBUG_Information()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002B73")]
	[Cpp2IlInjected.Address(RVA = "0x655EB0", Offset = "0x654EB0", VA = "0x180655EB0")]
	public BaseMenuScreen()
	{
	}
}
