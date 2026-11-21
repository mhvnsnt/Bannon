using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x2000062")]
public interface IDataStorage
{
	[Cpp2IlInjected.Token(Token = "0x60001F3")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void Save(string data);

	[Cpp2IlInjected.Token(Token = "0x60001F4")]
	[Cpp2IlInjected.Address(Slot = "1")]
	string Load();

	[Cpp2IlInjected.Token(Token = "0x60001F5")]
	[Cpp2IlInjected.Address(Slot = "2")]
	void Shutdown();
}
