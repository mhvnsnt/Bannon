using System;
using Cpp2IlInjected;

namespace GB.Game.Health.Events;

[Cpp2IlInjected.Token(Token = "0x2000695")]
public class BaseEvent : EventArgs
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40021C6")]
	protected HealthTracker _health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021C7")]
	private bool _used;

	[Cpp2IlInjected.Token(Token = "0x170003EA")]
	public HealthTracker Health
	{
		[Cpp2IlInjected.Token(Token = "0x6002789")]
		[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003EB")]
	public bool Used
	{
		[Cpp2IlInjected.Token(Token = "0x600278A")]
		[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600278B")]
	[Cpp2IlInjected.Address(RVA = "0x60DD60", Offset = "0x60CD60", VA = "0x18060DD60")]
	public bool Use()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600278C")]
	[Cpp2IlInjected.Address(RVA = "0x60DD70", Offset = "0x60CD70", VA = "0x18060DD70", Slot = "4")]
	public virtual void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600278D")]
	[Cpp2IlInjected.Address(RVA = "0x60DD80", Offset = "0x60CD80", VA = "0x18060DD80")]
	public BaseEvent(HealthTracker target)
	{
	}
}
