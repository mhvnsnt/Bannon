using System.Collections.Generic;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Collections;
using Unity.Mathematics;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002DA")]
public class MinMaxRangeRandom : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000FC0")]
	public bool Calculate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000FC1")]
	public float minRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000FC2")]
	public float maxRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000FC3")]
	public SuperGenius.Lib.Burst.Geometry.Bounds Bounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000FC4")]
	public uint RandomSeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000FC5")]
	private List<Vector3> points;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000FC6")]
	public NativeList<float3> Locations;

	[Cpp2IlInjected.Token(Token = "0x6000EC1")]
	[Cpp2IlInjected.Address(RVA = "0x7DF650", Offset = "0x7DE650", VA = "0x1807DF650")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EC2")]
	[Cpp2IlInjected.Address(RVA = "0x7DF660", Offset = "0x7DE660", VA = "0x1807DF660")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EC3")]
	[Cpp2IlInjected.Address(RVA = "0x7DF7C0", Offset = "0x7DE7C0", VA = "0x1807DF7C0")]
	private void OnDrawGizmos()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EC4")]
	[Cpp2IlInjected.Address(RVA = "0x7DFB00", Offset = "0x7DEB00", VA = "0x1807DFB00")]
	private void Validate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EC5")]
	[Cpp2IlInjected.Address(RVA = "0x7DFC50", Offset = "0x7DEC50", VA = "0x1807DFC50")]
	private void Generate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EC6")]
	[Cpp2IlInjected.Address(RVA = "0x7DFE70", Offset = "0x7DEE70", VA = "0x1807DFE70")]
	public MinMaxRangeRandom()
	{
	}
}
