using Cpp2IlInjected;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x200045F")]
public class ConstQueue<T> where T : new()
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001790")]
	public T[] _data;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001791")]
	private int _dataIndexCurrent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001792")]
	private int _dataIndexTarget;

	[Cpp2IlInjected.Token(Token = "0x1700020D")]
	public int FrontIndex
	{
		[Cpp2IlInjected.Token(Token = "0x600186D")]
		[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700020E")]
	public int MaxSize
	{
		[Cpp2IlInjected.Token(Token = "0x600186F")]
		[Cpp2IlInjected.Address(RVA = "0x85FB40", Offset = "0x85EB40", VA = "0x18085FB40")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700020F")]
	public bool Any
	{
		[Cpp2IlInjected.Token(Token = "0x6001870")]
		[Cpp2IlInjected.Address(RVA = "0xEDB320", Offset = "0xEDA320", VA = "0x180EDB320")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000210")]
	public T this[int index]
	{
		[Cpp2IlInjected.Token(Token = "0x6001871")]
		[Cpp2IlInjected.Address(RVA = "0xEDB330", Offset = "0xEDA330", VA = "0x180EDB330")]
		get
		{
			return (T)null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000211")]
	public int Length
	{
		[Cpp2IlInjected.Token(Token = "0x6001872")]
		[Cpp2IlInjected.Address(RVA = "0xEDB370", Offset = "0xEDA370", VA = "0x180EDB370")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001873")]
		[Cpp2IlInjected.Address(RVA = "0xEDB3D0", Offset = "0xEDA3D0", VA = "0x180EDB3D0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001869")]
	[Cpp2IlInjected.Address(RVA = "0xEDB190", Offset = "0xEDA190", VA = "0x180EDB190")]
	public ConstQueue(int size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600186A")]
	[Cpp2IlInjected.Address(RVA = "0xEDB250", Offset = "0xEDA250", VA = "0x180EDB250")]
	public void Enqueue(T obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600186B")]
	[Cpp2IlInjected.Address(RVA = "0xEDB2A0", Offset = "0xEDA2A0", VA = "0x180EDB2A0")]
	public T Dequeue()
	{
		return (T)null;
	}

	[Cpp2IlInjected.Token(Token = "0x600186C")]
	[Cpp2IlInjected.Address(RVA = "0xEDB2E0", Offset = "0xEDA2E0", VA = "0x180EDB2E0")]
	public void Clear()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600186E")]
	[Cpp2IlInjected.Address(RVA = "0xEDB2F0", Offset = "0xEDA2F0", VA = "0x180EDB2F0")]
	public T Peek()
	{
		return (T)null;
	}
}
