using Cpp2IlInjected;
using GB.Game.Objective;
using GB.Networking.Objects;
using UnityEngine;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x2000666")]
[AddComponentMenu(null)]
public abstract class EscalationObjectivePartTrigger : EscalationTriggerable
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002136")]
	private bool _objectivePartAchieved;

	[Cpp2IlInjected.Token(Token = "0x170003D4")]
	public bool IsObjectiveComplete
	{
		[Cpp2IlInjected.Token(Token = "0x60026BE")]
		[Cpp2IlInjected.Address(RVA = "0x4B6A70", Offset = "0x4B5A70", VA = "0x1804B6A70")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60026BF")]
	[Cpp2IlInjected.Address(RVA = "0xB5B800", Offset = "0xB5A800", VA = "0x180B5B800")]
	protected T AssignObjective<T>() where T : ObjectivePart
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026C0")]
	[Cpp2IlInjected.Address(RVA = "0x602F80", Offset = "0x601F80", VA = "0x180602F80")]
	private bool ObjectivePartAchieved(NetBeast beast, ObjectivePart obj)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026C1")]
	[Cpp2IlInjected.Address(RVA = "0x4B6A70", Offset = "0x4B5A70", VA = "0x1804B6A70", Slot = "6")]
	protected sealed override bool CanActivate()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026C2")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "8")]
	protected virtual bool OnAchievedConditions()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026C3")]
	[Cpp2IlInjected.Address(RVA = "0x602F70", Offset = "0x601F70", VA = "0x180602F70")]
	protected EscalationObjectivePartTrigger()
	{
	}
}
