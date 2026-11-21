using Cpp2IlInjected;

namespace CoreNet.Messaging.Permissions;

[Cpp2IlInjected.Token(Token = "0x20003E1")]
public class Whitelist : Permission
{
	[Cpp2IlInjected.Token(Token = "0x60014DD")]
	[Cpp2IlInjected.Address(RVA = "0x4967C0", Offset = "0x4957C0", VA = "0x1804967C0", Slot = "4")]
	public override bool IsPermitted(int connectionId)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60014DE")]
	[Cpp2IlInjected.Address(RVA = "0x4965B0", Offset = "0x4955B0", VA = "0x1804965B0")]
	public Whitelist()
	{
	}
}
