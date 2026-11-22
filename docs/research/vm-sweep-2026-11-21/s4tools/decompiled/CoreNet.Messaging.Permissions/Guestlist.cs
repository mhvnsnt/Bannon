using Cpp2IlInjected;

namespace CoreNet.Messaging.Permissions;

[Cpp2IlInjected.Token(Token = "0x20003DF")]
public class Guestlist : Permission
{
	[Cpp2IlInjected.Token(Token = "0x60014D7")]
	[Cpp2IlInjected.Address(RVA = "0x4965C0", Offset = "0x4955C0", VA = "0x1804965C0", Slot = "4")]
	public override bool IsPermitted(int connectionId)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60014D8")]
	[Cpp2IlInjected.Address(RVA = "0x4965B0", Offset = "0x4955B0", VA = "0x1804965B0")]
	public Guestlist()
	{
	}
}
