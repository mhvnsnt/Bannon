using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000240")]
public class SecurityCamera : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000B29")]
	public Transform targetTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000B2A")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000B2B")]
	private Vector3 targetPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000B2C")]
	private Transform thisTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000B2D")]
	private ConfigurableJoint thisJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000B2E")]
	[SerializeField]
	private Vector3 _restTarget;

	[Cpp2IlInjected.Token(Token = "0x6000BAA")]
	[Cpp2IlInjected.Address(RVA = "0x78D070", Offset = "0x78C070", VA = "0x18078D070")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BAB")]
	[Cpp2IlInjected.Address(RVA = "0x78D140", Offset = "0x78C140", VA = "0x18078D140")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BAC")]
	[Cpp2IlInjected.Address(RVA = "0x78D200", Offset = "0x78C200", VA = "0x18078D200")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BAD")]
	[Cpp2IlInjected.Address(RVA = "0x78D4D0", Offset = "0x78C4D0", VA = "0x18078D4D0")]
	public void AlignToVector(Rigidbody part, Vector3 alignmentVector, Vector3 targetVector, float stability, float speed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BAE")]
	[Cpp2IlInjected.Address(RVA = "0x78D8B0", Offset = "0x78C8B0", VA = "0x18078D8B0")]
	public Vector3 GetTargetPosition()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000BAF")]
	[Cpp2IlInjected.Address(RVA = "0x78DD00", Offset = "0x78CD00", VA = "0x18078DD00")]
	public SecurityCamera()
	{
	}
}
