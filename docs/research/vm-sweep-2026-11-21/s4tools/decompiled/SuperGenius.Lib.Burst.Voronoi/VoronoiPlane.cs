using System;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Geometry;
using Unity.Burst;

namespace SuperGenius.Lib.Burst.Voronoi;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20002F9")]
[BurstCompile]
public struct VoronoiPlane
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001087")]
	public Plane _plane;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001088")]
	public int PairedIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001089")]
	public bool Removed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1D")]
	[Cpp2IlInjected.Token(Token = "0x400108A")]
	public bool Added;
}
