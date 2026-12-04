using System;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.MapFeatures;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20005A2")]
internal class ActivatorTarget
{
	[Cpp2IlInjected.Token(Token = "0x20005A3")]
	public enum AnimationType
	{
		[Cpp2IlInjected.Token(Token = "0x4001D55")]
		Position = 1,
		[Cpp2IlInjected.Token(Token = "0x4001D56")]
		Rotation,
		[Cpp2IlInjected.Token(Token = "0x4001D57")]
		Both
	}

	[Cpp2IlInjected.Token(Token = "0x20005A4")]
	public enum AnimationStatus
	{
		[Cpp2IlInjected.Token(Token = "0x4001D59")]
		Deactivated = 1,
		[Cpp2IlInjected.Token(Token = "0x4001D5A")]
		Activating,
		[Cpp2IlInjected.Token(Token = "0x4001D5B")]
		Activated,
		[Cpp2IlInjected.Token(Token = "0x4001D5C")]
		Deactivating
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001D4A")]
	public GameObject ActivateTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001D4B")]
	[HideInInspector]
	public Rigidbody TargetRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001D4C")]
	public AnimationType animType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001D4D")]
	public Vector3 TargetPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001D4E")]
	public Vector3 TargetRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001D4F")]
	public float ActivationPosSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001D50")]
	public float ActivationRotationSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001D51")]
	private Vector3 _cachedStartPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001D52")]
	private Vector3 _cachedStartRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4001D53")]
	private AnimationStatus status;

	[Cpp2IlInjected.Token(Token = "0x60021BC")]
	[Cpp2IlInjected.Address(RVA = "0x5A68C0", Offset = "0x5A58C0", VA = "0x1805A68C0")]
	public void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021BD")]
	[Cpp2IlInjected.Address(RVA = "0x5A6B80", Offset = "0x5A5B80", VA = "0x1805A6B80")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021BE")]
	[Cpp2IlInjected.Address(RVA = "0x5A7800", Offset = "0x5A6800", VA = "0x1805A7800")]
	public bool IsActive()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60021BF")]
	[Cpp2IlInjected.Address(RVA = "0x5A7820", Offset = "0x5A6820", VA = "0x1805A7820")]
	private bool AnimatingPosition()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60021C0")]
	[Cpp2IlInjected.Address(RVA = "0x5A7840", Offset = "0x5A6840", VA = "0x1805A7840")]
	private bool AnimatingRotation()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60021C1")]
	[Cpp2IlInjected.Address(RVA = "0x5A7860", Offset = "0x5A6860", VA = "0x1805A7860")]
	public void Activate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021C2")]
	[Cpp2IlInjected.Address(RVA = "0x5A7890", Offset = "0x5A6890", VA = "0x1805A7890")]
	public void Deactivate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021C3")]
	[Cpp2IlInjected.Address(RVA = "0x5A78A0", Offset = "0x5A68A0", VA = "0x1805A78A0")]
	public ActivatorTarget()
	{
	}
}
