using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Model;

[Cpp2IlInjected.Token(Token = "0x20003C7")]
public abstract class NetBucket
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400153F")]
	protected short _Code;

	[Cpp2IlInjected.Token(Token = "0x1700019C")]
	public short Code
	{
		[Cpp2IlInjected.Token(Token = "0x6001443")]
		[Cpp2IlInjected.Address(RVA = "0x4923C0", Offset = "0x4913C0", VA = "0x1804923C0")]
		get
		{
			return default(short);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700019D")]
	public bool Syncable
	{
		[Cpp2IlInjected.Token(Token = "0x6001444")]
		[Cpp2IlInjected.Address(RVA = "0x4923D0", Offset = "0x4913D0", VA = "0x1804923D0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001445")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract void Clear();

	[Cpp2IlInjected.Token(Token = "0x6001446")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract void PropagateAllToClient(NetworkConnection conn);

	[Cpp2IlInjected.Token(Token = "0x6001447")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	protected NetBucket()
	{
	}
}
