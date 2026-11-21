using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using GB.Game.Tool.ActorEvents.Triggers;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Game.Tool.ActorEvents;

[Cpp2IlInjected.Token(Token = "0x200064F")]
public class OnActorEventBase : MonoBehaviour, ISerializationCallbackReceiver
{
	[Cpp2IlInjected.Token(Token = "0x2000650")]
	private enum TriggerLimits
	{
		[Cpp2IlInjected.Token(Token = "0x40020F9")]
		None,
		[Cpp2IlInjected.Token(Token = "0x40020FA")]
		OneTime,
		[Cpp2IlInjected.Token(Token = "0x40020FB")]
		OncePerGang,
		[Cpp2IlInjected.Token(Token = "0x40020FC")]
		OncePerBeast,
		[Cpp2IlInjected.Token(Token = "0x40020FD")]
		Mono
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40020EF")]
	[SerializeField]
	private bool _needsEnableState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x40020F0")]
	[SerializeField]
	private bool _neededState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40020F1")]
	[SerializeField]
	private TriggerLimits _triggerLimit;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40020F2")]
	[SerializeField]
	private UnityEvent _event;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40020F3")]
	private ITriggerBase _activeTrigger;

	[NonSerialized]
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40020F4")]
	private IActorOnTriggerEvent[] _beastEvents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40020F5")]
	[SerializeField]
	private List<MonoBehaviour> _beastEventsSerializable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40020F6")]
	[SerializeField]
	private MonoBehaviour _triggerCheckCustomeMono;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40020F7")]
	private ITriggerBase _triggerCheckAddictional;

	[Cpp2IlInjected.Token(Token = "0x170003CC")]
	protected ITriggerBase ActiveTrigger
	{
		[Cpp2IlInjected.Token(Token = "0x6002664")]
		[Cpp2IlInjected.Address(RVA = "0x5FE4A0", Offset = "0x5FD4A0", VA = "0x1805FE4A0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002665")]
	[Cpp2IlInjected.Address(RVA = "0x5FE760", Offset = "0x5FD760", VA = "0x1805FE760")]
	public bool TriggerActive()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002666")]
	[Cpp2IlInjected.Address(RVA = "0x5FE830", Offset = "0x5FD830", VA = "0x1805FE830")]
	public void Trigger(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002667")]
	[Cpp2IlInjected.Address(RVA = "0x5FE9F0", Offset = "0x5FD9F0", VA = "0x1805FE9F0")]
	protected void RunTrigger(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002668")]
	[Cpp2IlInjected.Address(RVA = "0x5FEAB0", Offset = "0x5FDAB0", VA = "0x1805FEAB0", Slot = "4")]
	public void OnBeforeSerialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002669")]
	[Cpp2IlInjected.Address(RVA = "0x5FEDF0", Offset = "0x5FDDF0", VA = "0x1805FEDF0", Slot = "5")]
	public void OnAfterDeserialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600266A")]
	[Cpp2IlInjected.Address(RVA = "0x5FF200", Offset = "0x5FE200", VA = "0x1805FF200")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600266B")]
	[Cpp2IlInjected.Address(RVA = "0x5FF7D0", Offset = "0x5FE7D0", VA = "0x1805FF7D0")]
	public OnActorEventBase()
	{
	}
}
