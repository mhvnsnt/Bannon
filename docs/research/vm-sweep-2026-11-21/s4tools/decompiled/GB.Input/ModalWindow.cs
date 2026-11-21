using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Input;

[Cpp2IlInjected.Token(Token = "0x20005EE")]
public class ModalWindow : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20005EF")]
	[CompilerGenerated]
	private sealed class _003COnEnableAsync_003Ed__10 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001EAE")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001EAF")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001EB0")]
		public ModalWindow _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700037E")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60023B7")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700037F")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60023B9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60023B4")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003COnEnableAsync_003Ed__10(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60023B5")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60023B6")]
		[Cpp2IlInjected.Address(RVA = "0x5C8130", Offset = "0x5C7130", VA = "0x1805C8130", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60023B8")]
		[Cpp2IlInjected.Address(RVA = "0x5C8380", Offset = "0x5C7380", VA = "0x1805C8380", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001EA9")]
	public TextMeshProUGUI text;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001EAA")]
	public Button confirmButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001EAB")]
	public Button cancelButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001EAC")]
	public GameObject defaultUIElement;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001EAD")]
	private Action<UserResponse> responseCallback;

	[Cpp2IlInjected.Token(Token = "0x60023AD")]
	[Cpp2IlInjected.Address(RVA = "0x5C8030", Offset = "0x5C7030", VA = "0x1805C8030")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023AE")]
	[Cpp2IlInjected.Address(RVA = "0x5C8070", Offset = "0x5C7070", VA = "0x1805C8070")]
	public void OnConfirm()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023AF")]
	[Cpp2IlInjected.Address(RVA = "0x5C8090", Offset = "0x5C7090", VA = "0x1805C8090")]
	public void OnCancel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023B0")]
	[Cpp2IlInjected.Address(RVA = "0x5C80B0", Offset = "0x5C70B0", VA = "0x1805C80B0")]
	public void SetText(string text)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023B1")]
	[Cpp2IlInjected.Address(RVA = "0x4B6AE0", Offset = "0x4B5AE0", VA = "0x1804B6AE0")]
	public void SetResponseCallback(Action<UserResponse> responseCallback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023B2")]
	[Cpp2IlInjected.Address(RVA = "0x5C80E0", Offset = "0x5C70E0", VA = "0x1805C80E0")]
	[IteratorStateMachine(typeof(_003COnEnableAsync_003Ed__10))]
	private IEnumerator OnEnableAsync()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60023B3")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ModalWindow()
	{
	}
}
