using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x200062A")]
public class KillVolumeEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001FEB")]
	public bool Used;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001FEC")]
	public KillVolumeChecker Checker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001FED")]
	public KillVolume Volume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001FEE")]
	public Collider Collider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001FEF")]
	public bool IsFalling;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x4001FF0")]
	public bool IsDespawn;

	[Cpp2IlInjected.Token(Token = "0x6002596")]
	[Cpp2IlInjected.Address(RVA = "0x5EB220", Offset = "0x5EA220", VA = "0x1805EB220")]
	public void Reset(KillVolume volume, Collider collider, bool isFalling, bool isDespawn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002597")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public KillVolumeEvent()
	{
	}
}
