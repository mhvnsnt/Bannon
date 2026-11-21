using Cpp2IlInjected;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x200062B")]
public interface IKillTriggered
{
	[Cpp2IlInjected.Token(Token = "0x6002598")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void Kill(KillVolumeEvent trigger);
}
