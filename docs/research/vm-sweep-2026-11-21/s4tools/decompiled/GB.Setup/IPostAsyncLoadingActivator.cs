using Cpp2IlInjected;

namespace GB.Setup;

[Cpp2IlInjected.Token(Token = "0x200050D")]
public interface IPostAsyncLoadingActivator
{
	[Cpp2IlInjected.Token(Token = "0x6001CC4")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void BeginPostAsyncLoadingActivation();

	[Cpp2IlInjected.Token(Token = "0x6001CC5")]
	[Cpp2IlInjected.Address(Slot = "1")]
	bool HasFinishedPostAsyncLoadingActivation();
}
