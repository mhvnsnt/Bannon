using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Model;

[Cpp2IlInjected.Token(Token = "0x20003C8")]
public class NetCollectionBucket<T> : NetBucket, INetCollection where T : NetObject, new()
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001540")]
	private Dictionary<string, NetModelCollection<T>> _Collections;

	[Cpp2IlInjected.Token(Token = "0x6001448")]
	[Cpp2IlInjected.Address(RVA = "0x1315280", Offset = "0x1314280", VA = "0x181315280")]
	public NetCollectionBucket(short code)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001449")]
	[Cpp2IlInjected.Address(RVA = "0x1315310", Offset = "0x1314310", VA = "0x181315310")]
	public void Execute(string key, int index, NetModelCollection<T>.Operation operation, T item, [Optional] Action onSuccess)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600144A")]
	[Cpp2IlInjected.Address(RVA = "0x1315460", Offset = "0x1314460", VA = "0x181315460")]
	public List<T> Get(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600144B")]
	[Cpp2IlInjected.Address(RVA = "0x1315550", Offset = "0x1314550", VA = "0x181315550", Slot = "6")]
	public int GetCount(string key)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600144C")]
	[Cpp2IlInjected.Address(RVA = "0x13155C0", Offset = "0x13145C0", VA = "0x1813155C0")]
	public int IndexOf(string key, T item)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600144D")]
	[Cpp2IlInjected.Address(RVA = "0x1315690", Offset = "0x1314690", VA = "0x181315690")]
	public void Subscribe(string key, NetModelCollection<T>.ItemHandler addedHandler, NetModelCollection<T>.ItemHandler updateHandler, NetModelCollection<T>.ItemHandler removedHandler)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600144E")]
	[Cpp2IlInjected.Address(RVA = "0x1315860", Offset = "0x1314860", VA = "0x181315860")]
	public void Unsubscribe(string key, NetModelCollection<T>.ItemHandler addedHandler, NetModelCollection<T>.ItemHandler updateHandler, NetModelCollection<T>.ItemHandler removedHandler)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600144F")]
	[Cpp2IlInjected.Address(RVA = "0x13159C0", Offset = "0x13149C0", VA = "0x1813159C0", Slot = "4")]
	public override void Clear()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001450")]
	[Cpp2IlInjected.Address(RVA = "0x1315AC0", Offset = "0x1314AC0", VA = "0x181315AC0", Slot = "5")]
	public override void PropagateAllToClient(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001451")]
	[Cpp2IlInjected.Address(RVA = "0x1315D80", Offset = "0x1314D80", VA = "0x181315D80", Slot = "3")]
	public override string ToString()
	{
		return null;
	}
}
