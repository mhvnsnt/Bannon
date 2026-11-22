using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000219")]
public class Crane_RandomPointMover : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200021A")]
	public enum HookState
	{
		[Cpp2IlInjected.Token(Token = "0x40009F4")]
		idle,
		[Cpp2IlInjected.Token(Token = "0x40009F5")]
		rotateLeft,
		[Cpp2IlInjected.Token(Token = "0x40009F6")]
		rotateRight
	}

	[Cpp2IlInjected.Token(Token = "0x200021B")]
	public enum BaseState
	{
		[Cpp2IlInjected.Token(Token = "0x40009F8")]
		idle,
		[Cpp2IlInjected.Token(Token = "0x40009F9")]
		moveForwards,
		[Cpp2IlInjected.Token(Token = "0x40009FA")]
		moveBackwards
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40009DF")]
	public Crane crane;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40009E0")]
	[Space]
	public float stateChangeDelayMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40009E1")]
	public float stateChangeDelayMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40009E2")]
	[Space]
	public Transform armMovementCenterPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40009E3")]
	public float armMovementRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40009E4")]
	[Space]
	public float maxDistanceBaseCanMove;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40009E5")]
	public float baseMovementSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40009E6")]
	public BaseState baseState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40009E7")]
	[Space]
	public float hookForceMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40009E8")]
	public float hookForceMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40009E9")]
	public HookState hookState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x40009EA")]
	[Space]
	public bool keepCloseToOrigin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40009EB")]
	public float distanceToOrigin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x40009EC")]
	public float timeAllowedAtDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40009ED")]
	private float distanceTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40009EE")]
	private RaycastHit[] sphereCastResults;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40009EF")]
	private float hookRotationForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x40009F0")]
	private Vector3 startPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40009F1")]
	private Vector3 targetPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x40009F2")]
	private float adjustedBaseMovementSpeed;

	[Cpp2IlInjected.Token(Token = "0x6000ADE")]
	[Cpp2IlInjected.Address(RVA = "0x772150", Offset = "0x771150", VA = "0x180772150")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ADF")]
	[Cpp2IlInjected.Address(RVA = "0x772260", Offset = "0x771260", VA = "0x180772260")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AE0")]
	[Cpp2IlInjected.Address(RVA = "0x772360", Offset = "0x771360", VA = "0x180772360")]
	private void GameStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AE1")]
	[Cpp2IlInjected.Address(RVA = "0x772480", Offset = "0x771480", VA = "0x180772480")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AE2")]
	[Cpp2IlInjected.Address(RVA = "0x772D80", Offset = "0x771D80", VA = "0x180772D80")]
	private void BumpCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AE3")]
	[Cpp2IlInjected.Address(RVA = "0x773570", Offset = "0x772570", VA = "0x180773570")]
	private void ChangeCraneBasePosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AE4")]
	[Cpp2IlInjected.Address(RVA = "0x773640", Offset = "0x772640", VA = "0x180773640")]
	private void ChangeHookState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AE5")]
	[Cpp2IlInjected.Address(RVA = "0x773730", Offset = "0x772730", VA = "0x180773730")]
	private void ChangeCraneArmPosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AE6")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Crane_RandomPointMover()
	{
	}
}
