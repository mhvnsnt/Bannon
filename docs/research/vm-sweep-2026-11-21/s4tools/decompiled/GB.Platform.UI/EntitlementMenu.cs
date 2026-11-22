using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.View.UI;
using UnityEngine.UI;

namespace GB.Platform.UI;

[Cpp2IlInjected.Token(Token = "0x200054B")]
public class EntitlementMenu : UIController
{
	[Cpp2IlInjected.Token(Token = "0x200054C")]
	[CompilerGenerated]
	private sealed class _003CSelectButton_003Ed__2 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001B86")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001B87")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001B88")]
		public EntitlementMenu _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000299")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001E84")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700029A")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001E86")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001E81")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CSelectButton_003Ed__2(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001E82")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001E83")]
		[Cpp2IlInjected.Address(RVA = "0x566D50", Offset = "0x565D50", VA = "0x180566D50", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001E85")]
		[Cpp2IlInjected.Address(RVA = "0x566DF0", Offset = "0x565DF0", VA = "0x180566DF0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001B85")]
	public Selectable SelectOnEneable;

	[Cpp2IlInjected.Token(Token = "0x6001E7A")]
	[Cpp2IlInjected.Address(RVA = "0x5669C0", Offset = "0x5659C0", VA = "0x1805669C0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E7B")]
	[Cpp2IlInjected.Address(RVA = "0x566B00", Offset = "0x565B00", VA = "0x180566B00")]
	[IteratorStateMachine(typeof(_003CSelectButton_003Ed__2))]
	private IEnumerator SelectButton()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001E7C")]
	[Cpp2IlInjected.Address(RVA = "0x566B50", Offset = "0x565B50", VA = "0x180566B50")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E7D")]
	[Cpp2IlInjected.Address(RVA = "0x566BB0", Offset = "0x565BB0", VA = "0x180566BB0")]
	public void ButtonStore()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E7E")]
	[Cpp2IlInjected.Address(RVA = "0x566C50", Offset = "0x565C50", VA = "0x180566C50")]
	public void ButtonSupport()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E7F")]
	[Cpp2IlInjected.Address(RVA = "0x566CF0", Offset = "0x565CF0", VA = "0x180566CF0")]
	public void ButtonExit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E80")]
	[Cpp2IlInjected.Address(RVA = "0x566D40", Offset = "0x565D40", VA = "0x180566D40")]
	public EntitlementMenu()
	{
	}
}
