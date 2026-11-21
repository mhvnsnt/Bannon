using Cpp2IlInjected;

namespace CoreNet.Messaging.Permissions;

[Cpp2IlInjected.Token(Token = "0x20003DE")]
public class Blacklist : Permission
{
	[Cpp2IlInjected.Token(Token = "0x60014D5")]
	[Cpp2IlInjected.Address(RVA = "0x496530", Offset = "0x495530", VA = "0x180496530", Slot = "4")]
	public override bool IsPermitted(int connectionId)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60014D6")]
	[Cpp2IlInjected.Address(RVA = "0x4965B0", Offset = "0x4955B0", VA = "0x1804965B0")]
	public Blacklist()
	{
	}
}
