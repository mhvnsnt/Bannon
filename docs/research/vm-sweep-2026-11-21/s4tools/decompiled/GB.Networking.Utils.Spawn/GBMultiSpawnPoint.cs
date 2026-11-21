using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Utils.Spawn;

[Cpp2IlInjected.Token(Token = "0x2000838")]
public abstract class GBMultiSpawnPoint : GBSpawnPoint
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400295A")]
	protected int _lockCount;

	[Cpp2IlInjected.Token(Token = "0x1700051C")]
	public override bool Locked
	{
		[Cpp2IlInjected.Token(Token = "0x600324C")]
		[Cpp2IlInjected.Address(RVA = "0x6F6780", Offset = "0x6F5780", VA = "0x1806F6780", Slot = "5")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700051D")]
	public override Vector3 Position
	{
		[Cpp2IlInjected.Token(Token = "0x600324D")]
		[Cpp2IlInjected.Address(RVA = "0x6F67A0", Offset = "0x6F57A0", VA = "0x1806F67A0", Slot = "6")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700051E")]
	public override Quaternion Rotation
	{
		[Cpp2IlInjected.Token(Token = "0x600324E")]
		[Cpp2IlInjected.Address(RVA = "0x6F67E0", Offset = "0x6F57E0", VA = "0x1806F67E0", Slot = "7")]
		get
		{
			return default(Quaternion);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700051F")]
	public override int Used
	{
		[Cpp2IlInjected.Token(Token = "0x600324F")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580", Slot = "15")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003250")]
	[Cpp2IlInjected.Address(Slot = "19")]
	protected abstract Vector3 ResultingPosition(int i);

	[Cpp2IlInjected.Token(Token = "0x6003251")]
	[Cpp2IlInjected.Address(Slot = "20")]
	protected abstract Quaternion ResultingRotation(int i);

	[Cpp2IlInjected.Token(Token = "0x6003252")]
	[Cpp2IlInjected.Address(RVA = "0x6F6820", Offset = "0x6F5820", VA = "0x1806F6820")]
	protected GBMultiSpawnPoint()
	{
	}
}
