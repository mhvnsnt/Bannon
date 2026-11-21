using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages;

[Cpp2IlInjected.Token(Token = "0x2000528")]
public class PierManager : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001A85")]
	[SerializeField]
	private List<PlankChunk> PlankChunkRefs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001A86")]
	[SerializeField]
	private int MinimumChunkAllowance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001A87")]
	[SerializeField]
	private int MaximumChunkAllowance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001A88")]
	private int cachedChunkAllowance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4001A89")]
	private int chunksFallen;

	[Cpp2IlInjected.Token(Token = "0x6001D68")]
	[Cpp2IlInjected.Address(RVA = "0x52F6E0", Offset = "0x52E6E0", VA = "0x18052F6E0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D69")]
	[Cpp2IlInjected.Address(RVA = "0x52F980", Offset = "0x52E980", VA = "0x18052F980")]
	public void AlertChunkFell(PlankChunk fallingChunk)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D6A")]
	[Cpp2IlInjected.Address(RVA = "0x52FBB0", Offset = "0x52EBB0", VA = "0x18052FBB0")]
	public PierManager()
	{
	}
}
