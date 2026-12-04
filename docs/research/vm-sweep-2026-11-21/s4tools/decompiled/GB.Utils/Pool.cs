using System;
using System.Collections.Generic;
using Cpp2IlInjected;

namespace GB.Utils;

[Cpp2IlInjected.Token(Token = "0x20007DC")]
public class Pool<T>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40027FD")]
	private readonly Stack<T> objects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40027FE")]
	private readonly Func<T> objectGenerator;

	[Cpp2IlInjected.Token(Token = "0x170004E6")]
	public int Count
	{
		[Cpp2IlInjected.Token(Token = "0x600304F")]
		[Cpp2IlInjected.Address(RVA = "0x135D650", Offset = "0x135C650", VA = "0x18135D650")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600304C")]
	[Cpp2IlInjected.Address(RVA = "0x135D500", Offset = "0x135C500", VA = "0x18135D500")]
	public Pool(Func<T> objectGenerator)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600304D")]
	[Cpp2IlInjected.Address(RVA = "0x135D590", Offset = "0x135C590", VA = "0x18135D590")]
	public T Take()
	{
		return (T)null;
	}

	[Cpp2IlInjected.Token(Token = "0x600304E")]
	[Cpp2IlInjected.Address(RVA = "0x135D620", Offset = "0x135C620", VA = "0x18135D620")]
	public void Return(T item)
	{
	}
}
