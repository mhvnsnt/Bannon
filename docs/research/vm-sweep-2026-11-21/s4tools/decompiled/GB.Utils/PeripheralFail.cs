using Cpp2IlInjected;

namespace GB.Utils;

[Cpp2IlInjected.Token(Token = "0x20007E3")]
internal enum PeripheralFail
{
	[Cpp2IlInjected.Token(Token = "0x400280B")]
	ControllerDisconnected = 1,
	[Cpp2IlInjected.Token(Token = "0x400280C")]
	HeadsetRemoved,
	[Cpp2IlInjected.Token(Token = "0x400280D")]
	TrackerDisconnected,
	[Cpp2IlInjected.Token(Token = "0x400280E")]
	HeadsetDisconnected,
	[Cpp2IlInjected.Token(Token = "0x400280F")]
	FocusLost
}
