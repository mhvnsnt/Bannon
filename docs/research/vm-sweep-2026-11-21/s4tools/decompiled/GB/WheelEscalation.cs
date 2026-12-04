using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB;

[Cpp2IlInjected.Token(Token = "0x2000507")]
public class WheelEscalation : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000508")]
	[CompilerGenerated]
	private sealed class _003CDoFrameEscalation_003Ed__38 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001A01")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001A02")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001A03")]
		public WheelEscalation _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001A04")]
		private int _003CframePiecesToBreak_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x1700026D")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CAF")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700026E")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CB1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001CAC")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDoFrameEscalation_003Ed__38(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CAD")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CAE")]
		[Cpp2IlInjected.Address(RVA = "0x5204D0", Offset = "0x51F4D0", VA = "0x1805204D0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001CB0")]
		[Cpp2IlInjected.Address(RVA = "0x520A40", Offset = "0x51FA40", VA = "0x180520A40", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000509")]
	[CompilerGenerated]
	private sealed class _003CDoSpeedEscalation_003Ed__39 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001A05")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001A06")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001A07")]
		public WheelEscalation _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700026F")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CB5")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000270")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CB7")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001CB2")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDoSpeedEscalation_003Ed__39(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CB3")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CB4")]
		[Cpp2IlInjected.Address(RVA = "0x520A90", Offset = "0x51FA90", VA = "0x180520A90", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001CB6")]
		[Cpp2IlInjected.Address(RVA = "0x520E40", Offset = "0x51FE40", VA = "0x180520E40", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200050A")]
	[CompilerGenerated]
	private sealed class _003CDoCarriageEscalation_003Ed__40 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001A08")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001A09")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001A0A")]
		public WheelEscalation _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001A0B")]
		private int _003CcarriagesToBreak_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x17000271")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CBB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000272")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001CBD")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001CB8")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDoCarriageEscalation_003Ed__40(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CB9")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001CBA")]
		[Cpp2IlInjected.Address(RVA = "0x520E90", Offset = "0x51FE90", VA = "0x180520E90", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001CBC")]
		[Cpp2IlInjected.Address(RVA = "0x521420", Offset = "0x520420", VA = "0x180521420", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40019E3")]
	[SerializeField]
	[Header("Shared")]
	public float EscalationTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40019E4")]
	[SerializeField]
	public float SecondEscalationTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40019E5")]
	[SerializeField]
	public float FinalEscalationTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40019E6")]
	private float nextEscalationTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40019E7")]
	[SerializeField]
	private wheelAxle AxleRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40019E8")]
	private float roundTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40019E9")]
	private bool timerStarted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40019EA")]
	[HideInInspector]
	public float frameMalfunctionChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40019EB")]
	[SerializeField]
	[Space]
	[Header("Frame Malfunction")]
	private List<Rigidbody> PotentialFrameBreaks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40019EC")]
	[SerializeField]
	private AudioClip frameEscalationStartClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40019ED")]
	[SerializeField]
	private ParticleAutoDisable frameEscalationStartParticleEffect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40019EE")]
	[SerializeField]
	private int MinimumBreakFramePieces;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x40019EF")]
	[SerializeField]
	private int MaximumBreakFramePieces;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40019F0")]
	[SerializeField]
	private float MinimumBreakFrameDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x40019F1")]
	[SerializeField]
	private float MaximumBreakFrameDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40019F2")]
	[HideInInspector]
	public float speedMalfunctionChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40019F3")]
	[Space]
	[Header("Speed Malfunction")]
	[SerializeField]
	private AudioClip speedEscalationStartClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40019F4")]
	[SerializeField]
	private ParticleAutoDisable speedEscalationStartParticleEffect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40019F5")]
	[SerializeField]
	private float SpeedMultiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x40019F6")]
	[SerializeField]
	private float ForceMultiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40019F7")]
	[HideInInspector]
	public float carriageMalfunctionChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x40019F8")]
	[SerializeField]
	[Header("Carriage Malfunction")]
	[Space]
	private List<Rigidbody> CarriageRefs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x40019F9")]
	[SerializeField]
	private AudioClip carriageEscalationStartClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x40019FA")]
	[SerializeField]
	private ParticleAutoDisable carriageEscalationStartParticleEffect;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x40019FB")]
	[SerializeField]
	private int MinimumCarriagesToBreak;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAC")]
	[Cpp2IlInjected.Token(Token = "0x40019FC")]
	[SerializeField]
	private int MaximumCarriagesToBreak;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x40019FD")]
	[SerializeField]
	private float MinimumCarriageBreakDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x40019FE")]
	[SerializeField]
	private float MaximumCarriageBreakDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x40019FF")]
	[SerializeField]
	private int[] escalationOrder;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001A00")]
	private int currentEscalationIndex;

	[Cpp2IlInjected.Token(Token = "0x6001CA0")]
	[Cpp2IlInjected.Address(RVA = "0x51F860", Offset = "0x51E860", VA = "0x18051F860")]
	public void SetFrameMalfunctionChance(float newChance)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CA1")]
	[Cpp2IlInjected.Address(RVA = "0x51F8E0", Offset = "0x51E8E0", VA = "0x18051F8E0")]
	public void SetSpeedMalfunctionChance(float newChance)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CA2")]
	[Cpp2IlInjected.Address(RVA = "0x51F960", Offset = "0x51E960", VA = "0x18051F960")]
	public void SetCarriageMalfunctionChance(float newChance)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CA3")]
	[Cpp2IlInjected.Address(RVA = "0x51F9E0", Offset = "0x51E9E0", VA = "0x18051F9E0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CA4")]
	[Cpp2IlInjected.Address(RVA = "0x51FE60", Offset = "0x51EE60", VA = "0x18051FE60")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CA5")]
	[Cpp2IlInjected.Address(RVA = "0x520010", Offset = "0x51F010", VA = "0x180520010")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CA6")]
	[Cpp2IlInjected.Address(RVA = "0x5201D0", Offset = "0x51F1D0", VA = "0x1805201D0")]
	private void BeginTimer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CA7")]
	[Cpp2IlInjected.Address(RVA = "0x5201E0", Offset = "0x51F1E0", VA = "0x1805201E0")]
	private void SelectAndStartEscalation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001CA8")]
	[Cpp2IlInjected.Address(RVA = "0x520310", Offset = "0x51F310", VA = "0x180520310")]
	[IteratorStateMachine(typeof(_003CDoFrameEscalation_003Ed__38))]
	private IEnumerator DoFrameEscalation()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001CA9")]
	[Cpp2IlInjected.Address(RVA = "0x520360", Offset = "0x51F360", VA = "0x180520360")]
	[IteratorStateMachine(typeof(_003CDoSpeedEscalation_003Ed__39))]
	private IEnumerator DoSpeedEscalation()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001CAA")]
	[Cpp2IlInjected.Address(RVA = "0x5203B0", Offset = "0x51F3B0", VA = "0x1805203B0")]
	[IteratorStateMachine(typeof(_003CDoCarriageEscalation_003Ed__40))]
	private IEnumerator DoCarriageEscalation()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001CAB")]
	[Cpp2IlInjected.Address(RVA = "0x520400", Offset = "0x51F400", VA = "0x180520400")]
	public WheelEscalation()
	{
	}
}
