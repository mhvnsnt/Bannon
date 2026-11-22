using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.BDSM;

[Cpp2IlInjected.Token(Token = "0x200041D")]
[RequireComponent(typeof(Rigidbody))]
public class DominantRigidbody : MonoBehaviour, IDominant
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400163C")]
	private Dictionary<SubmissiveRigidbody, Vector3> _SubmissiveOffsets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400163D")]
	private bool _SubmissivesLoaded;

	[Cpp2IlInjected.Token(Token = "0x600166D")]
	[Cpp2IlInjected.Address(RVA = "0x4AB5E0", Offset = "0x4AA5E0", VA = "0x1804AB5E0", Slot = "4")]
	public Demand Supplicate(SubmissiveRigidbody sub)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600166E")]
	[Cpp2IlInjected.Address(RVA = "0x4AB6D0", Offset = "0x4AA6D0", VA = "0x1804AB6D0")]
	public void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600166F")]
	[Cpp2IlInjected.Address(RVA = "0x4ABA00", Offset = "0x4AAA00", VA = "0x1804ABA00")]
	public DominantRigidbody()
	{
	}
}
