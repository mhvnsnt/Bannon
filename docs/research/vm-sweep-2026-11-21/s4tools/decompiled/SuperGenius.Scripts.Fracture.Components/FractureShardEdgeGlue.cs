using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace SuperGenius.Scripts.Fracture.Components;

[Cpp2IlInjected.Token(Token = "0x20002F2")]
public class FractureShardEdgeGlue : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400106C")]
	public LayerMask IgnoreLayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400106D")]
	private int _collisionCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400106E")]
	private int _fractureFrame;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x400106F")]
	private RigidbodyConstraints _rigidBodyConstraints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001070")]
	private Vector3 _rigidBodyVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001071")]
	private Vector3 _rigidBodyAngularVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001072")]
	private Vector3 _impactPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4001073")]
	private Vector3 _impactVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001074")]
	private float _impactMass;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001075")]
	private Rigidbody body;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001076")]
	private List<Joint> addedJoints;

	[Cpp2IlInjected.Token(Token = "0x6000F2F")]
	[Cpp2IlInjected.Address(RVA = "0x4061F0", Offset = "0x4051F0", VA = "0x1804061F0")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F30")]
	[Cpp2IlInjected.Address(RVA = "0x4064F0", Offset = "0x4054F0", VA = "0x1804064F0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F31")]
	[Cpp2IlInjected.Address(RVA = "0x406500", Offset = "0x405500", VA = "0x180406500")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F32")]
	[Cpp2IlInjected.Address(RVA = "0x406920", Offset = "0x405920", VA = "0x180406920")]
	public void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F33")]
	[Cpp2IlInjected.Address(RVA = "0x406C20", Offset = "0x405C20", VA = "0x180406C20")]
	public FractureShardEdgeGlue()
	{
	}
}
