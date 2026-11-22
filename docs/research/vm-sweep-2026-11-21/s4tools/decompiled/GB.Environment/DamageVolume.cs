using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Environment;

[Cpp2IlInjected.Token(Token = "0x2000817")]
[RequireComponent(typeof(Collider))]
public class DamageVolume : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002911")]
	[SerializeField]
	private float damagePerSecond;

	[Cpp2IlInjected.Token(Token = "0x600319C")]
	[Cpp2IlInjected.Address(RVA = "0x6EB120", Offset = "0x6EA120", VA = "0x1806EB120")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600319D")]
	[Cpp2IlInjected.Address(RVA = "0x6EB340", Offset = "0x6EA340", VA = "0x1806EB340")]
	private void OnBeastEnter(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600319E")]
	[Cpp2IlInjected.Address(RVA = "0x6EB370", Offset = "0x6EA370", VA = "0x1806EB370")]
	private void OnBeastStay(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600319F")]
	[Cpp2IlInjected.Address(RVA = "0x6EB490", Offset = "0x6EA490", VA = "0x1806EB490")]
	private void OnBeastExit(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031A0")]
	[Cpp2IlInjected.Address(RVA = "0x553D50", Offset = "0x552D50", VA = "0x180553D50")]
	public DamageVolume()
	{
	}
}
