using Cpp2IlInjected;
using Unity.Jobs;

namespace SuperGenius.Lib.Burst.MeshModification;

[Cpp2IlInjected.Token(Token = "0x2000300")]
public class MeshCenterJob
{
	[Cpp2IlInjected.Token(Token = "0x6000F53")]
	[Cpp2IlInjected.Address(RVA = "0x409AE0", Offset = "0x408AE0", VA = "0x180409AE0")]
	public static JobHandle CreateJob(MeshData meshData)
	{
		return default(JobHandle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F54")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public MeshCenterJob()
	{
	}
}
