using Cpp2IlInjected;
using Unity.Jobs;
using Unity.Mathematics;

namespace SuperGenius.Lib.Burst.MeshModification;

[Cpp2IlInjected.Token(Token = "0x2000307")]
public class MeshTransformJob
{
	[Cpp2IlInjected.Token(Token = "0x6000F70")]
	[Cpp2IlInjected.Address(RVA = "0x412D80", Offset = "0x411D80", VA = "0x180412D80")]
	public static JobHandle CreateJob(MeshData meshData, float3 position, quaternion rotation, float3 scale)
	{
		return default(JobHandle);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F71")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public MeshTransformJob()
	{
	}
}
