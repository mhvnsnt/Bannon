using Cpp2IlInjected;
using UnityEngine;

namespace GB.Environment;

[Cpp2IlInjected.Token(Token = "0x2000818")]
public class RigidbodyManualParent : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002912")]
	[SerializeField]
	private Rigidbody _childObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002913")]
	[SerializeField]
	private Transform _parent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002914")]
	[SerializeField]
	public Vector3 LocPosLock;

	[Cpp2IlInjected.Token(Token = "0x17000510")]
	public Rigidbody Child
	{
		[Cpp2IlInjected.Token(Token = "0x60031A1")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000511")]
	public Transform Parent
	{
		[Cpp2IlInjected.Token(Token = "0x60031A2")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60031A3")]
	[Cpp2IlInjected.Address(RVA = "0x6EB4C0", Offset = "0x6EA4C0", VA = "0x1806EB4C0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031A4")]
	[Cpp2IlInjected.Address(RVA = "0x6EB5D0", Offset = "0x6EA5D0", VA = "0x1806EB5D0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031A5")]
	[Cpp2IlInjected.Address(RVA = "0x6EB9C0", Offset = "0x6EA9C0", VA = "0x1806EB9C0")]
	public RigidbodyManualParent()
	{
	}
}
