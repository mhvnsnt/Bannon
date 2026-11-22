using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002BA")]
public class Drivable : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000EC4")]
	public bool hasUser;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000EC5")]
	public Transform hipsAttachmentPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000EC6")]
	public Transform leftHandAttachmentPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000EC7")]
	public Transform rightHandAttachmentPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000EC8")]
	public Rigidbody vehicle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000EC9")]
	public Rigidbody leftAxle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000ECA")]
	public Rigidbody rightAxle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000ECB")]
	public Rigidbody stearingWheel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000ECC")]
	public Rigidbody[] wheels;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000ECD")]
	public Transform camera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000ECE")]
	private Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000ECF")]
	private ConfigurableJoint hipJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000ED0")]
	private ConfigurableJoint leftHandJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000ED1")]
	private ConfigurableJoint rightHandJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000ED2")]
	private Vector3 lastVelocity;

	[Cpp2IlInjected.Token(Token = "0x6000E26")]
	[Cpp2IlInjected.Address(RVA = "0x7CD5C0", Offset = "0x7CC5C0", VA = "0x1807CD5C0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E27")]
	[Cpp2IlInjected.Address(RVA = "0x7CD680", Offset = "0x7CC680", VA = "0x1807CD680")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E28")]
	[Cpp2IlInjected.Address(RVA = "0x7CDCE0", Offset = "0x7CCCE0", VA = "0x1807CDCE0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E29")]
	[Cpp2IlInjected.Address(RVA = "0x7CEF00", Offset = "0x7CDF00", VA = "0x1807CEF00")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E2A")]
	[Cpp2IlInjected.Address(RVA = "0x7D0060", Offset = "0x7CF060", VA = "0x1807D0060")]
	private void OnJointBreak(float breakForce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E2B")]
	[Cpp2IlInjected.Address(RVA = "0x60DD70", Offset = "0x60CD70", VA = "0x18060DD70")]
	private void ResetCar()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E2C")]
	[Cpp2IlInjected.Address(RVA = "0x7D0280", Offset = "0x7CF280", VA = "0x1807D0280")]
	private void MakeWeak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E2D")]
	[Cpp2IlInjected.Address(RVA = "0x7D02F0", Offset = "0x7CF2F0", VA = "0x1807D02F0")]
	private void Launch()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E2E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Drivable()
	{
	}
}
