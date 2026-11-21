using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messaging.Messages;

[Cpp2IlInjected.Token(Token = "0x20003EA")]
public class NetNullMessage : MessageBase
{
	[Cpp2IlInjected.Token(Token = "0x170001A5")]
	public static NetNullMessage CachedEmptyMessage
	{
		[Cpp2IlInjected.Token(Token = "0x60014FB")]
		[Cpp2IlInjected.Address(RVA = "0x496C10", Offset = "0x495C10", VA = "0x180496C10")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60014FC")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetNullMessage()
	{
	}
}
