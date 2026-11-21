using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002E6")]
public class TrainTracks : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001015")]
	public SkinnedMeshRenderer[] trackMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001016")]
	public float trackBlendSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001017")]
	private float trackBlendPosition;

	[Cpp2IlInjected.Token(Token = "0x6000F16")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F17")]
	[Cpp2IlInjected.Address(RVA = "0x4043F0", Offset = "0x4033F0", VA = "0x1804043F0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F18")]
	[Cpp2IlInjected.Address(RVA = "0x3D9700", Offset = "0x3D8700", VA = "0x1803D9700")]
	public TrainTracks()
	{
	}
}
