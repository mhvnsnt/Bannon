using Cpp2IlInjected;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003AD")]
public interface ISpawnParam
{
	[Cpp2IlInjected.Token(Token = "0x60013D4")]
	[Cpp2IlInjected.Address(Slot = "0")]
	string GetParamName();

	[Cpp2IlInjected.Token(Token = "0x60013D5")]
	[Cpp2IlInjected.Address(Slot = "1")]
	object GetParamValue();
}
