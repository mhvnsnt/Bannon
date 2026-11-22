using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Vents;

[Cpp2IlInjected.Token(Token = "0x2000542")]
public class VariablePushForce : PushVolume
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001B63")]
	[SerializeField]
	private GameObject _forceCentre;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001B64")]
	private Transform _cachedFcT;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001B65")]
	[SerializeField]
	private GameObject _forceTip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001B66")]
	[SerializeField]
	private float _minimumForceMagnitude;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4001B67")]
	private float _cachedSqMaxDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001B68")]
	private float _cachedForceMagnitude;

	[Cpp2IlInjected.Token(Token = "0x6001E43")]
	[Cpp2IlInjected.Address(RVA = "0x563480", Offset = "0x562480", VA = "0x180563480", Slot = "4")]
	protected override void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E44")]
	[Cpp2IlInjected.Address(RVA = "0x5637C0", Offset = "0x5627C0", VA = "0x1805637C0", Slot = "6")]
	protected override void ApplyForce(Rigidbody rb, Transform t, PushVolumeClient client)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E45")]
	[Cpp2IlInjected.Address(RVA = "0x563B00", Offset = "0x562B00", VA = "0x180563B00")]
	public VariablePushForce()
	{
	}
}
