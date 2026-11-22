using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x200079B")]
public class CostumeMultiModalHandler : ModalHandler
{
	[Cpp2IlInjected.Token(Token = "0x200079C")]
	private class CostumeModalStatus
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40026C2")]
		public int _controlID;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x40026C3")]
		public bool _ready;

		[Cpp2IlInjected.FieldOffset(Offset = "0x15")]
		[Cpp2IlInjected.Token(Token = "0x40026C4")]
		public bool _nulled;

		[Cpp2IlInjected.Token(Token = "0x6002E9E")]
		[Cpp2IlInjected.Address(RVA = "0x6939F0", Offset = "0x6929F0", VA = "0x1806939F0")]
		public CostumeModalStatus(int id)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200079D")]
	[CompilerGenerated]
	private sealed class _003CCountdownCoroutine_003Ed__13 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40026C5")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40026C6")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40026C7")]
		public CostumeMultiModalHandler _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170004AF")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002EA2")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004B0")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002EA4")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002E9F")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CCountdownCoroutine_003Ed__13(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002EA0")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002EA1")]
		[Cpp2IlInjected.Address(RVA = "0x693A00", Offset = "0x692A00", VA = "0x180693A00", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002EA3")]
		[Cpp2IlInjected.Address(RVA = "0x693BF0", Offset = "0x692BF0", VA = "0x180693BF0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40026BC")]
	[SerializeField]
	private CostumeSelectModal[] ModalRefs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40026BD")]
	private CostumeModalStatus[] ModalStatuses;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40026BE")]
	[SerializeField]
	private Text CountdownUI;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40026BF")]
	[SerializeField]
	private float CountdownTimerLength;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x40026C0")]
	private float countdownTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40026C1")]
	private Coroutine countdownCoroutine;

	[Cpp2IlInjected.Token(Token = "0x6002E94")]
	[Cpp2IlInjected.Address(RVA = "0x692EF0", Offset = "0x691EF0", VA = "0x180692EF0", Slot = "5")]
	public override void PreInitialise(List<object> parameters)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E95")]
	[Cpp2IlInjected.Address(RVA = "0x693260", Offset = "0x692260", VA = "0x180693260")]
	public void AlertHandlerPlayerReady(int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E96")]
	[Cpp2IlInjected.Address(RVA = "0x6932B0", Offset = "0x6922B0", VA = "0x1806932B0")]
	public void CheckStartTimer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E97")]
	[Cpp2IlInjected.Address(RVA = "0x6934C0", Offset = "0x6924C0", VA = "0x1806934C0")]
	public void AlertHandlerPlayerUnready(int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E98")]
	[Cpp2IlInjected.Address(RVA = "0x693510", Offset = "0x692510", VA = "0x180693510")]
	public void AlertHandlerNulled(int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E99")]
	[Cpp2IlInjected.Address(RVA = "0x693610", Offset = "0x692610", VA = "0x180693610")]
	public void AlertHandlerUnnulled(int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E9A")]
	[Cpp2IlInjected.Address(RVA = "0x693690", Offset = "0x692690", VA = "0x180693690")]
	[IteratorStateMachine(typeof(_003CCountdownCoroutine_003Ed__13))]
	private IEnumerator CountdownCoroutine()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002E9B")]
	[Cpp2IlInjected.Address(RVA = "0x6936E0", Offset = "0x6926E0", VA = "0x1806936E0")]
	private void StopGameStartCountdown()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E9C")]
	[Cpp2IlInjected.Address(RVA = "0x6937B0", Offset = "0x6927B0", VA = "0x1806937B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E9D")]
	[Cpp2IlInjected.Address(RVA = "0x693990", Offset = "0x692990", VA = "0x180693990")]
	public CostumeMultiModalHandler()
	{
	}
}
