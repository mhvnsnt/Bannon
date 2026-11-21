using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200020A")]
public class JellyfishWiggle : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x40008FB")]
	private static readonly int JELLYFISH_TENTACLE_COUNT;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40008FC")]
	private float m_Speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40008FD")]
	[Min(0.01f)]
	public float MaxSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40008FE")]
	public float MaxTentacleRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40008FF")]
	public float MinTentacleRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000900")]
	public float TentacleRotationSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000901")]
	public GameObject[] m_Tentacles;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000902")]
	private Transform[] m_TentacleTransforms;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000903")]
	private bool[] m_TentacleMoving;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000904")]
	private Vector3[] m_TentacleRotationAxes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000905")]
	private float[] m_TentacleRotations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000906")]
	private Quaternion[] m_TentacleRestRotations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000907")]
	private int[] m_TentacleOrder;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000908")]
	private int m_TentacleCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4000909")]
	private int m_MovingTentancleCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400090A")]
	private Transform m_BodyTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400090B")]
	private Vector3 m_PreviousPosition;

	[Cpp2IlInjected.Token(Token = "0x6000A7C")]
	[Cpp2IlInjected.Address(RVA = "0x763120", Offset = "0x762120", VA = "0x180763120")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A7D")]
	[Cpp2IlInjected.Address(RVA = "0x7637F0", Offset = "0x7627F0", VA = "0x1807637F0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A7E")]
	[Cpp2IlInjected.Address(RVA = "0x763F20", Offset = "0x762F20", VA = "0x180763F20")]
	private void ShuffleTentacleOrder()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A7F")]
	[Cpp2IlInjected.Address(RVA = "0x763FF0", Offset = "0x762FF0", VA = "0x180763FF0")]
	public JellyfishWiggle()
	{
	}
}
