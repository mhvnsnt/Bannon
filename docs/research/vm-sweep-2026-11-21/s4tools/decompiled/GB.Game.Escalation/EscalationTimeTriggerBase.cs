using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x2000669")]
[AddComponentMenu(null)]
public abstract class EscalationTimeTriggerBase : EscalationTriggerable
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400213D")]
	protected float _escalationTimePercentComplete;

	[Cpp2IlInjected.Token(Token = "0x60026CC")]
	[Cpp2IlInjected.Address(RVA = "0x603220", Offset = "0x602220", VA = "0x180603220", Slot = "4")]
	protected override void OnInitialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026CD")]
	[Cpp2IlInjected.Address(RVA = "0x603230", Offset = "0x602230", VA = "0x180603230", Slot = "7")]
	public override void OnUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026CE")]
	[Cpp2IlInjected.Address(RVA = "0x602F70", Offset = "0x601F70", VA = "0x180602F70")]
	protected EscalationTimeTriggerBase()
	{
	}
}
