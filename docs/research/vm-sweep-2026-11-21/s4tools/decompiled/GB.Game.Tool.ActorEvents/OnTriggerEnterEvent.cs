using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Tool.ActorEvents;

[Cpp2IlInjected.Token(Token = "0x2000652")]
public class OnTriggerEnterEvent : OnActorEventBase
{
	[Cpp2IlInjected.Token(Token = "0x6002670")]
	[Cpp2IlInjected.Address(RVA = "0x5FFA80", Offset = "0x5FEA80", VA = "0x1805FFA80")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002671")]
	[Cpp2IlInjected.Address(RVA = "0x5FF7D0", Offset = "0x5FE7D0", VA = "0x1805FF7D0")]
	public OnTriggerEnterEvent()
	{
	}
}
