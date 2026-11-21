using System.Collections.Generic;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.AI;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x200033A")]
public class BodyHandeler : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200033B")]
	public delegate void ToggleRendererHandler();

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40011ED")]
	private Vector3 _headBaseScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40011EE")]
	private Vector3 _bodyBaseScale;

	[Cpp2IlInjected.Token(Token = "0x40011EF")]
	public static int SolverIterations;

	[Cpp2IlInjected.Token(Token = "0x40011F0")]
	public static int SolverVelocityIterations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40011F1")]
	public Transform localTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40011F2")]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40011F3")]
	public Material headMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40011F4")]
	public Material bodyMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40011F5")]
	public NavMeshAgent agent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40011F6")]
	public ConfigurableJoint leftGrabJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40011F7")]
	public Transform leftGrabTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40011F8")]
	public Collider leftGrabCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40011F9")]
	public Rigidbody leftGrabRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40011FA")]
	public InteractableObjectData leftGrabInteractable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40011FB")]
	public ConfigurableJoint rightGrabJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40011FC")]
	public Transform rightGrabTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x40011FD")]
	public Collider rightGrabCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x40011FE")]
	public Rigidbody rightGrabRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x40011FF")]
	public InteractableObjectData rightGrabInteractable;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001200")]
	public bool hasSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4001201")]
	public BodyPart Root;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001202")]
	public BodyPart Head;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001203")]
	public BodyPart Chest;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4001204")]
	public BodyPart Waist;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4001205")]
	public BodyPart Stomach;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4001206")]
	public BodyPart Hips;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4001207")]
	public BodyPart Crotch;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4001208")]
	public BodyPart LeftArm;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4001209")]
	public BodyPart LeftForarm;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x400120A")]
	public BodyPart LeftHand;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x400120B")]
	public BodyPart LeftThigh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x400120C")]
	public BodyPart LeftLeg;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x400120D")]
	public BodyPart LeftFoot;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x400120E")]
	public BodyPart RightArm;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x400120F")]
	public BodyPart RightForarm;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x4001210")]
	public BodyPart RightHand;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x4001211")]
	public BodyPart RightThigh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x4001212")]
	public BodyPart RightLeg;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x4001213")]
	public BodyPart RightFoot;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x4001214")]
	public BodyPart Ball;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x4001215")]
	public BodyPart Spring;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x4001216")]
	public BodyPart MeshHead;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x4001217")]
	public BodyPart MeshBody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
	[Cpp2IlInjected.Token(Token = "0x4001218")]
	public BodyPart Agent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
	[Cpp2IlInjected.Token(Token = "0x4001219")]
	public BodyPart CameraTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x178")]
	[Cpp2IlInjected.Token(Token = "0x400121A")]
	private Dictionary<Transform, BodyPart> TransformToBodyPartMap;

	[Cpp2IlInjected.Token(Token = "0x1400001E")]
	public static event ToggleRendererHandler OnToggleRenderers
	{
		[Cpp2IlInjected.Token(Token = "0x60010C2")]
		[Cpp2IlInjected.Address(RVA = "0x42A820", Offset = "0x429820", VA = "0x18042A820")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60010C3")]
		[Cpp2IlInjected.Address(RVA = "0x42A910", Offset = "0x429910", VA = "0x18042A910")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60010BC")]
	[Cpp2IlInjected.Address(RVA = "0x428170", Offset = "0x427170", VA = "0x180428170")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010BD")]
	[Cpp2IlInjected.Address(RVA = "0x428530", Offset = "0x427530", VA = "0x180428530")]
	protected void ApplyGameplayModifiers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010BE")]
	[Cpp2IlInjected.Address(RVA = "0x428880", Offset = "0x427880", VA = "0x180428880")]
	public static BodyEnum BodyPartNameToEnum(string name)
	{
		return default(BodyEnum);
	}

	[Cpp2IlInjected.Token(Token = "0x60010BF")]
	[Cpp2IlInjected.Address(RVA = "0x429220", Offset = "0x428220", VA = "0x180429220")]
	public BodyPart EnumToBodyPart(BodyEnum num)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60010C0")]
	[Cpp2IlInjected.Address(RVA = "0x429370", Offset = "0x428370", VA = "0x180429370")]
	public BodyEnum PartToEnum(Rigidbody body)
	{
		return default(BodyEnum);
	}

	[Cpp2IlInjected.Token(Token = "0x60010C1")]
	[Cpp2IlInjected.Address(RVA = "0x42A470", Offset = "0x429470", VA = "0x18042A470")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010C4")]
	[Cpp2IlInjected.Address(RVA = "0x42AA00", Offset = "0x429A00", VA = "0x18042AA00", Slot = "4")]
	public virtual void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010C5")]
	[Cpp2IlInjected.Address(RVA = "0x42AA80", Offset = "0x429A80", VA = "0x18042AA80")]
	private void SetupParts()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010C6")]
	[Cpp2IlInjected.Address(RVA = "0x42B8E0", Offset = "0x42A8E0", VA = "0x18042B8E0")]
	public BodyPart GetBodyPart(Transform partTransform)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60010C7")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public virtual void SetupTransforms()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010C8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	public virtual void SetupRigidbodys()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010C9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "7")]
	public virtual void SetupColliders()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010CA")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public virtual void SetupCollisionHandelers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010CB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public virtual void SetupRenderers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010CC")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public virtual void DestroyMaterials()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010CD")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "11")]
	public virtual void SetSkinColor(Color _color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010CE")]
	[Cpp2IlInjected.Address(RVA = "0x42B940", Offset = "0x42A940", VA = "0x18042B940")]
	public static void ToggleRenderers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010CF")]
	[Cpp2IlInjected.Address(RVA = "0x42B9D0", Offset = "0x42A9D0", VA = "0x18042B9D0")]
	public Rigidbody[] GetAllRigidbodies()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60010D0")]
	[Cpp2IlInjected.Address(RVA = "0x42C030", Offset = "0x42B030", VA = "0x18042C030")]
	public Transform[] GetAllTransforms()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60010D1")]
	[Cpp2IlInjected.Address(RVA = "0x42C690", Offset = "0x42B690", VA = "0x18042C690")]
	public Collider[] GetAllColliders()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60010D2")]
	[Cpp2IlInjected.Address(RVA = "0x42CCF0", Offset = "0x42BCF0", VA = "0x18042CCF0")]
	public InteractableObjectData[] GetAllInteractables()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60010D3")]
	[Cpp2IlInjected.Address(RVA = "0x42D300", Offset = "0x42C300", VA = "0x18042D300")]
	public static Transform FindTransformViaName(Transform trans, string transformName)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60010D4")]
	[Cpp2IlInjected.Address(RVA = "0x42D6E0", Offset = "0x42C6E0", VA = "0x18042D6E0")]
	public void ResetLeftGrab()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010D5")]
	[Cpp2IlInjected.Address(RVA = "0x42D750", Offset = "0x42C750", VA = "0x18042D750")]
	public void ResetRightGrab()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010D6")]
	[Cpp2IlInjected.Address(RVA = "0x42D7D0", Offset = "0x42C7D0", VA = "0x18042D7D0")]
	public void ResetAgent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010D7")]
	[Cpp2IlInjected.Address(RVA = "0x42D9D0", Offset = "0x42C9D0", VA = "0x18042D9D0")]
	private void SetRigidbodySolverIterations(Rigidbody rigidbody, int solverIterations, int solverVelocityIterations)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010D8")]
	[Cpp2IlInjected.Address(RVA = "0x42DA90", Offset = "0x42CA90", VA = "0x18042DA90")]
	public void SetSolverIterations(int solverIterations, int solverVelocityIterations)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010D9")]
	[Cpp2IlInjected.Address(RVA = "0x42DDD0", Offset = "0x42CDD0", VA = "0x18042DDD0")]
	public void SetSolverIterations()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010DA")]
	[Cpp2IlInjected.Address(RVA = "0x42DE40", Offset = "0x42CE40", VA = "0x18042DE40")]
	public BodyHandeler()
	{
	}
}
