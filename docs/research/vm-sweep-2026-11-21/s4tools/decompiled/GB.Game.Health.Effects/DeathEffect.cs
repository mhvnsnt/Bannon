using Cpp2IlInjected;
using GB.Game.Health.Events;

namespace GB.Game.Health.Effects;

[Cpp2IlInjected.Token(Token = "0x2000693")]
public interface DeathEffect
{
	[Cpp2IlInjected.Token(Token = "0x6002787")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void OnDeath(DeathEvent arg);
}
