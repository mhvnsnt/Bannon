using Cpp2IlInjected;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006B6")]
internal interface IDataRegister
{
	[Cpp2IlInjected.Token(Token = "0x600284E")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void Register();

	[Cpp2IlInjected.Token(Token = "0x600284F")]
	[Cpp2IlInjected.Address(Slot = "1")]
	void Unregister();
}
