using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.BDSM;

[Cpp2IlInjected.Token(Token = "0x2000421")]
public class Demand
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001643")]
	public Vector3 Position;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001644")]
	public Quaternion Rotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4001645")]
	public float Weight;

	[Cpp2IlInjected.Token(Token = "0x170001BF")]
	public Vector3 WeightAdjustedPosition
	{
		[Cpp2IlInjected.Token(Token = "0x600167B")]
		[Cpp2IlInjected.Address(RVA = "0x4AC310", Offset = "0x4AB310", VA = "0x1804AC310")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600167A")]
	[Cpp2IlInjected.Address(RVA = "0x4AC2F0", Offset = "0x4AB2F0", VA = "0x1804AC2F0")]
	public Demand(Vector3 position, Quaternion rotation, float weight)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600167C")]
	[Cpp2IlInjected.Address(RVA = "0x4AC360", Offset = "0x4AB360", VA = "0x1804AC360", Slot = "3")]
	public override string ToString()
	{
		return null;
	}
}
