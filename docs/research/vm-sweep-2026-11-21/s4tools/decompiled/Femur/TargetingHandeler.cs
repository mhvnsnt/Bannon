using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x2000358")]
public class TargetingHandeler : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000359")]
	public enum TargettingBehavior
	{
		[Cpp2IlInjected.Token(Token = "0x4001386")]
		targetBeasts,
		[Cpp2IlInjected.Token(Token = "0x4001387")]
		targetCustom
	}

	[Cpp2IlInjected.Token(Token = "0x200035A")]
	public enum TargetingType
	{
		[Cpp2IlInjected.Token(Token = "0x4001389")]
		All,
		[Cpp2IlInjected.Token(Token = "0x400138A")]
		TargetableByActors,
		[Cpp2IlInjected.Token(Token = "0x400138B")]
		Actors,
		[Cpp2IlInjected.Token(Token = "0x400138C")]
		TargetableByCritters,
		[Cpp2IlInjected.Token(Token = "0x400138D")]
		Grabbable
	}

	[Cpp2IlInjected.Token(Token = "0x4001364")]
	private const int k_TargettingListInitialiseSize = 16;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001365")]
	public List<Actor> actorsToTarget;

	[Cpp2IlInjected.Token(Token = "0x4001366")]
	private static GameObject[] _throwPoints;

	[Cpp2IlInjected.Token(Token = "0x4001367")]
	private const int k_ColliderTestArrayLength = 64;

	[Cpp2IlInjected.Token(Token = "0x4001368")]
	private static Collider[] ColliderArray;

	[Cpp2IlInjected.Token(Token = "0x4001369")]
	private const float MAX_FORWARD_UPPER_TARGET_DIST = 4f;

	[Cpp2IlInjected.Token(Token = "0x400136A")]
	private const float MAX_BACKWARD_UPPER_TARGET_DIST = 2f;

	[Cpp2IlInjected.Token(Token = "0x400136B")]
	private const float MAX_FORWARD_LOWER_TARGET_DIST = 2f;

	[Cpp2IlInjected.Token(Token = "0x400136C")]
	private const float MAX_BACKWARD_LOWER_TARGET_DIST = 2f;

	[Cpp2IlInjected.Token(Token = "0x400136D")]
	private const float BROAD_TARGET_DIST = 4f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400136E")]
	[HideInInspector]
	public Transform tUpper;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400136F")]
	[HideInInspector]
	public Transform tLower;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001370")]
	[HideInInspector]
	public Collider cUpper;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001371")]
	[HideInInspector]
	public Collider cLower;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001372")]
	public Collider upperIntrest;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001373")]
	public Collider lowerIntrest;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001374")]
	[HideInInspector]
	public float radius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4001375")]
	[HideInInspector]
	public float fov;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001376")]
	[HideInInspector]
	public bool targetInRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001377")]
	[HideInInspector]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001378")]
	[HideInInspector]
	public bool initialized;

	[Cpp2IlInjected.FieldOffset(Offset = "0x69")]
	[Cpp2IlInjected.Token(Token = "0x4001379")]
	public bool isBehindUpper;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6A")]
	[Cpp2IlInjected.Token(Token = "0x400137A")]
	public bool isBehindLower;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400137B")]
	public GameObject throwTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400137C")]
	public Actor currentTargetActor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400137D")]
	public Transform actorIntrest;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x400137E")]
	private Transform _targetOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400137F")]
	private bool debugMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4001380")]
	private TargettingBehavior _behavior;

	[Cpp2IlInjected.Token(Token = "0x4001381")]
	private const float RequiredThrowPointRescanTime = 0.25f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001382")]
	private float currentThrowPointRescanTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001383")]
	private ForceBeastTarget _forceTarget;

	[Cpp2IlInjected.Token(Token = "0x4001384")]
	private static readonly Vector4[] s_UnitSphere;

	[Cpp2IlInjected.Token(Token = "0x17000173")]
	public Transform TargetOverride
	{
		[Cpp2IlInjected.Token(Token = "0x60011DD")]
		[Cpp2IlInjected.Address(RVA = "0x46B3A0", Offset = "0x46A3A0", VA = "0x18046B3A0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60011DE")]
		[Cpp2IlInjected.Address(RVA = "0x46B3B0", Offset = "0x46A3B0", VA = "0x18046B3B0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000174")]
	public TargettingBehavior Behavior
	{
		[Cpp2IlInjected.Token(Token = "0x60011DF")]
		[Cpp2IlInjected.Address(RVA = "0x46B4C0", Offset = "0x46A4C0", VA = "0x18046B4C0")]
		get
		{
			return default(TargettingBehavior);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60011E0")]
	[Cpp2IlInjected.Address(RVA = "0x46B4D0", Offset = "0x46A4D0", VA = "0x18046B4D0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011E1")]
	[Cpp2IlInjected.Address(RVA = "0x46B680", Offset = "0x46A680", VA = "0x18046B680")]
	public void UpdateThrowpoints()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011E2")]
	[Cpp2IlInjected.Address(RVA = "0x46B730", Offset = "0x46A730", VA = "0x18046B730")]
	public void FindTargets(TargetingType targetingType)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011E3")]
	[Cpp2IlInjected.Address(RVA = "0x46D390", Offset = "0x46C390", VA = "0x18046D390")]
	private void FindTargets(InteractableObject.Priority priority)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011E4")]
	[Cpp2IlInjected.Address(RVA = "0x46EE50", Offset = "0x46DE50", VA = "0x18046EE50")]
	public void FindVoiceTriggers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011E5")]
	[Cpp2IlInjected.Address(RVA = "0x46F700", Offset = "0x46E700", VA = "0x18046F700")]
	public void FindActors()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011E6")]
	[Cpp2IlInjected.Address(RVA = "0x470A80", Offset = "0x46FA80", VA = "0x180470A80")]
	private static Vector4[] MakeUnitSphere(int len)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60011E7")]
	[Cpp2IlInjected.Address(RVA = "0x470C30", Offset = "0x46FC30", VA = "0x180470C30")]
	public static void DrawSphere(Vector4 pos, float radius, Color color, float duration = 0.1f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011E8")]
	[Cpp2IlInjected.Address(RVA = "0x471370", Offset = "0x470370", VA = "0x180471370")]
	public TargetingHandeler()
	{
	}
}
