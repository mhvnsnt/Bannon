using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Model;

[Cpp2IlInjected.Token(Token = "0x20003C9")]
public class NetItemBucket<T> : NetBucket where T : NetObject, new()
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001541")]
	private Dictionary<string, NetModelItem<T>> _Items;

	[Cpp2IlInjected.Token(Token = "0x6001452")]
	[Cpp2IlInjected.Address(RVA = "0x1315280", Offset = "0x1314280", VA = "0x181315280")]
	public NetItemBucket(short code)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001453")]
	[Cpp2IlInjected.Address(RVA = "0x1316330", Offset = "0x1315330", VA = "0x181316330")]
	public T Get(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001454")]
	[Cpp2IlInjected.Address(RVA = "0x13163D0", Offset = "0x13153D0", VA = "0x1813163D0")]
	public void Set(string key, T item, [Optional] Action onSuccess)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001455")]
	[Cpp2IlInjected.Address(RVA = "0x1316520", Offset = "0x1315520", VA = "0x181316520")]
	public void Subscribe(string key, NetModelItem<T>.ItemHandler handler)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001456")]
	[Cpp2IlInjected.Address(RVA = "0x1316640", Offset = "0x1315640", VA = "0x181316640")]
	public void Unsubscribe(string key, NetModelItem<T>.ItemHandler handler)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001457")]
	[Cpp2IlInjected.Address(RVA = "0x13167B0", Offset = "0x13157B0", VA = "0x1813167B0", Slot = "4")]
	public override void Clear()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001458")]
	[Cpp2IlInjected.Address(RVA = "0x13168A0", Offset = "0x13158A0", VA = "0x1813168A0", Slot = "5")]
	public override void PropagateAllToClient(NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001459")]
	[Cpp2IlInjected.Address(RVA = "0x1316C20", Offset = "0x1315C20", VA = "0x181316C20", Slot = "3")]
	public override string ToString()
	{
		return null;
	}
}
