using Cpp2IlInjected;
using Femur;

namespace GB.Game.Tool.ActorEvents;

[Cpp2IlInjected.Token(Token = "0x2000651")]
public class OnDeathTriggerEvent : OnActorEventBase
{
	[Cpp2IlInjected.Token(Token = "0x600266C")]
	[Cpp2IlInjected.Address(RVA = "0x5FF820", Offset = "0x5FE820", VA = "0x1805FF820")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600266D")]
	[Cpp2IlInjected.Address(RVA = "0x5FF8C0", Offset = "0x5FE8C0", VA = "0x1805FF8C0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600266E")]
	[Cpp2IlInjected.Address(RVA = "0x5FF960", Offset = "0x5FE960", VA = "0x1805FF960")]
	private void OnActorStateChangedServer(Actor actor, int connectionId, Actor.ActorState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600266F")]
	[Cpp2IlInjected.Address(RVA = "0x5FF7D0", Offset = "0x5FE7D0", VA = "0x1805FF7D0")]
	public OnDeathTriggerEvent()
	{
	}
}
