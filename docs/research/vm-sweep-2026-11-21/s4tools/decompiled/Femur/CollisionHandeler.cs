using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x200033F")]
public class CollisionHandeler : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000340")]
	public enum PartType
	{
		[Cpp2IlInjected.Token(Token = "0x400123E")]
		Foot,
		[Cpp2IlInjected.Token(Token = "0x400123F")]
		Limb,
		[Cpp2IlInjected.Token(Token = "0x4001240")]
		Body,
		[Cpp2IlInjected.Token(Token = "0x4001241")]
		Head
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001223")]
	[HideInInspector]
	public Transform thisTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001224")]
	[HideInInspector]
	public GameObject thisGameObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001225")]
	[HideInInspector]
	public Transform localTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001226")]
	[HideInInspector]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001227")]
	[HideInInspector]
	public Renderer thisRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001228")]
	[HideInInspector]
	public Material thisMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001229")]
	public Color collisionEnterColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400122A")]
	public Color collisionStayColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400122B")]
	public Color collisionExitColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400122C")]
	public bool grabCheck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x79")]
	[Cpp2IlInjected.Token(Token = "0x400122D")]
	public bool groundCheck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7A")]
	[Cpp2IlInjected.Token(Token = "0x400122E")]
	public bool partOnGround;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7B")]
	[Cpp2IlInjected.Token(Token = "0x400122F")]
	public bool partInWater;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4001230")]
	public bool damageCheck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001231")]
	public float damageMinimumVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4001232")]
	public float damageModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001233")]
	public bool emitSounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4001234")]
	private float soundsMinimumVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001235")]
	public bool emitParticals;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4001236")]
	private LayerMask actorLayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001237")]
	private Transform rootTransform;

	[Cpp2IlInjected.Token(Token = "0x4001238")]
	private const float DAMAGE_HAPTIC_DURATION = 0.2f;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001239")]
	public PartType partType;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x400123A")]
	private ContactPoint[] cachedCollisionContacts;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x400123B")]
	private int killVolumeLayer;

	[Cpp2IlInjected.Token(Token = "0x400123C")]
	private static float projectionDistance;

	[Cpp2IlInjected.Token(Token = "0x60010F6")]
	[Cpp2IlInjected.Address(RVA = "0x434AF0", Offset = "0x433AF0", VA = "0x180434AF0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010F7")]
	[Cpp2IlInjected.Address(RVA = "0x434F00", Offset = "0x433F00", VA = "0x180434F00")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010F8")]
	[Cpp2IlInjected.Address(RVA = "0x434F80", Offset = "0x433F80", VA = "0x180434F80")]
	private void DamageCheck(InteractableObjectData collisionInteractable, Transform collisionTransform, Rigidbody collisionRigidbody, Collider collisionCollider, Collision collision, Vector3 relativeVelocity, float velocityMagnitude)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010F9")]
	[Cpp2IlInjected.Address(RVA = "0x436BC0", Offset = "0x435BC0", VA = "0x180436BC0")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010FA")]
	[Cpp2IlInjected.Address(RVA = "0x4376E0", Offset = "0x4366E0", VA = "0x1804376E0")]
	private void OnCollisionExit(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010FB")]
	[Cpp2IlInjected.Address(RVA = "0x437A60", Offset = "0x436A60", VA = "0x180437A60")]
	private void OnTriggerEnter(Collider otherCollider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010FC")]
	[Cpp2IlInjected.Address(RVA = "0x437F20", Offset = "0x436F20", VA = "0x180437F20")]
	private void KillVolumeCheck(Collider otherCollider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010FD")]
	[Cpp2IlInjected.Address(RVA = "0x4382A0", Offset = "0x4372A0", VA = "0x1804382A0")]
	public static void GrabCheck(Actor actor, GameObject thisGameObject, Transform thisTransform, Transform collisionTransform, Rigidbody collisionRigidbody, Vector3 contactPoint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010FE")]
	[Cpp2IlInjected.Address(RVA = "0x438860", Offset = "0x437860", VA = "0x180438860")]
	private static void LeftGrab(Actor actor, GameObject thisGameObject, Transform thisTransform, Transform collisionTransform, Rigidbody collisionRigidbody, InteractableObjectData collisionInteractable, float breakForce, Vector3 contactPoint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010FF")]
	[Cpp2IlInjected.Address(RVA = "0x439110", Offset = "0x438110", VA = "0x180439110")]
	private static void RightGrab(Actor actor, GameObject thisGameObject, Transform thisTransform, Transform collisionTransform, Rigidbody collisionRigidbody, InteractableObjectData collisionInteractable, float breakForce, Vector3 contactPoint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001100")]
	[Cpp2IlInjected.Address(RVA = "0x439A00", Offset = "0x438A00", VA = "0x180439A00")]
	private static void CheckIGrabTarget(GameObject go, Joint joint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001101")]
	[Cpp2IlInjected.Address(RVA = "0x439B30", Offset = "0x438B30", VA = "0x180439B30")]
	public static void GroundCheck(CollisionHandeler collisionHandeler, LayerMask actorLayer, Transform collisionTransform, Rigidbody collisionRigidbody, Collider collisionCollider, Collision collision, Vector3 relativeVelocity, float velocityMagnitude)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001102")]
	[Cpp2IlInjected.Address(RVA = "0x439CF0", Offset = "0x438CF0", VA = "0x180439CF0")]
	public CollisionHandeler()
	{
	}
}
