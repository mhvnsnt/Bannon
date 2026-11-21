using Cpp2IlInjected;

namespace CoreNet.Model;

[Cpp2IlInjected.Token(Token = "0x20003C6")]
public interface INetCollection
{
	[Cpp2IlInjected.Token(Token = "0x6001442")]
	[Cpp2IlInjected.Address(Slot = "0")]
	int GetCount(string key);
}
