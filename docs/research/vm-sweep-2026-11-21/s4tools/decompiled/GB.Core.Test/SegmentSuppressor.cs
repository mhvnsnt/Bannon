using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.Test;

[Cpp2IlInjected.Token(Token = "0x200078F")]
[RequireComponent(typeof(Rigidbody))]
public class SegmentSuppressor : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400269F")]
	[SerializeField]
	private float VelocityMagnitudeThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40026A0")]
	private Rigidbody _cachedRigidbody;

	[Cpp2IlInjected.Token(Token = "0x6002E5F")]
	[Cpp2IlInjected.Address(RVA = "0x68F330", Offset = "0x68E330", VA = "0x18068F330")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E60")]
	[Cpp2IlInjected.Address(RVA = "0x68F370", Offset = "0x68E370", VA = "0x18068F370")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E61")]
	[Cpp2IlInjected.Address(RVA = "0x68F540", Offset = "0x68E540", VA = "0x18068F540")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E62")]
	[Cpp2IlInjected.Address(RVA = "0x68F6C0", Offset = "0x68E6C0", VA = "0x18068F6C0")]
	public void UpdateImpl()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E63")]
	[Cpp2IlInjected.Address(RVA = "0x68F8E0", Offset = "0x68E8E0", VA = "0x18068F8E0")]
	public SegmentSuppressor()
	{
	}
}
