using Cpp2IlInjected;

namespace GB.Environment.Breakable;

[Cpp2IlInjected.Token(Token = "0x200081D")]
public interface IBreakable
{
	[Cpp2IlInjected.Token(Token = "0x200081E")]
	public delegate void BreakableEvent(IBreakable brokenObject, object info);

	[Cpp2IlInjected.Token(Token = "0x17000514")]
	bool IsBroken
	{
		[Cpp2IlInjected.Token(Token = "0x60031BC")]
		[Cpp2IlInjected.Address(Slot = "0")]
		get;
	}

	[Cpp2IlInjected.Token(Token = "0x1400009D")]
	event BreakableEvent OnBroken;

	[Cpp2IlInjected.Token(Token = "0x60031BD")]
	[Cpp2IlInjected.Address(Slot = "1")]
	void Break();
}
