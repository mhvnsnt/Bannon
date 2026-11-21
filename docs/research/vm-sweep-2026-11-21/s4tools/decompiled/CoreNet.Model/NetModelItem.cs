using System;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using CoreNet.Objects;
using Cpp2IlInjected;

namespace CoreNet.Model;

[Cpp2IlInjected.Token(Token = "0x20003D3")]
public class NetModelItem<T> where T : NetObject
{
	[Cpp2IlInjected.Token(Token = "0x20003D4")]
	public delegate void ItemHandler(T item);

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001560")]
	private T _Item;

	[Cpp2IlInjected.Token(Token = "0x170001A1")]
	public T Item
	{
		[Cpp2IlInjected.Token(Token = "0x600149E")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000038")]
	public event ItemHandler OnItemUpdated
	{
		[Cpp2IlInjected.Token(Token = "0x600149C")]
		[Cpp2IlInjected.Address(RVA = "0x121B870", Offset = "0x121A870", VA = "0x18121B870")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600149D")]
		[Cpp2IlInjected.Address(RVA = "0x121B990", Offset = "0x121A990", VA = "0x18121B990")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600149F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetModelItem()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014A0")]
	[Cpp2IlInjected.Address(RVA = "0x1317DE0", Offset = "0x1316DE0", VA = "0x181317DE0")]
	public void Set(T item, [Optional] Action onSuccess)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014A1")]
	[Cpp2IlInjected.Address(RVA = "0x1317E40", Offset = "0x1316E40", VA = "0x181317E40")]
	public void Clear()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014A2")]
	[Cpp2IlInjected.Address(RVA = "0x1317E60", Offset = "0x1316E60", VA = "0x181317E60", Slot = "3")]
	public override string ToString()
	{
		return null;
	}
}
