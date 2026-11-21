using System.Collections.Generic;
using Cpp2IlInjected;

namespace CoreNet.Threading;

[Cpp2IlInjected.Token(Token = "0x2000388")]
public class ConcurrentQueue<T>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001464")]
	private List<T> _List;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001465")]
	private object _SyncLock;

	[Cpp2IlInjected.Token(Token = "0x60012DE")]
	[Cpp2IlInjected.Address(RVA = "0xED85E0", Offset = "0xED75E0", VA = "0x180ED85E0")]
	public void Add(T value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012DF")]
	[Cpp2IlInjected.Address(RVA = "0xED8780", Offset = "0xED7780", VA = "0x180ED8780")]
	public void Clear()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012E0")]
	[Cpp2IlInjected.Address(RVA = "0xED8900", Offset = "0xED7900", VA = "0x180ED8900")]
	public T GetNext()
	{
		return (T)null;
	}

	[Cpp2IlInjected.Token(Token = "0x60012E1")]
	[Cpp2IlInjected.Address(RVA = "0xED8AC0", Offset = "0xED7AC0", VA = "0x180ED8AC0")]
	public int GetCount()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60012E2")]
	[Cpp2IlInjected.Address(RVA = "0xED8C50", Offset = "0xED7C50", VA = "0x180ED8C50")]
	public ConcurrentQueue()
	{
	}
}
