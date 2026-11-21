using Cpp2IlInjected;
using GB.Game.Health.Events;

namespace GB.Game.Health.Effects;

[Cpp2IlInjected.Token(Token = "0x2000692")]
public interface MultiplyEffect
{
	[Cpp2IlInjected.Token(Token = "0x6002786")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void OnChangedEffect(ChangeEffectEvent arg);
}
