using Cpp2IlInjected;

namespace GB.Achievements;

[Cpp2IlInjected.Token(Token = "0x20007FD")]
public enum AchievementTriggerType
{
	[Cpp2IlInjected.Token(Token = "0x400289C")]
	OnAnythingEnter,
	[Cpp2IlInjected.Token(Token = "0x400289D")]
	OnAnythingHold,
	[Cpp2IlInjected.Token(Token = "0x400289E")]
	OnAnythingExit,
	[Cpp2IlInjected.Token(Token = "0x400289F")]
	OnAnyBeastPartEnter,
	[Cpp2IlInjected.Token(Token = "0x40028A0")]
	OnAnyBeastPartHold,
	[Cpp2IlInjected.Token(Token = "0x40028A1")]
	OnAnyBeastPartExit,
	[Cpp2IlInjected.Token(Token = "0x40028A2")]
	OnSpecificBeastPartEnter,
	[Cpp2IlInjected.Token(Token = "0x40028A3")]
	OnSpecificBeastPartHold,
	[Cpp2IlInjected.Token(Token = "0x40028A4")]
	OnSpecificBeastPartExit,
	[Cpp2IlInjected.Token(Token = "0x40028A5")]
	OnSpecificItemEnter,
	[Cpp2IlInjected.Token(Token = "0x40028A6")]
	OnSpecificItemHold,
	[Cpp2IlInjected.Token(Token = "0x40028A7")]
	OnSpecificItemExit
}
