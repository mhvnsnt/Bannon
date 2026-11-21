using Cpp2IlInjected;

namespace GB.Setup;

[Cpp2IlInjected.Token(Token = "0x200050B")]
public interface IDeferredActivator
{
	[Cpp2IlInjected.Token(Token = "0x6001CBE")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void BeginDeferredActivation();

	[Cpp2IlInjected.Token(Token = "0x6001CBF")]
	[Cpp2IlInjected.Address(Slot = "1")]
	bool HasFinishedDeferredActivation();
}
