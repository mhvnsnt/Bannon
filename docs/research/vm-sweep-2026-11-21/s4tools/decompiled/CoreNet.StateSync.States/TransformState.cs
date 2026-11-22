using System;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.States;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200041B")]
public class TransformState : BaseState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001635")]
	public Vector3 Position;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001636")]
	public Quaternion Rotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001637")]
	public Vector3 Scale;

	[Cpp2IlInjected.Token(Token = "0x6001667")]
	[Cpp2IlInjected.Address(RVA = "0x4AB0F0", Offset = "0x4AA0F0", VA = "0x1804AB0F0")]
	public TransformState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001668")]
	[Cpp2IlInjected.Address(RVA = "0x4AB1F0", Offset = "0x4AA1F0", VA = "0x1804AB1F0")]
	public TransformState(float timestamp, Vector3 position, Quaternion rotation, Vector3 scale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001669")]
	[Cpp2IlInjected.Address(RVA = "0x4AB2B0", Offset = "0x4AA2B0", VA = "0x1804AB2B0")]
	public void Set(TransformState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600166A")]
	[Cpp2IlInjected.Address(RVA = "0x4AB300", Offset = "0x4AA300", VA = "0x1804AB300")]
	public void Set(float timestamp, Vector3 position, Quaternion rotation, Vector3 scale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600166B")]
	[Cpp2IlInjected.Address(RVA = "0x4AB340", Offset = "0x4AA340", VA = "0x1804AB340", Slot = "3")]
	public override string ToString()
	{
		return null;
	}
}
