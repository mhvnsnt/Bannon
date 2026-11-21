using Cpp2IlInjected;
using GB.Game.Health.Events;

namespace GB.Game.Health.Effects;

[Cpp2IlInjected.Token(Token = "0x2000694")]
public interface ResurrectedEffect
{
	[Cpp2IlInjected.Token(Token = "0x6002788")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void OnResurrected(ChangeEvent arg);
}
