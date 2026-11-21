using System.Collections.Generic;
using Cpp2IlInjected;

namespace GB.Setup;

[Cpp2IlInjected.Token(Token = "0x200050C")]
public interface IAsyncResourceLoader
{
	[Cpp2IlInjected.Token(Token = "0x6001CC0")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void BeginAsyncLoading();

	[Cpp2IlInjected.Token(Token = "0x6001CC1")]
	[Cpp2IlInjected.Address(Slot = "1")]
	IList<object> GetAssetKeys();

	[Cpp2IlInjected.Token(Token = "0x6001CC2")]
	[Cpp2IlInjected.Address(Slot = "2")]
	bool HasFinishedAsyncLoading();

	[Cpp2IlInjected.Token(Token = "0x6001CC3")]
	[Cpp2IlInjected.Address(Slot = "3")]
	bool HasErrors();
}
