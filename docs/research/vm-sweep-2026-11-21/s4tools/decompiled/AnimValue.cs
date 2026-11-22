using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x2000078")]
public abstract class AnimValue<T>
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001A5")]
	public Action OnComplete;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001A6")]
	public Action OnInterrupted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001A7")]
	public Func<float, float> Interpolate;

	[Cpp2IlInjected.Token(Token = "0x40001A8")]
	public static readonly Func<float, float> Linear;

	[Cpp2IlInjected.Token(Token = "0x40001A9")]
	public static readonly Func<float, float> SmoothStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001AA")]
	public T vStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001AB")]
	public T vEnd;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001AC")]
	public T vCurrent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001AD")]
	private float animTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001AE")]
	private float animTimeMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40001AF")]
	private float delayTime;

	[Cpp2IlInjected.Token(Token = "0x1700002C")]
	public bool animating
	{
		[Cpp2IlInjected.Token(Token = "0x600024D")]
		[Cpp2IlInjected.Address(RVA = "0x5C2340", Offset = "0x5C1340", VA = "0x1805C2340")]
		[CompilerGenerated]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x600024E")]
		[Cpp2IlInjected.Address(RVA = "0xF133A0", Offset = "0xF123A0", VA = "0x180F133A0")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700002D")]
	public T Target
	{
		[Cpp2IlInjected.Token(Token = "0x6000253")]
		[Cpp2IlInjected.Address(RVA = "0x4F29C0", Offset = "0x4F19C0", VA = "0x1804F29C0")]
		get
		{
			return (T)null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700002E")]
	public T Value
	{
		[Cpp2IlInjected.Token(Token = "0x6000254")]
		[Cpp2IlInjected.Address(RVA = "0x791050", Offset = "0x790050", VA = "0x180791050")]
		get
		{
			return (T)null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000255")]
		[Cpp2IlInjected.Address(RVA = "0xF13670", Offset = "0xF12670", VA = "0x180F13670")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600024F")]
	[Cpp2IlInjected.Address(RVA = "0xF133B0", Offset = "0xF123B0", VA = "0x180F133B0")]
	public T Update()
	{
		return (T)null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000250")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract T Update(float step);

	[Cpp2IlInjected.Token(Token = "0x6000251")]
	[Cpp2IlInjected.Address(RVA = "0xF13430", Offset = "0xF12430", VA = "0x180F13430")]
	public void AnimateTo(T value, float duration, float delay = 0f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000252")]
	[Cpp2IlInjected.Address(RVA = "0xF13500", Offset = "0xF12500", VA = "0x180F13500")]
	protected float _UpdateInternals(float step)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000256")]
	[Cpp2IlInjected.Address(RVA = "0xF136A0", Offset = "0xF126A0", VA = "0x180F136A0")]
	protected AnimValue()
	{
	}
}
