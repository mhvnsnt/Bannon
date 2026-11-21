using System;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200045E")]
public class ConstArray<T>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x400178E")]
	public T[] _data;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x400178F")]
	[ReadOnly]
	[SerializeField]
	private uint _dataNum;

	[Cpp2IlInjected.Token(Token = "0x17000208")]
	public T this[uint key]
	{
		[Cpp2IlInjected.Token(Token = "0x6001861")]
		[Cpp2IlInjected.Address(RVA = "0xEDB030", Offset = "0xEDA030", VA = "0x180EDB030")]
		get
		{
			return (T)null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001862")]
		[Cpp2IlInjected.Address(RVA = "0xEDB060", Offset = "0xEDA060", VA = "0x180EDB060")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000209")]
	public T this[int key]
	{
		[Cpp2IlInjected.Token(Token = "0x6001863")]
		[Cpp2IlInjected.Address(RVA = "0xEDB090", Offset = "0xEDA090", VA = "0x180EDB090")]
		get
		{
			return (T)null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001864")]
		[Cpp2IlInjected.Address(RVA = "0xEDB0C0", Offset = "0xEDA0C0", VA = "0x180EDB0C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700020A")]
	public uint Length
	{
		[Cpp2IlInjected.Token(Token = "0x6001865")]
		[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
		get
		{
			return default(uint);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700020B")]
	public int sLength
	{
		[Cpp2IlInjected.Token(Token = "0x6001866")]
		[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700020C")]
	public int MaxSize
	{
		[Cpp2IlInjected.Token(Token = "0x6001867")]
		[Cpp2IlInjected.Address(RVA = "0x85FB40", Offset = "0x85EB40", VA = "0x18085FB40")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001858")]
	[Cpp2IlInjected.Address(RVA = "0xEDAAE0", Offset = "0xED9AE0", VA = "0x180EDAAE0")]
	public ConstArray(uint size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001859")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	protected ConstArray()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600185A")]
	[Cpp2IlInjected.Address(RVA = "0xEDAB30", Offset = "0xED9B30", VA = "0x180EDAB30")]
	public void Add(T obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600185B")]
	[Cpp2IlInjected.Address(RVA = "0xEDAC20", Offset = "0xED9C20", VA = "0x180EDAC20")]
	public void Insert(T obj, uint index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600185C")]
	[Cpp2IlInjected.Address(RVA = "0xEDADA0", Offset = "0xED9DA0", VA = "0x180EDADA0")]
	public void Remove(T objectT)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600185D")]
	[Cpp2IlInjected.Address(RVA = "0xEDAE70", Offset = "0xED9E70", VA = "0x180EDAE70")]
	public void RemoveAtIndex(uint index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600185E")]
	[Cpp2IlInjected.Address(RVA = "0xEDAEB0", Offset = "0xED9EB0", VA = "0x180EDAEB0")]
	public bool Contains(T objectT)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600185F")]
	[Cpp2IlInjected.Address(RVA = "0xEDAF50", Offset = "0xED9F50", VA = "0x180EDAF50")]
	public void RemoveStable(T objectT)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001860")]
	[Cpp2IlInjected.Address(RVA = "0x8B32A0", Offset = "0x8B22A0", VA = "0x1808B32A0")]
	public void Clear()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001868")]
	[Cpp2IlInjected.Address(RVA = "0xEDB0F0", Offset = "0xEDA0F0", VA = "0x180EDB0F0")]
	public T[] ToArray()
	{
		return null;
	}
}
