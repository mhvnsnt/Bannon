using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Utils.Animation;

[Cpp2IlInjected.Token(Token = "0x20003BA")]
public class TransformClone : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400151D")]
	[Header("Transform to clone")]
	public Transform targetTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400151E")]
	[Header("Attributes")]
	public bool clonePosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
	[Cpp2IlInjected.Token(Token = "0x400151F")]
	public bool cloneRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x22")]
	[Cpp2IlInjected.Token(Token = "0x4001520")]
	public bool cloneScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x23")]
	[Cpp2IlInjected.Token(Token = "0x4001521")]
	[Header("Options")]
	public bool includeInitialPositionOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001522")]
	private Vector3 initialPositionOffset;

	[Cpp2IlInjected.Token(Token = "0x6001403")]
	[Cpp2IlInjected.Address(RVA = "0x4901C0", Offset = "0x48F1C0", VA = "0x1804901C0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001404")]
	[Cpp2IlInjected.Address(RVA = "0x490370", Offset = "0x48F370", VA = "0x180490370")]
	private void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001405")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public TransformClone()
	{
	}
}
