using System.Collections.Generic;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.Test;

[Cpp2IlInjected.Token(Token = "0x2000790")]
public class SegmentSuppressorManager : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x40026A2")]
	private const int k_SegmentSuppressorPreAllocation = 150;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40026A3")]
	private List<SegmentSuppressor> m_SegmentSuppressors;

	[Cpp2IlInjected.Token(Token = "0x170004AC")]
	public static SegmentSuppressorManager Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6002E64")]
		[Cpp2IlInjected.Address(RVA = "0x68F930", Offset = "0x68E930", VA = "0x18068F930")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002E65")]
		[Cpp2IlInjected.Address(RVA = "0x68F970", Offset = "0x68E970", VA = "0x18068F970")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002E66")]
	[Cpp2IlInjected.Address(RVA = "0x68F9B0", Offset = "0x68E9B0", VA = "0x18068F9B0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E67")]
	[Cpp2IlInjected.Address(RVA = "0x68FB60", Offset = "0x68EB60", VA = "0x18068FB60")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E68")]
	[Cpp2IlInjected.Address(RVA = "0x68FCD0", Offset = "0x68ECD0", VA = "0x18068FCD0")]
	public void AddSegmentSuppressor(SegmentSuppressor segmentSuppressor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E69")]
	[Cpp2IlInjected.Address(RVA = "0x68FD70", Offset = "0x68ED70", VA = "0x18068FD70")]
	public void RemoveSegmentSuppressor(SegmentSuppressor segmentSuppressor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E6A")]
	[Cpp2IlInjected.Address(RVA = "0x68FDD0", Offset = "0x68EDD0", VA = "0x18068FDD0")]
	public SegmentSuppressorManager()
	{
	}
}
