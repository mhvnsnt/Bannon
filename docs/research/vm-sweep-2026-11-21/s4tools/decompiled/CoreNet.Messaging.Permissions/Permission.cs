using System.Collections.Generic;
using Cpp2IlInjected;

namespace CoreNet.Messaging.Permissions;

[Cpp2IlInjected.Token(Token = "0x20003E0")]
public abstract class Permission
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001593")]
	protected List<int> _List;

	[Cpp2IlInjected.Token(Token = "0x60014D9")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract bool IsPermitted(int connectionId);

	[Cpp2IlInjected.Token(Token = "0x60014DA")]
	[Cpp2IlInjected.Address(RVA = "0x496660", Offset = "0x495660", VA = "0x180496660")]
	public void Add(int connectionId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014DB")]
	[Cpp2IlInjected.Address(RVA = "0x496700", Offset = "0x495700", VA = "0x180496700")]
	public void Remove(int connectionId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014DC")]
	[Cpp2IlInjected.Address(RVA = "0x496750", Offset = "0x495750", VA = "0x180496750")]
	protected Permission()
	{
	}
}
