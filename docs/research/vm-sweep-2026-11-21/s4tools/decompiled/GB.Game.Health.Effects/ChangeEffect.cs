using Cpp2IlInjected;
using GB.Game.Health.Events;

namespace GB.Game.Health.Effects;

[Cpp2IlInjected.Token(Token = "0x2000691")]
public interface ChangeEffect
{
	[Cpp2IlInjected.Token(Token = "0x6002785")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void OnChanged(ChangeEvent arg);
}
