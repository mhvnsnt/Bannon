using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000250")]
public class Trawler_Crain : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000251")]
	public enum ArmAngle
	{
		[Cpp2IlInjected.Token(Token = "0x4000BA7")]
		low,
		[Cpp2IlInjected.Token(Token = "0x4000BA8")]
		medium,
		[Cpp2IlInjected.Token(Token = "0x4000BA9")]
		high,
		[Cpp2IlInjected.Token(Token = "0x4000BAA")]
		none
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000B85")]
	public Trawler_Mechanics trawlerMechanics;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000B86")]
	public ArmAngle angle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000B87")]
	private Vector3 upperCableOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000B88")]
	private Vector3 lowerCableOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000B89")]
	public GameObject upperCable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000B8A")]
	public GameObject lowerCable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000B8B")]
	public Transform cableTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000B8C")]
	public ConfigurableJoint crainArmJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000B8D")]
	public Rigidbody crainAxle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000B8E")]
	public Rigidbody crainArm;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000B8F")]
	public Rigidbody crainHook;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000B90")]
	public Rigidbody crainTip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000B91")]
	public float armAlignmentForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4000B92")]
	private ArmAngle lastAngle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000B93")]
	private bool hasSunk;

	[Cpp2IlInjected.FieldOffset(Offset = "0x89")]
	[Cpp2IlInjected.Token(Token = "0x4000B94")]
	private bool hasLostObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000B95")]
	private ConfigurableJoint hookedObjectJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000B96")]
	private Collider[] _hitColliders;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000B97")]
	private int _collidersFound;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA4")]
	[Cpp2IlInjected.Token(Token = "0x4000B98")]
	public bool _hasObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4000B99")]
	public Transform leftJoystick;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000B9A")]
	public Transform leftJoystickOrigin;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4000B9B")]
	public Transform rightJoystick;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4000B9C")]
	public Transform rightJoystickOrigin;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000B9D")]
	public float leftJoystickAngle;

	[Cpp2IlInjected.FieldOffset(Offset = "0xCC")]
	[Cpp2IlInjected.Token(Token = "0x4000B9E")]
	public float rightJoystickAngle;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4000B9F")]
	public float armAngle;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4000BA0")]
	public float horizontalMoveSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4000BA1")]
	public float verticalMoveSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDC")]
	[Cpp2IlInjected.Token(Token = "0x4000BA2")]
	public float joystickTriggerAngle;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4000BA3")]
	public GeneralAudioData movementAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4000BA4")]
	private bool movedLastFrame;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
	[Cpp2IlInjected.Token(Token = "0x4000BA5")]
	private float triggerDelay;

	[Cpp2IlInjected.Token(Token = "0x6000C0A")]
	[Cpp2IlInjected.Address(RVA = "0x793E40", Offset = "0x792E40", VA = "0x180793E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C0B")]
	[Cpp2IlInjected.Address(RVA = "0x794190", Offset = "0x793190", VA = "0x180794190")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C0C")]
	[Cpp2IlInjected.Address(RVA = "0x794510", Offset = "0x793510", VA = "0x180794510")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C0D")]
	[Cpp2IlInjected.Address(RVA = "0x7945B0", Offset = "0x7935B0", VA = "0x1807945B0")]
	private void DelayedWeaken()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C0E")]
	[Cpp2IlInjected.Address(RVA = "0x794750", Offset = "0x793750", VA = "0x180794750")]
	private void UpdateJoystick()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C0F")]
	[Cpp2IlInjected.Address(RVA = "0x795410", Offset = "0x794410", VA = "0x180795410")]
	private void UpdateCables()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000C10")]
	[Cpp2IlInjected.Address(RVA = "0x795AD0", Offset = "0x794AD0", VA = "0x180795AD0")]
	public Trawler_Crain()
	{
	}
}
