using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Game.Escalation;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000660")]
public class EscalationEvent : UnityEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400211D")]
	[SerializeField]
	public string escalationClassTypeName;

	[Cpp2IlInjected.Token(Token = "0x600269D")]
	[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
	public EscalationEvent()
	{
	}
}
