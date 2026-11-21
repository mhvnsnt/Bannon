using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x2000661")]
public class EscalationManager : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000662")]
	[CompilerGenerated]
	private sealed class _003CEscalationRoutine_003Ed__31 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400212C")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400212D")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400212E")]
		public EscalationManager _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170003D2")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60026B1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170003D3")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60026B3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60026AE")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CEscalationRoutine_003Ed__31(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60026AF")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60026B0")]
		[Cpp2IlInjected.Address(RVA = "0x6023A0", Offset = "0x6013A0", VA = "0x1806023A0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60026B2")]
		[Cpp2IlInjected.Address(RVA = "0x6025B0", Offset = "0x6015B0", VA = "0x1806025B0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400211E")]
	private List<EscalationBase> allEscalations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400211F")]
	private List<EscalationBase> minorEscalations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002120")]
	private List<EscalationBase> majorEscalations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002121")]
	private List<EscalationBase> finalEscalations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002122")]
	private bool _allowMinors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x39")]
	[Cpp2IlInjected.Token(Token = "0x4002123")]
	private bool _allowMajors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3A")]
	[Cpp2IlInjected.Token(Token = "0x4002124")]
	private bool _allowFinals;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3B")]
	[Cpp2IlInjected.Token(Token = "0x4002125")]
	private bool _canEscalateOnPlayerDeath;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4002126")]
	private float _escalationDuration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002127")]
	private float _escalationTimeRemaining;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002128")]
	private Coroutine escalationRoutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002129")]
	private Dictionary<string, EscalationData> escalationSceneData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400212A")]
	private GameManagerNew _gm;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400212B")]
	public Action OnSetupComplete;

	[Cpp2IlInjected.Token(Token = "0x170003CF")]
	public bool CanEscalate
	{
		[Cpp2IlInjected.Token(Token = "0x600269E")]
		[Cpp2IlInjected.Address(RVA = "0x600F20", Offset = "0x5FFF20", VA = "0x180600F20")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003D0")]
	public float EscalationDuration
	{
		[Cpp2IlInjected.Token(Token = "0x600269F")]
		[Cpp2IlInjected.Address(RVA = "0x38B0B0", Offset = "0x38A0B0", VA = "0x18038B0B0")]
		get
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003D1")]
	public float EscalationTimeRemaining
	{
		[Cpp2IlInjected.Token(Token = "0x60026A0")]
		[Cpp2IlInjected.Address(RVA = "0x5A3300", Offset = "0x5A2300", VA = "0x1805A3300")]
		get
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60026A1")]
	[Cpp2IlInjected.Address(RVA = "0x600F40", Offset = "0x5FFF40", VA = "0x180600F40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026A2")]
	[Cpp2IlInjected.Address(RVA = "0x601390", Offset = "0x600390", VA = "0x180601390")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026A3")]
	[Cpp2IlInjected.Address(RVA = "0x601770", Offset = "0x600770", VA = "0x180601770")]
	private void OnNetRoundOrganiserStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026A4")]
	[Cpp2IlInjected.Address(RVA = "0x6019B0", Offset = "0x6009B0", VA = "0x1806019B0")]
	private void NetRoundOrganiser_OnGameSetup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026A5")]
	[Cpp2IlInjected.Address(RVA = "0x601A50", Offset = "0x600A50", VA = "0x180601A50")]
	private void NetRoundOrganiser_OnGameStart()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026A6")]
	[Cpp2IlInjected.Address(RVA = "0x601AC0", Offset = "0x600AC0", VA = "0x180601AC0")]
	private void OnActorStateChanged(Actor actor, int connectionId, Actor.ActorState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026A7")]
	[Cpp2IlInjected.Address(RVA = "0x601BA0", Offset = "0x600BA0", VA = "0x180601BA0")]
	public void Setup(string sceneName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026A8")]
	[Cpp2IlInjected.Address(RVA = "0x6020C0", Offset = "0x6010C0", VA = "0x1806020C0")]
	public bool RegisterEscalation(EscalationBase escalation)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026A9")]
	[Cpp2IlInjected.Address(RVA = "0x602170", Offset = "0x601170", VA = "0x180602170")]
	private bool IsAllowedEscalation(EscalationBase escalation)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026AA")]
	[Cpp2IlInjected.Address(RVA = "0x601A50", Offset = "0x600A50", VA = "0x180601A50")]
	private void StartEscalationTimer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026AB")]
	[Cpp2IlInjected.Address(RVA = "0x6021C0", Offset = "0x6011C0", VA = "0x1806021C0")]
	private void StopEscalationTimer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026AC")]
	[Cpp2IlInjected.Address(RVA = "0x602230", Offset = "0x601230", VA = "0x180602230")]
	[IteratorStateMachine(typeof(_003CEscalationRoutine_003Ed__31))]
	private IEnumerator EscalationRoutine()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026AD")]
	[Cpp2IlInjected.Address(RVA = "0x602280", Offset = "0x601280", VA = "0x180602280")]
	public EscalationManager()
	{
	}
}
