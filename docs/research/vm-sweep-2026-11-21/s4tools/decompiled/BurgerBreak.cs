using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200026C")]
public class BurgerBreak : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200026D")]
	[Flags]
	public enum BreakLocation
	{
		[Cpp2IlInjected.Token(Token = "0x4000CAA")]
		Top = 1,
		[Cpp2IlInjected.Token(Token = "0x4000CAB")]
		Bottom = 2,
		[Cpp2IlInjected.Token(Token = "0x4000CAC")]
		Left = 4,
		[Cpp2IlInjected.Token(Token = "0x4000CAD")]
		Right = 8
	}

	[Cpp2IlInjected.Token(Token = "0x200026E")]
	[CompilerGenerated]
	private sealed class _003CBreakRoutine_003Ed__30 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000CAE")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000CAF")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000CB0")]
		public WaitForSeconds waitForSeconds;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4000CB1")]
		public BurgerBreak _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700010E")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000CAD")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700010F")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000CAF")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000CAA")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CBreakRoutine_003Ed__30(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000CAB")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000CAC")]
		[Cpp2IlInjected.Address(RVA = "0x7A9FA0", Offset = "0x7A8FA0", VA = "0x1807A9FA0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000CAE")]
		[Cpp2IlInjected.Address(RVA = "0x7AA040", Offset = "0x7A9040", VA = "0x1807AA040", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200026F")]
	[CompilerGenerated]
	private sealed class _003CBreakFirstSide_003Ed__34 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000CB2")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000CB3")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000CB4")]
		public BurgerBreak _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000110")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000CB3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000111")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000CB5")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000CB0")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CBreakFirstSide_003Ed__34(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000CB1")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000CB2")]
		[Cpp2IlInjected.Address(RVA = "0x7AA090", Offset = "0x7A9090", VA = "0x1807AA090", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000CB4")]
		[Cpp2IlInjected.Address(RVA = "0x7AA190", Offset = "0x7A9190", VA = "0x1807AA190", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000270")]
	[CompilerGenerated]
	private sealed class _003CBreakSecondSide_003Ed__35 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000CB5")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000CB6")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000CB7")]
		public BurgerBreak _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000112")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000CB9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000113")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000CBB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000CB6")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CBreakSecondSide_003Ed__35(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000CB7")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000CB8")]
		[Cpp2IlInjected.Address(RVA = "0x7AA1E0", Offset = "0x7A91E0", VA = "0x1807AA1E0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000CBA")]
		[Cpp2IlInjected.Address(RVA = "0x7AA2E0", Offset = "0x7A92E0", VA = "0x1807AA2E0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000271")]
	[CompilerGenerated]
	private sealed class _003CBreakApplyForce_003Ed__37 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000CB8")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000CB9")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000CBA")]
		public BurgerBreak _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000114")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000CBF")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000115")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000CC1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000CBC")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CBreakApplyForce_003Ed__37(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000CBD")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000CBE")]
		[Cpp2IlInjected.Address(RVA = "0x7AA330", Offset = "0x7A9330", VA = "0x1807AA330", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000CC0")]
		[Cpp2IlInjected.Address(RVA = "0x7AA600", Offset = "0x7A9600", VA = "0x1807AA600", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000C8F")]
	private float m_ImpulseMagnitude;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000C90")]
	public GameObject WheelAxle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000C91")]
	public float TimeBetweenBreakingPieces;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000C92")]
	private RandomBreak[] m_ConnectedBreakablePieces;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000C93")]
	private Joint[] m_ConnectedJoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000C94")]
	private int m_LastBreak;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000C95")]
	private bool m_Broken;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000C96")]
	private WheelRotator m_WheelRotator;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000C97")]
	private GameObject m_WheelTop;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000C98")]
	private Rigidbody m_Rigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000C99")]
	private Transform m_WheelFrameTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000C9A")]
	private Vector3 m_WheelAxlePosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000C9B")]
	private GameObject m_BurgerTop;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000C9C")]
	private Matrix4x4 m_InvAxleTransformNoSpin;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4000C9D")]
	private BreakLocation m_AllowedFirstBreakLocations;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC4")]
	[Cpp2IlInjected.Token(Token = "0x4000C9E")]
	private BreakLocation m_AllowedSecondBreakLocations;

	[Cpp2IlInjected.Token(Token = "0x4000C9F")]
	private const float k_BreakTopMin = -60f;

	[Cpp2IlInjected.Token(Token = "0x4000CA0")]
	private const float k_BreakTopMax = 60f;

	[Cpp2IlInjected.Token(Token = "0x4000CA1")]
	private const float k_BreakBottomMin = -120f;

	[Cpp2IlInjected.Token(Token = "0x4000CA2")]
	private const float k_BreakBottomMax = 120f;

	[Cpp2IlInjected.Token(Token = "0x4000CA3")]
	private const float k_BreakLeftMin = -120f;

	[Cpp2IlInjected.Token(Token = "0x4000CA4")]
	private const float k_BreakLeftMax = -60f;

	[Cpp2IlInjected.Token(Token = "0x4000CA5")]
	private const float k_BreakRightMin = 60f;

	[Cpp2IlInjected.Token(Token = "0x4000CA6")]
	private const float k_BreakRightMax = 120f;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000CA7")]
	private WaitForSeconds m_WaitTimeBetweenBreakingPieces;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4000CA8")]
	private WaitForSeconds m_WaitBreakApplyForce;

	[Cpp2IlInjected.Token(Token = "0x6000C9B")]
	[Cpp2IlInjected.Address(RVA = "0x7A8930", Offset = "0x7A7930", VA = "0x1807A8930")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C9C")]
	[Cpp2IlInjected.Address(RVA = "0x7A9350", Offset = "0x7A8350", VA = "0x1807A9350")]
	[ContextMenu("Break")]
	public void Break()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C9D")]
	[Cpp2IlInjected.Address(RVA = "0x7A93C0", Offset = "0x7A83C0", VA = "0x1807A93C0")]
	public void ScheduleBreak(WaitForSeconds waitForSeconds, float burgerBreakImpulse, BreakLocation allowedFirstBreakLocations, BreakLocation allowedSecondBreakLocations)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C9E")]
	[Cpp2IlInjected.Address(RVA = "0x7A9440", Offset = "0x7A8440", VA = "0x1807A9440")]
	[IteratorStateMachine(typeof(_003CBreakRoutine_003Ed__30))]
	private IEnumerator BreakRoutine(WaitForSeconds waitForSeconds)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000C9F")]
	[Cpp2IlInjected.Address(RVA = "0x7A94A0", Offset = "0x7A84A0", VA = "0x1807A94A0")]
	private bool IsWheelSpinningTooFast()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000CA0")]
	[Cpp2IlInjected.Address(RVA = "0x7A95C0", Offset = "0x7A85C0", VA = "0x1807A95C0")]
	private bool IsOkToBreakFirstSide()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000CA1")]
	[Cpp2IlInjected.Address(RVA = "0x7A97C0", Offset = "0x7A87C0", VA = "0x1807A97C0")]
	private bool IsOkToBreakSecondSide()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000CA2")]
	[Cpp2IlInjected.Address(RVA = "0x7A99C0", Offset = "0x7A89C0", VA = "0x1807A99C0")]
	[IteratorStateMachine(typeof(_003CBreakFirstSide_003Ed__34))]
	private IEnumerator BreakFirstSide()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000CA3")]
	[Cpp2IlInjected.Address(RVA = "0x7A9A10", Offset = "0x7A8A10", VA = "0x1807A9A10")]
	[IteratorStateMachine(typeof(_003CBreakSecondSide_003Ed__35))]
	private IEnumerator BreakSecondSide()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000CA4")]
	[Cpp2IlInjected.Address(RVA = "0x7A9A60", Offset = "0x7A8A60", VA = "0x1807A9A60")]
	private void BreakSide()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CA5")]
	[Cpp2IlInjected.Address(RVA = "0x7A9CA0", Offset = "0x7A8CA0", VA = "0x1807A9CA0")]
	[IteratorStateMachine(typeof(_003CBreakApplyForce_003Ed__37))]
	private IEnumerator BreakApplyForce()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000CA6")]
	[Cpp2IlInjected.Address(RVA = "0x7A9CF0", Offset = "0x7A8CF0", VA = "0x1807A9CF0")]
	private bool CheckBreakLocation(Vector3 position, BreakLocation allowedBreakMask)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000CA7")]
	[Cpp2IlInjected.Address(RVA = "0x7A9E30", Offset = "0x7A8E30", VA = "0x1807A9E30")]
	private float CalculateAngleAroundTheWheel(Vector3 position)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000CA8")]
	[Cpp2IlInjected.Address(RVA = "0x7A9ED0", Offset = "0x7A8ED0", VA = "0x1807A9ED0")]
	private bool TestBreakLocationFlag(BreakLocation mask, BreakLocation flag)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000CA9")]
	[Cpp2IlInjected.Address(RVA = "0x7A9EE0", Offset = "0x7A8EE0", VA = "0x1807A9EE0")]
	public BurgerBreak()
	{
	}
}
