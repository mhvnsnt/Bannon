using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Chute;

[Cpp2IlInjected.Token(Token = "0x200053D")]
public class PipePressureGuageController : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4001B22")]
	private const float PRESSURE_LIMITER = 0.6f;

	[Cpp2IlInjected.Token(Token = "0x4001B23")]
	private const float MIN_RANGE = 0.05f;

	[Cpp2IlInjected.Token(Token = "0x4001B24")]
	private const float MAX_RANGE = 0.2f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001B25")]
	[SerializeField]
	private float rotationMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001B26")]
	[SerializeField]
	private float rotationMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001B27")]
	[SerializeField]
	[Range(0f, 1f)]
	public float movementPercentage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001B28")]
	private float minPercentage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001B29")]
	private float maxPercentage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4001B2A")]
	public float Speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001B2B")]
	private float increment;

	[Cpp2IlInjected.Token(Token = "0x6001DFB")]
	[Cpp2IlInjected.Address(RVA = "0x55D440", Offset = "0x55C440", VA = "0x18055D440")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DFC")]
	[Cpp2IlInjected.Address(RVA = "0x55D540", Offset = "0x55C540", VA = "0x18055D540")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DFD")]
	[Cpp2IlInjected.Address(RVA = "0x55D630", Offset = "0x55C630", VA = "0x18055D630")]
	private void NewRange()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DFE")]
	[Cpp2IlInjected.Address(RVA = "0x55D740", Offset = "0x55C740", VA = "0x18055D740")]
	public void SetPercentage(float percentage)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DFF")]
	[Cpp2IlInjected.Address(RVA = "0x55DA20", Offset = "0x55CA20", VA = "0x18055DA20")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E00")]
	[Cpp2IlInjected.Address(RVA = "0x55DCB0", Offset = "0x55CCB0", VA = "0x18055DCB0")]
	public PipePressureGuageController()
	{
	}
}
