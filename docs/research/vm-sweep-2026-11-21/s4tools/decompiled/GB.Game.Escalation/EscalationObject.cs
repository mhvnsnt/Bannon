using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x2000663")]
[DisallowMultipleComponent]
public class EscalationObject : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400212F")]
	[SerializeField]
	public List<EscalationEvent> onActives;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002130")]
	[SerializeField]
	public EscalationType escalationType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002131")]
	[SerializeField]
	public string friendlyEscalationName;

	[Cpp2IlInjected.Token(Token = "0x60026B4")]
	[Cpp2IlInjected.Address(RVA = "0x602600", Offset = "0x601600", VA = "0x180602600")]
	public EscalationObject()
	{
	}
}
