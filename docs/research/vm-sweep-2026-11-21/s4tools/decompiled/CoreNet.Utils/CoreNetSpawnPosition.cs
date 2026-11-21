using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003AA")]
public abstract class CoreNetSpawnPosition : NetworkStartPosition
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40014F9")]
	protected bool _locked;

	[Cpp2IlInjected.Token(Token = "0x17000197")]
	public virtual bool Locked
	{
		[Cpp2IlInjected.Token(Token = "0x60013C3")]
		[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280", Slot = "4")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60013C4")]
		[Cpp2IlInjected.Address(RVA = "0x3B5290", Offset = "0x3B4290", VA = "0x1803B5290", Slot = "5")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000198")]
	public virtual Vector3 Position
	{
		[Cpp2IlInjected.Token(Token = "0x60013C5")]
		[Cpp2IlInjected.Address(RVA = "0x48D210", Offset = "0x48C210", VA = "0x18048D210", Slot = "6")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000199")]
	public virtual Quaternion Rotation
	{
		[Cpp2IlInjected.Token(Token = "0x60013C6")]
		[Cpp2IlInjected.Address(RVA = "0x48D2E0", Offset = "0x48C2E0", VA = "0x18048D2E0", Slot = "7")]
		get
		{
			return default(Quaternion);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60013C7")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected CoreNetSpawnPosition()
	{
	}
}
