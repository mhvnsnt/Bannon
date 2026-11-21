using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000210")]
public class TentacleSegment : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000994")]
	public Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000995")]
	public Collider thisCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000996")]
	[HideInInspector]
	public ConfigurableJoint joint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000997")]
	public bool hasGrip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000998")]
	public float stateTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000999")]
	public TentacleController controller;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400099A")]
	public bool rootSegment;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x400099B")]
	public bool tipSegment;

	[Cpp2IlInjected.FieldOffset(Offset = "0x42")]
	[Cpp2IlInjected.Token(Token = "0x400099C")]
	public bool showDebugLines;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x400099D")]
	private Vector3 direction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400099E")]
	private Vector3 newDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x400099F")]
	private float wiggleTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40009A0")]
	private Vector3 rootTargetPos;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x40009A1")]
	private float moveSpeedModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40009A2")]
	private TentacleControllerState state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x40009A3")]
	private TentacleControllerState lastState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40009A4")]
	public float upForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x40009A5")]
	private Vector3 boundsOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40009A6")]
	private float currentForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x40009A7")]
	private float currentVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x40009A8")]
	private float smoothTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x40009A9")]
	private int tentacleLayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x40009AA")]
	private int railingLayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x40009AB")]
	private int actorLayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x40009AC")]
	private Rigidbody grabbedRigidBody;

	[Cpp2IlInjected.Token(Token = "0x6000AA4")]
	[Cpp2IlInjected.Address(RVA = "0x7693F0", Offset = "0x7683F0", VA = "0x1807693F0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AA5")]
	[Cpp2IlInjected.Address(RVA = "0x7696D0", Offset = "0x7686D0", VA = "0x1807696D0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AA6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AA7")]
	[Cpp2IlInjected.Address(RVA = "0x7697E0", Offset = "0x7687E0", VA = "0x1807697E0")]
	public void OnStateChanged(TentacleControllerState newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AA8")]
	[Cpp2IlInjected.Address(RVA = "0x7698E0", Offset = "0x7688E0", VA = "0x1807698E0")]
	public void FixedUpdateImpl(Vector3 rootMovement)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AA9")]
	[Cpp2IlInjected.Address(RVA = "0x76A5B0", Offset = "0x7695B0", VA = "0x18076A5B0")]
	public Vector3 GetRootSegmentMovement()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000AAA")]
	[Cpp2IlInjected.Address(RVA = "0x76A730", Offset = "0x769730", VA = "0x18076A730")]
	public float RootToTarget()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000AAB")]
	[Cpp2IlInjected.Address(RVA = "0x76A7C0", Offset = "0x7697C0", VA = "0x18076A7C0")]
	public void Shrug(Vector3 shrugDirection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AAC")]
	[Cpp2IlInjected.Address(RVA = "0x76ABD0", Offset = "0x769BD0", VA = "0x18076ABD0")]
	private void SegmentUpdate(Vector3 rigidbodyPosition)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AAD")]
	[Cpp2IlInjected.Address(RVA = "0x76AD80", Offset = "0x769D80", VA = "0x18076AD80")]
	private void Idle(Vector3 rigidBodyPosition)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AAE")]
	[Cpp2IlInjected.Address(RVA = "0x76B190", Offset = "0x76A190", VA = "0x18076B190")]
	private void AttackTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AAF")]
	[Cpp2IlInjected.Address(RVA = "0x76B9B0", Offset = "0x76A9B0", VA = "0x18076B9B0")]
	private void AttackEnviroment()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AB0")]
	[Cpp2IlInjected.Address(RVA = "0x76C130", Offset = "0x76B130", VA = "0x18076C130")]
	private void Flail()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AB1")]
	[Cpp2IlInjected.Address(RVA = "0x76C8B0", Offset = "0x76B8B0", VA = "0x18076C8B0")]
	private void Retreat()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AB2")]
	[Cpp2IlInjected.Address(RVA = "0x76CEF0", Offset = "0x76BEF0", VA = "0x18076CEF0")]
	public void ReleaseGrip()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AB3")]
	[Cpp2IlInjected.Address(RVA = "0x76D0F0", Offset = "0x76C0F0", VA = "0x18076D0F0")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AB4")]
	[Cpp2IlInjected.Address(RVA = "0x76D8D0", Offset = "0x76C8D0", VA = "0x18076D8D0")]
	private void OnCollisionEnter(Collision other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AB5")]
	[Cpp2IlInjected.Address(RVA = "0x76DAE0", Offset = "0x76CAE0", VA = "0x18076DAE0")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AB6")]
	[Cpp2IlInjected.Address(RVA = "0x76DB80", Offset = "0x76CB80", VA = "0x18076DB80")]
	private void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AB7")]
	[Cpp2IlInjected.Address(RVA = "0x76DEB0", Offset = "0x76CEB0", VA = "0x18076DEB0")]
	public TentacleSegment()
	{
	}
}
