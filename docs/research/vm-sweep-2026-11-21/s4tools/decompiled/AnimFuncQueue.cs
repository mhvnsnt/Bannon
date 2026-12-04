using System;
using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x2000080")]
public class AnimFuncQueue
{
	[Cpp2IlInjected.Token(Token = "0x2000081")]
	private struct Func
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40001B4")]
		public float time;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40001B5")]
		public Action func;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40001B6")]
		public Action<object> funcWithUserData;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40001B7")]
		public object userData;
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40001B2")]
	private Func[] funcs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40001B3")]
	private uint funcsNum;

	[Cpp2IlInjected.Token(Token = "0x600026E")]
	[Cpp2IlInjected.Address(RVA = "0x3DF7D0", Offset = "0x3DE7D0", VA = "0x1803DF7D0")]
	public AnimFuncQueue(int maxSize = 2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600026F")]
	[Cpp2IlInjected.Address(RVA = "0x3DF820", Offset = "0x3DE820", VA = "0x1803DF820")]
	public void Update(float timeStep)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000270")]
	[Cpp2IlInjected.Address(RVA = "0x3DF960", Offset = "0x3DE960", VA = "0x1803DF960")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000271")]
	[Cpp2IlInjected.Address(RVA = "0x3DFAE0", Offset = "0x3DEAE0", VA = "0x1803DFAE0")]
	public void Queue(Action func, float time)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000272")]
	[Cpp2IlInjected.Address(RVA = "0x3DFBF0", Offset = "0x3DEBF0", VA = "0x1803DFBF0")]
	public void Queue(Action<object> func, float time, object userData)
	{
	}
}
