using System;
using System.Collections.Generic;
using Cpp2IlInjected;

namespace GB.Networking.Router;

[Cpp2IlInjected.Token(Token = "0x2000898")]
public class EventLogic<T>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4002A70")]
	private Dictionary<int, Action<T>> OnTriggerServer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4002A71")]
	private Dictionary<int, Action<T>> OnTriggerClient;

	[Cpp2IlInjected.Token(Token = "0x600348D")]
	[Cpp2IlInjected.Address(RVA = "0x112F570", Offset = "0x112E570", VA = "0x18112F570")]
	public void AddServerTrigger(int key, Action<T> action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600348E")]
	[Cpp2IlInjected.Address(RVA = "0x112F6A0", Offset = "0x112E6A0", VA = "0x18112F6A0")]
	public void AddClientTrigger(int key, Action<T> action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600348F")]
	[Cpp2IlInjected.Address(RVA = "0x112F7D0", Offset = "0x112E7D0", VA = "0x18112F7D0")]
	public void RemoveServerTrigger(int key, Action<T> action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003490")]
	[Cpp2IlInjected.Address(RVA = "0x112F8D0", Offset = "0x112E8D0", VA = "0x18112F8D0")]
	public void RemoveClientTrigger(int key, Action<T> action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003491")]
	[Cpp2IlInjected.Address(RVA = "0x112F9D0", Offset = "0x112E9D0", VA = "0x18112F9D0")]
	public void ServerTrigger(int key, T value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003492")]
	[Cpp2IlInjected.Address(RVA = "0x112FAB0", Offset = "0x112EAB0", VA = "0x18112FAB0")]
	public void ClientTrigger(int key, T value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003493")]
	[Cpp2IlInjected.Address(RVA = "0x112FB90", Offset = "0x112EB90", VA = "0x18112FB90")]
	public EventLogic()
	{
	}
}
[Cpp2IlInjected.Token(Token = "0x2000899")]
public class EventLogic<T1, T2>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4002A72")]
	private Dictionary<int, Action<T1, T2>> OnTriggerServer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4002A73")]
	private Dictionary<int, Action<T1, T2>> OnTriggerClient;

	[Cpp2IlInjected.Token(Token = "0x6003494")]
	[Cpp2IlInjected.Address(RVA = "0x112F570", Offset = "0x112E570", VA = "0x18112F570")]
	public void AddServerTrigger(int key, Action<T1, T2> action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003495")]
	[Cpp2IlInjected.Address(RVA = "0x112F6A0", Offset = "0x112E6A0", VA = "0x18112F6A0")]
	public void AddClientTrigger(int key, Action<T1, T2> action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003496")]
	[Cpp2IlInjected.Address(RVA = "0x112F7D0", Offset = "0x112E7D0", VA = "0x18112F7D0")]
	public void RemoveServerTrigger(int key, Action<T1, T2> action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003497")]
	[Cpp2IlInjected.Address(RVA = "0x112F8D0", Offset = "0x112E8D0", VA = "0x18112F8D0")]
	public void RemoveClientTrigger(int key, Action<T1, T2> action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003498")]
	[Cpp2IlInjected.Address(RVA = "0x112FE00", Offset = "0x112EE00", VA = "0x18112FE00")]
	public void ServerTrigger(int key, T1 value1, T2 value2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003499")]
	[Cpp2IlInjected.Address(RVA = "0x112FEE0", Offset = "0x112EEE0", VA = "0x18112FEE0")]
	public void ClientTrigger(int key, T1 value1, T2 value2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600349A")]
	[Cpp2IlInjected.Address(RVA = "0x112FB90", Offset = "0x112EB90", VA = "0x18112FB90")]
	public EventLogic()
	{
	}
}
