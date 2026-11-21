using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Stages._Prototype.Scripts;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002D1")]
public class SimpleBuoyancy : SimpleBuoyancyCollider
{
	[Cpp2IlInjected.Token(Token = "0x20002D2")]
	[CompilerGenerated]
	private sealed class _003CDelayedSetup_003Ed__29 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000F99")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000F9A")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000F9B")]
		public SimpleBuoyancy _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000133")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000EAB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000134")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000EAD")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000EA8")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayedSetup_003Ed__29(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000EA9")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000EAA")]
		[Cpp2IlInjected.Address(RVA = "0x7DE8C0", Offset = "0x7DD8C0", VA = "0x1807DE8C0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000EAC")]
		[Cpp2IlInjected.Address(RVA = "0x7DEA40", Offset = "0x7DDA40", VA = "0x1807DEA40", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F83")]
	public bool IsEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000F84")]
	public float offset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000F85")]
	public float force;

	[Cpp2IlInjected.Token(Token = "0x4000F86")]
	private static readonly float FORCE_MULTIPLIER;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000F87")]
	[Range(0.1f, 0.5f)]
	public float forceFalloff;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000F88")]
	public bool alignToVector;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000F89")]
	public Vector3 alignmentVector;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000F8A")]
	public bool sinkOverTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000F8B")]
	public float sinkAmount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000F8C")]
	public float stability;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000F8D")]
	public float speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000F8E")]
	public bool makeRipples;

	[Cpp2IlInjected.FieldOffset(Offset = "0x61")]
	[Cpp2IlInjected.Token(Token = "0x4000F8F")]
	public bool makeSplashes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x62")]
	[Cpp2IlInjected.Token(Token = "0x4000F90")]
	public bool makeBubbles;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000F91")]
	[SerializeField]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000F92")]
	private float originalDrag;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4000F93")]
	private float originalAngularDrag;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000F94")]
	private bool isSynced;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4000F95")]
	private Vector3 lastRipplePosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000F96")]
	private Vector3 lastSplashPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4000F97")]
	private bool isReady;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000F98")]
	public List<SimpleBuoyancyCollider> BuoyancyColliders;

	[Cpp2IlInjected.Token(Token = "0x17000131")]
	public int FirstActiveLiquid
	{
		[Cpp2IlInjected.Token(Token = "0x6000E92")]
		[Cpp2IlInjected.Address(RVA = "0x7DA310", Offset = "0x7D9310", VA = "0x1807DA310")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000132")]
	public List<int> ActiveLiquid
	{
		[Cpp2IlInjected.Token(Token = "0x6000E93")]
		[Cpp2IlInjected.Address(RVA = "0x7DA3C0", Offset = "0x7D93C0", VA = "0x1807DA3C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000E94")]
	[Cpp2IlInjected.Address(RVA = "0x7DA4E0", Offset = "0x7D94E0", VA = "0x1807DA4E0", Slot = "5")]
	protected override void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E95")]
	[Cpp2IlInjected.Address(RVA = "0x7DA5D0", Offset = "0x7D95D0", VA = "0x1807DA5D0", Slot = "6")]
	protected override void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E96")]
	[Cpp2IlInjected.Address(RVA = "0x7DA7F0", Offset = "0x7D97F0", VA = "0x1807DA7F0", Slot = "4")]
	protected override void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E97")]
	[Cpp2IlInjected.Address(RVA = "0x7DAF50", Offset = "0x7D9F50", VA = "0x1807DAF50")]
	[IteratorStateMachine(typeof(_003CDelayedSetup_003Ed__29))]
	private IEnumerator DelayedSetup()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000E98")]
	[Cpp2IlInjected.Address(RVA = "0x7DAFA0", Offset = "0x7D9FA0", VA = "0x1807DAFA0")]
	public static Liquid InsideLiquidCheck(Bounds bounds)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000E99")]
	[Cpp2IlInjected.Address(RVA = "0x7DB3C0", Offset = "0x7DA3C0", VA = "0x1807DB3C0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E9A")]
	[Cpp2IlInjected.Address(RVA = "0x7DB540", Offset = "0x7DA540", VA = "0x1807DB540")]
	private bool SetupRigidBody()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000E9B")]
	[Cpp2IlInjected.Address(RVA = "0x7DB880", Offset = "0x7DA880", VA = "0x1807DB880")]
	public bool ShouldUpdate()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000E9C")]
	[Cpp2IlInjected.Address(RVA = "0x7DB9D0", Offset = "0x7DA9D0", VA = "0x1807DB9D0")]
	public void FixedUpdateImpl()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E9D")]
	[Cpp2IlInjected.Address(RVA = "0x7DC7F0", Offset = "0x7DB7F0", VA = "0x1807DC7F0")]
	private void WorkoutLiquidEffects(LiquidData liquid, bool sinking, float drag, float angularDrag, Vector3 velocity, Vector3 angularVelocity)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E9E")]
	[Cpp2IlInjected.Address(RVA = "0x7DCA50", Offset = "0x7DBA50", VA = "0x1807DCA50")]
	private void DoEffects(Liquid liquid, Vector3 position)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E9F")]
	[Cpp2IlInjected.Address(RVA = "0x7DCCA0", Offset = "0x7DBCA0", VA = "0x1807DCCA0")]
	public void AlignToVector(Vector3 forcePoint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EA0")]
	[Cpp2IlInjected.Address(RVA = "0x7DCD40", Offset = "0x7DBD40", VA = "0x1807DCD40")]
	private Vector3 AlignmentToque()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000EA1")]
	[Cpp2IlInjected.Address(RVA = "0x7DD540", Offset = "0x7DC540", VA = "0x1807DD540")]
	public void AddBuoyancyCollider(SimpleBuoyancyCollider buoyancyCollider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EA2")]
	[Cpp2IlInjected.Address(RVA = "0x7DD6C0", Offset = "0x7DC6C0", VA = "0x1807DD6C0")]
	public void RemoveBuoyancyCollider(SimpleBuoyancyCollider buoyancyCollider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EA3")]
	[Cpp2IlInjected.Address(RVA = "0x7DD850", Offset = "0x7DC850", VA = "0x1807DD850")]
	private bool GetActiveLiquids(List<Liquid> cache)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000EA4")]
	[Cpp2IlInjected.Address(RVA = "0x7DDA50", Offset = "0x7DCA50", VA = "0x1807DDA50")]
	private void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EA5")]
	[Cpp2IlInjected.Address(RVA = "0x7DE7B0", Offset = "0x7DD7B0", VA = "0x1807DE7B0")]
	public SimpleBuoyancy()
	{
	}
}
