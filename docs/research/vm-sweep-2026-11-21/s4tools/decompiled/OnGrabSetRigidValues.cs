using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Serialization;

[Cpp2IlInjected.Token(Token = "0x2000053")]
[RequireComponent(typeof(Rigidbody))]
public class OnGrabSetRigidValues : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400011F")]
	public float GrabMass;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000120")]
	public Vector3 GrabInertia;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000121")]
	public bool SetInertia;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000122")]
	[FormerlySerializedAs("SetMassList")]
	public List<OnGrabSetRigidValues> SetValuesList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000123")]
	public GrabEvent GrabEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000124")]
	private bool _isGrabed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000125")]
	private Rigidbody _rigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000126")]
	private float _rigibodyDefaultMass;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000127")]
	private Vector3 _rigidbodyDefaultInertia;

	[Cpp2IlInjected.Token(Token = "0x60001A3")]
	[Cpp2IlInjected.Address(RVA = "0x3D4A30", Offset = "0x3D3A30", VA = "0x1803D4A30")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001A4")]
	[Cpp2IlInjected.Address(RVA = "0x3D4CC0", Offset = "0x3D3CC0", VA = "0x1803D4CC0")]
	private void OnGrab()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001A5")]
	[Cpp2IlInjected.Address(RVA = "0x3D4D80", Offset = "0x3D3D80", VA = "0x1803D4D80")]
	private void OnRelease()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001A6")]
	[Cpp2IlInjected.Address(RVA = "0x3D4E40", Offset = "0x3D3E40", VA = "0x1803D4E40")]
	private void SetGrabValues()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001A7")]
	[Cpp2IlInjected.Address(RVA = "0x3D4F30", Offset = "0x3D3F30", VA = "0x1803D4F30")]
	private void SetDefaultValues()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001A8")]
	[Cpp2IlInjected.Address(RVA = "0x3D4FE0", Offset = "0x3D3FE0", VA = "0x1803D4FE0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60001A9")]
	[Cpp2IlInjected.Address(RVA = "0x3D5190", Offset = "0x3D4190", VA = "0x1803D5190")]
	public OnGrabSetRigidValues()
	{
	}
}
