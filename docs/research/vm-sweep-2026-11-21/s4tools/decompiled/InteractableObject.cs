using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using GB.Game.Critters;
using JetBrains.Annotations;
using UnityEngine;
using UnityEngine.Serialization;

[Cpp2IlInjected.Token(Token = "0x20000E4")]
public class InteractableObject : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20000E5")]
	public enum Priority
	{
		[Cpp2IlInjected.Token(Token = "0x400038A")]
		Ignore,
		[Cpp2IlInjected.Token(Token = "0x400038B")]
		Lowest,
		[Cpp2IlInjected.Token(Token = "0x400038C")]
		Low,
		[Cpp2IlInjected.Token(Token = "0x400038D")]
		Medium,
		[Cpp2IlInjected.Token(Token = "0x400038E")]
		High,
		[Cpp2IlInjected.Token(Token = "0x400038F")]
		Highest,
		[Cpp2IlInjected.Token(Token = "0x4000390")]
		Forced
	}

	[Cpp2IlInjected.Token(Token = "0x20000E6")]
	public enum Damage
	{
		[Cpp2IlInjected.Token(Token = "0x4000392")]
		Ignore,
		[Cpp2IlInjected.Token(Token = "0x4000393")]
		Default,
		[Cpp2IlInjected.Token(Token = "0x4000394")]
		Object,
		[Cpp2IlInjected.Token(Token = "0x4000395")]
		Punch,
		[Cpp2IlInjected.Token(Token = "0x4000396")]
		Kick,
		[Cpp2IlInjected.Token(Token = "0x4000397")]
		DivingKick,
		[Cpp2IlInjected.Token(Token = "0x4000398")]
		Headbutt,
		[Cpp2IlInjected.Token(Token = "0x4000399")]
		DivingHeadbutt,
		[Cpp2IlInjected.Token(Token = "0x400039A")]
		Knockout,
		[Cpp2IlInjected.Token(Token = "0x400039B")]
		Special_Road,
		[Cpp2IlInjected.Token(Token = "0x400039C")]
		Special_Train,
		[Cpp2IlInjected.Token(Token = "0x400039D")]
		DamageVolume,
		[Cpp2IlInjected.Token(Token = "0x400039E")]
		Critter,
		[Cpp2IlInjected.Token(Token = "0x400039F")]
		CritterAttack
	}

	[Cpp2IlInjected.Token(Token = "0x20000E7")]
	public enum Grab
	{
		[Cpp2IlInjected.Token(Token = "0x40003A1")]
		Ignore,
		[Cpp2IlInjected.Token(Token = "0x40003A2")]
		Break,
		[Cpp2IlInjected.Token(Token = "0x40003A3")]
		DrainSlow,
		[Cpp2IlInjected.Token(Token = "0x40003A4")]
		DrainMedium,
		[Cpp2IlInjected.Token(Token = "0x40003A5")]
		DrainFast,
		[Cpp2IlInjected.Token(Token = "0x40003A6")]
		Perminant
	}

	[Cpp2IlInjected.Token(Token = "0x20000E8")]
	[CompilerGenerated]
	private sealed class _003CDelayedRegisterInteractableObjectAndChildren_003Ed__88 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40003A7")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40003A8")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40003A9")]
		public InteractableObject _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000079")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60004D7")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700007A")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60004D9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60004D4")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayedRegisterInteractableObjectAndChildren_003Ed__88(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60004D5")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60004D6")]
		[Cpp2IlInjected.Address(RVA = "0x5430C0", Offset = "0x5420C0", VA = "0x1805430C0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60004D8")]
		[Cpp2IlInjected.Address(RVA = "0x543240", Offset = "0x542240", VA = "0x180543240", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400037A")]
	[HideInInspector]
	[FormerlySerializedAs("priorityModifier")]
	public Priority legacyPriorityModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400037B")]
	[HideInInspector]
	[FormerlySerializedAs("grabModifier")]
	public Grab legacyGrabModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400037C")]
	[HideInInspector]
	[FormerlySerializedAs("damageModifier")]
	public Damage legacyDamageModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x400037D")]
	[HideInInspector]
	[Tooltip("Enable if the rigidbody is part of a ragdoll (This is a workaround for the extra force thats required to lift a ragdoll)")]
	[FormerlySerializedAs("partOfRagdoll")]
	public bool legacyPartOfRagdoll;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400037E")]
	[FormerlySerializedAs("cachedTransform")]
	[HideInInspector]
	public Transform legacyCachedTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400037F")]
	[HideInInspector]
	[FormerlySerializedAs("cachedRigidbody")]
	public Rigidbody legacyCachedRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000380")]
	[FormerlySerializedAs("cachedColliders")]
	[HideInInspector]
	public Collider[] legacyCachedColliders;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000381")]
	[FormerlySerializedAs("checkVelocity")]
	[HideInInspector]
	public bool legacyCheckVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x4000382")]
	[HideInInspector]
	[FormerlySerializedAs("alwaysDrain")]
	public bool legacyAlwaysDrain;

	[Cpp2IlInjected.FieldOffset(Offset = "0x42")]
	[Cpp2IlInjected.Token(Token = "0x4000383")]
	[FormerlySerializedAs("movingPlatform")]
	[HideInInspector]
	public bool legacyMovingPlatform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x43")]
	[Cpp2IlInjected.Token(Token = "0x4000384")]
	[FormerlySerializedAs("triggerBudBud")]
	[Tooltip("Enable if we want to trigger the budbud voice effect if held")]
	[HideInInspector]
	public bool legacyTriggerBudBud;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000385")]
	public InteractableObjectData interactableObjectData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000386")]
	[FormerlySerializedAs("childrenInteractableObjectData")]
	[Space(20f)]
	public List<InteractableObjectData> childInteractableObjectData;

	[Cpp2IlInjected.Token(Token = "0x4000387")]
	[HideInInspector]
	public static float offset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000388")]
	public GrabEvent[] connectedGrabEvents;

	[Cpp2IlInjected.Token(Token = "0x17000063")]
	public Priority priorityModifier
	{
		[Cpp2IlInjected.Token(Token = "0x600049E")]
		[Cpp2IlInjected.Address(RVA = "0x53FD70", Offset = "0x53ED70", VA = "0x18053FD70")]
		get
		{
			return default(Priority);
		}
		[Cpp2IlInjected.Token(Token = "0x600049F")]
		[Cpp2IlInjected.Address(RVA = "0x53FD90", Offset = "0x53ED90", VA = "0x18053FD90")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000064")]
	public Grab grabModifier
	{
		[Cpp2IlInjected.Token(Token = "0x60004A0")]
		[Cpp2IlInjected.Address(RVA = "0x53FDB0", Offset = "0x53EDB0", VA = "0x18053FDB0")]
		get
		{
			return default(Grab);
		}
		[Cpp2IlInjected.Token(Token = "0x60004A1")]
		[Cpp2IlInjected.Address(RVA = "0x53FDD0", Offset = "0x53EDD0", VA = "0x18053FDD0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000065")]
	public Damage damageModifier
	{
		[Cpp2IlInjected.Token(Token = "0x60004A2")]
		[Cpp2IlInjected.Address(RVA = "0x53FDF0", Offset = "0x53EDF0", VA = "0x18053FDF0")]
		get
		{
			return default(Damage);
		}
		[Cpp2IlInjected.Token(Token = "0x60004A3")]
		[Cpp2IlInjected.Address(RVA = "0x53FE10", Offset = "0x53EE10", VA = "0x18053FE10")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000066")]
	public bool partOfRagdoll
	{
		[Cpp2IlInjected.Token(Token = "0x60004A4")]
		[Cpp2IlInjected.Address(RVA = "0x53FE30", Offset = "0x53EE30", VA = "0x18053FE30")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60004A5")]
		[Cpp2IlInjected.Address(RVA = "0x53FE50", Offset = "0x53EE50", VA = "0x18053FE50")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000067")]
	public bool ignoreOnValidate
	{
		[Cpp2IlInjected.Token(Token = "0x60004A6")]
		[Cpp2IlInjected.Address(RVA = "0x53FE70", Offset = "0x53EE70", VA = "0x18053FE70")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60004A7")]
		[Cpp2IlInjected.Address(RVA = "0x53FE90", Offset = "0x53EE90", VA = "0x18053FE90")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000068")]
	public bool ignoreStageHazards
	{
		[Cpp2IlInjected.Token(Token = "0x60004A8")]
		[Cpp2IlInjected.Address(RVA = "0x53FEB0", Offset = "0x53EEB0", VA = "0x18053FEB0")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60004A9")]
		[Cpp2IlInjected.Address(RVA = "0x53FED0", Offset = "0x53EED0", VA = "0x18053FED0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000069")]
	[NotNull]
	public Transform cachedTransform
	{
		[Cpp2IlInjected.Token(Token = "0x60004AA")]
		[Cpp2IlInjected.Address(RVA = "0x53FEF0", Offset = "0x53EEF0", VA = "0x18053FEF0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60004AB")]
		[Cpp2IlInjected.Address(RVA = "0x53FF10", Offset = "0x53EF10", VA = "0x18053FF10")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700006A")]
	public Rigidbody cachedRigidbody
	{
		[Cpp2IlInjected.Token(Token = "0x60004AC")]
		[Cpp2IlInjected.Address(RVA = "0x540060", Offset = "0x53F060", VA = "0x180540060")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60004AD")]
		[Cpp2IlInjected.Address(RVA = "0x540080", Offset = "0x53F080", VA = "0x180540080")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700006B")]
	public Collider[] cachedColliders
	{
		[Cpp2IlInjected.Token(Token = "0x60004AE")]
		[Cpp2IlInjected.Address(RVA = "0x5400A0", Offset = "0x53F0A0", VA = "0x1805400A0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60004AF")]
		[Cpp2IlInjected.Address(RVA = "0x5400C0", Offset = "0x53F0C0", VA = "0x1805400C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700006C")]
	public bool checkVelocity
	{
		[Cpp2IlInjected.Token(Token = "0x60004B0")]
		[Cpp2IlInjected.Address(RVA = "0x540140", Offset = "0x53F140", VA = "0x180540140")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60004B1")]
		[Cpp2IlInjected.Address(RVA = "0x540160", Offset = "0x53F160", VA = "0x180540160")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700006D")]
	public bool alwaysDrain
	{
		[Cpp2IlInjected.Token(Token = "0x60004B2")]
		[Cpp2IlInjected.Address(RVA = "0x540180", Offset = "0x53F180", VA = "0x180540180")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60004B3")]
		[Cpp2IlInjected.Address(RVA = "0x5401A0", Offset = "0x53F1A0", VA = "0x1805401A0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700006E")]
	public bool movingPlatform
	{
		[Cpp2IlInjected.Token(Token = "0x60004B4")]
		[Cpp2IlInjected.Address(RVA = "0x5401C0", Offset = "0x53F1C0", VA = "0x1805401C0")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60004B5")]
		[Cpp2IlInjected.Address(RVA = "0x5401E0", Offset = "0x53F1E0", VA = "0x1805401E0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700006F")]
	public bool triggerBudBud
	{
		[Cpp2IlInjected.Token(Token = "0x60004B6")]
		[Cpp2IlInjected.Address(RVA = "0x540200", Offset = "0x53F200", VA = "0x180540200")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60004B7")]
		[Cpp2IlInjected.Address(RVA = "0x540220", Offset = "0x53F220", VA = "0x180540220")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000070")]
	public bool isCritterTarget
	{
		[Cpp2IlInjected.Token(Token = "0x60004B8")]
		[Cpp2IlInjected.Address(RVA = "0x540240", Offset = "0x53F240", VA = "0x180540240")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60004B9")]
		[Cpp2IlInjected.Address(RVA = "0x540260", Offset = "0x53F260", VA = "0x180540260")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000071")]
	public bool isTentacle
	{
		[Cpp2IlInjected.Token(Token = "0x60004BA")]
		[Cpp2IlInjected.Address(RVA = "0x540280", Offset = "0x53F280", VA = "0x180540280")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60004BB")]
		[Cpp2IlInjected.Address(RVA = "0x5402A0", Offset = "0x53F2A0", VA = "0x1805402A0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000072")]
	public Actor actor
	{
		[Cpp2IlInjected.Token(Token = "0x60004BC")]
		[Cpp2IlInjected.Address(RVA = "0x5402C0", Offset = "0x53F2C0", VA = "0x1805402C0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60004BD")]
		[Cpp2IlInjected.Address(RVA = "0x5402E0", Offset = "0x53F2E0", VA = "0x1805402E0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000073")]
	public BirdActor birdActor
	{
		[Cpp2IlInjected.Token(Token = "0x60004BE")]
		[Cpp2IlInjected.Address(RVA = "0x540300", Offset = "0x53F300", VA = "0x180540300")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60004BF")]
		[Cpp2IlInjected.Address(RVA = "0x540320", Offset = "0x53F320", VA = "0x180540320")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000074")]
	public RatActor ratActor
	{
		[Cpp2IlInjected.Token(Token = "0x60004C0")]
		[Cpp2IlInjected.Address(RVA = "0x540340", Offset = "0x53F340", VA = "0x180540340")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60004C1")]
		[Cpp2IlInjected.Address(RVA = "0x540360", Offset = "0x53F360", VA = "0x180540360")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000075")]
	public SharkActor sharkActor
	{
		[Cpp2IlInjected.Token(Token = "0x60004C2")]
		[Cpp2IlInjected.Address(RVA = "0x540380", Offset = "0x53F380", VA = "0x180540380")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60004C3")]
		[Cpp2IlInjected.Address(RVA = "0x5403A0", Offset = "0x53F3A0", VA = "0x1805403A0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000076")]
	public FishActor fishActor
	{
		[Cpp2IlInjected.Token(Token = "0x60004C4")]
		[Cpp2IlInjected.Address(RVA = "0x5403C0", Offset = "0x53F3C0", VA = "0x1805403C0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60004C5")]
		[Cpp2IlInjected.Address(RVA = "0x5403E0", Offset = "0x53F3E0", VA = "0x1805403E0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000077")]
	public GameObject cachedGameObject
	{
		[Cpp2IlInjected.Token(Token = "0x60004C6")]
		[Cpp2IlInjected.Address(RVA = "0x540400", Offset = "0x53F400", VA = "0x180540400")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60004C7")]
		[Cpp2IlInjected.Address(RVA = "0x540420", Offset = "0x53F420", VA = "0x180540420")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000078")]
	public Collider mainCollider
	{
		[Cpp2IlInjected.Token(Token = "0x60004C8")]
		[Cpp2IlInjected.Address(RVA = "0x540440", Offset = "0x53F440", VA = "0x180540440")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60004C9")]
		[Cpp2IlInjected.Address(RVA = "0x540460", Offset = "0x53F460", VA = "0x180540460")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60004CA")]
	[Cpp2IlInjected.Address(RVA = "0x540480", Offset = "0x53F480", VA = "0x180540480")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004CB")]
	[Cpp2IlInjected.Address(RVA = "0x540EF0", Offset = "0x53FEF0", VA = "0x180540EF0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004CC")]
	[Cpp2IlInjected.Address(RVA = "0x5420A0", Offset = "0x5410A0", VA = "0x1805420A0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004CD")]
	[Cpp2IlInjected.Address(RVA = "0x542220", Offset = "0x541220", VA = "0x180542220")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004CE")]
	[Cpp2IlInjected.Address(RVA = "0x542350", Offset = "0x541350", VA = "0x180542350")]
	[IteratorStateMachine(typeof(_003CDelayedRegisterInteractableObjectAndChildren_003Ed__88))]
	private IEnumerator DelayedRegisterInteractableObjectAndChildren()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60004CF")]
	[Cpp2IlInjected.Address(RVA = "0x5423A0", Offset = "0x5413A0", VA = "0x1805423A0")]
	public void CheckVelocity()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004D0")]
	[Cpp2IlInjected.Address(RVA = "0x542790", Offset = "0x541790", VA = "0x180542790")]
	public void PopulateChildrenWithCurrentValues()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004D1")]
	[Cpp2IlInjected.Address(RVA = "0x542C00", Offset = "0x541C00", VA = "0x180542C00")]
	public void SignalOnGrab(Joint connectedJoint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004D2")]
	[Cpp2IlInjected.Address(RVA = "0x542D90", Offset = "0x541D90", VA = "0x180542D90")]
	public InteractableObject()
	{
	}
}
