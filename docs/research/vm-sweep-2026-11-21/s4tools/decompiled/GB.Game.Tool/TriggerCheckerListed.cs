using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using GB.Game.Tool.ActorEvents;
using GB.Game.Tool.ActorEvents.Triggers;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x200063B")]
public class TriggerCheckerListed : MonoBehaviour, ITriggerBase, IActorOnTriggerEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400208E")]
	[SerializeField]
	private bool _neededInList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400208F")]
	private List<Actor> _listed;

	[Cpp2IlInjected.Token(Token = "0x6002610")]
	[Cpp2IlInjected.Address(RVA = "0x5F9310", Offset = "0x5F8310", VA = "0x1805F9310")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002611")]
	[Cpp2IlInjected.Address(RVA = "0x5F93B0", Offset = "0x5F83B0", VA = "0x1805F93B0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002612")]
	[Cpp2IlInjected.Address(RVA = "0x5F9450", Offset = "0x5F8450", VA = "0x1805F9450")]
	private void Actor_OnActorDestroyed(Actor obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002613")]
	[Cpp2IlInjected.Address(RVA = "0x5F94B0", Offset = "0x5F84B0", VA = "0x1805F94B0", Slot = "4")]
	public bool Active()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002614")]
	[Cpp2IlInjected.Address(RVA = "0x5F9500", Offset = "0x5F8500", VA = "0x1805F9500", Slot = "5")]
	public bool Blocked(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002615")]
	[Cpp2IlInjected.Address(RVA = "0x5F9590", Offset = "0x5F8590", VA = "0x1805F9590", Slot = "6")]
	public bool Trigger(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002616")]
	[Cpp2IlInjected.Address(RVA = "0x5F9620", Offset = "0x5F8620", VA = "0x1805F9620")]
	public void AddToList(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002617")]
	[Cpp2IlInjected.Address(RVA = "0x5F9620", Offset = "0x5F8620", VA = "0x1805F9620", Slot = "7")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002618")]
	[Cpp2IlInjected.Address(RVA = "0x5F9730", Offset = "0x5F8730", VA = "0x1805F9730")]
	public TriggerCheckerListed()
	{
	}
}
