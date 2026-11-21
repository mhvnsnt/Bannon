using Cpp2IlInjected;
using Unity.Jobs;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.MeshModification;

[Cpp2IlInjected.Token(Token = "0x2000308")]
public struct MeshDataTransfromIJob : IJob
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40010C2")]
	public MeshData MeshData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x40010C3")]
	public float3 Position;

	[Cpp2IlInjected.FieldOffset(Offset = "0x114")]
	[Cpp2IlInjected.Token(Token = "0x40010C4")]
	public quaternion Rotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x124")]
	[Cpp2IlInjected.Token(Token = "0x40010C5")]
	public float3 Scale;

	[Cpp2IlInjected.Token(Token = "0x6000F72")]
	[Cpp2IlInjected.Address(RVA = "0x412FE0", Offset = "0x411FE0", VA = "0x180412FE0", Slot = "4")]
	public void Execute()
	{
	}
}
