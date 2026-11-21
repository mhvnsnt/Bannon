using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006B4")]
public interface ILoadedAsset : ICompleteTracker
{
	[Cpp2IlInjected.Token(Token = "0x6002846")]
	[Cpp2IlInjected.Address(Slot = "0")]
	bool Loading();

	[Cpp2IlInjected.Token(Token = "0x6002847")]
	[Cpp2IlInjected.Address(Slot = "1")]
	void LoadData([Optional] Action OnComplete);

	[Cpp2IlInjected.Token(Token = "0x6002848")]
	[Cpp2IlInjected.Address(Slot = "2")]
	void Unload();
}
