using System;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using CoreNet.Objects;
using Cpp2IlInjected;

namespace CoreNet.Model;

[Cpp2IlInjected.Token(Token = "0x20003D0")]
public class NetModelCollection<T> where T : NetObject
{
	[Cpp2IlInjected.Token(Token = "0x20003D1")]
	public enum Operation
	{
		[Cpp2IlInjected.Token(Token = "0x400155C")]
		INSERT,
		[Cpp2IlInjected.Token(Token = "0x400155D")]
		UPDATE,
		[Cpp2IlInjected.Token(Token = "0x400155E")]
		REMOVE
	}

	[Cpp2IlInjected.Token(Token = "0x20003D2")]
	public delegate void ItemHandler(T item);

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x400155A")]
	private List<T> _Items;

	[Cpp2IlInjected.Token(Token = "0x170001A0")]
	public List<T> Items
	{
		[Cpp2IlInjected.Token(Token = "0x6001490")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000035")]
	public event ItemHandler OnItemAdded
	{
		[Cpp2IlInjected.Token(Token = "0x600148A")]
		[Cpp2IlInjected.Address(RVA = "0x121B870", Offset = "0x121A870", VA = "0x18121B870")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600148B")]
		[Cpp2IlInjected.Address(RVA = "0x121B990", Offset = "0x121A990", VA = "0x18121B990")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000036")]
	public event ItemHandler OnItemUpdated
	{
		[Cpp2IlInjected.Token(Token = "0x600148C")]
		[Cpp2IlInjected.Address(RVA = "0x12479C0", Offset = "0x12469C0", VA = "0x1812479C0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600148D")]
		[Cpp2IlInjected.Address(RVA = "0x1247AE0", Offset = "0x1246AE0", VA = "0x181247AE0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000037")]
	public event ItemHandler OnItemRemoved
	{
		[Cpp2IlInjected.Token(Token = "0x600148E")]
		[Cpp2IlInjected.Address(RVA = "0x1247C00", Offset = "0x1246C00", VA = "0x181247C00")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600148F")]
		[Cpp2IlInjected.Address(RVA = "0x1247D20", Offset = "0x1246D20", VA = "0x181247D20")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001491")]
	[Cpp2IlInjected.Address(RVA = "0x1317110", Offset = "0x1316110", VA = "0x181317110")]
	public void Execute(int index, Operation operation, T item, [Optional] Action onSuccess)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001492")]
	[Cpp2IlInjected.Address(RVA = "0x13172A0", Offset = "0x13162A0", VA = "0x1813172A0")]
	public void Clear()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001493")]
	[Cpp2IlInjected.Address(RVA = "0x13172D0", Offset = "0x13162D0", VA = "0x1813172D0", Slot = "3")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001494")]
	[Cpp2IlInjected.Address(RVA = "0x13174B0", Offset = "0x13164B0", VA = "0x1813174B0")]
	private void Insert(int index, T item, Action onSuccess)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001495")]
	[Cpp2IlInjected.Address(RVA = "0x1317740", Offset = "0x1316740", VA = "0x181317740")]
	private void Update(int index, T item, Action onSuccess)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001496")]
	[Cpp2IlInjected.Address(RVA = "0x13179D0", Offset = "0x13169D0", VA = "0x1813179D0")]
	private void Remove(int index, T item, Action onSuccess)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001497")]
	[Cpp2IlInjected.Address(RVA = "0x1317D60", Offset = "0x1316D60", VA = "0x181317D60")]
	public NetModelCollection()
	{
	}
}
