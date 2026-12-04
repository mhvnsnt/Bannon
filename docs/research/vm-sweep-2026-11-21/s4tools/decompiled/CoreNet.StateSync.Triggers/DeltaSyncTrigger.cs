using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.Triggers;

[Cpp2IlInjected.Token(Token = "0x200040F")]
public class DeltaSyncTrigger : BaseSyncTrigger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40015FE")]
	public float PositionThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40015FF")]
	public float RotationThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001600")]
	private Vector3 _InitPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001601")]
	private Quaternion _InitRotation;

	[Cpp2IlInjected.Token(Token = "0x6001601")]
	[Cpp2IlInjected.Address(RVA = "0x4A3B10", Offset = "0x4A2B10", VA = "0x1804A3B10")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001602")]
	[Cpp2IlInjected.Address(RVA = "0x4A3C90", Offset = "0x4A2C90", VA = "0x1804A3C90")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001603")]
	[Cpp2IlInjected.Address(RVA = "0x4A3CA0", Offset = "0x4A2CA0", VA = "0x1804A3CA0")]
	private void CheckDeltas()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001604")]
	[Cpp2IlInjected.Address(RVA = "0x4A42A0", Offset = "0x4A32A0", VA = "0x1804A42A0")]
	public DeltaSyncTrigger()
	{
	}
}
