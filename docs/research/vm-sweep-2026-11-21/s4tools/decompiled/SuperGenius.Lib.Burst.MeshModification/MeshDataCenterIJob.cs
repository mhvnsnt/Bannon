using Cpp2IlInjected;
using Unity.Jobs;

namespace SuperGenius.Lib.Burst.MeshModification;

[Cpp2IlInjected.Token(Token = "0x2000301")]
public struct MeshDataCenterIJob : IJob
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40010A1")]
	public MeshData MeshData;

	[Cpp2IlInjected.Token(Token = "0x6000F55")]
	[Cpp2IlInjected.Address(RVA = "0x409BB0", Offset = "0x408BB0", VA = "0x180409BB0", Slot = "4")]
	public void Execute()
	{
	}
}
