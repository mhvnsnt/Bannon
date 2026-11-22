using Cpp2IlInjected;
using Femur;
using GB.Game.Tool.ActorEvents.Triggers;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x200063C")]
public class TriggerEnterCheckActorChecker : MonoBehaviour, ITriggerBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002090")]
	[SerializeField]
	private bool _needNetBeast;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x4002091")]
	[SerializeField]
	private bool _neededNetBeastNull;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A")]
	[Cpp2IlInjected.Token(Token = "0x4002092")]
	[SerializeField]
	private bool _needAlive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B")]
	[Cpp2IlInjected.Token(Token = "0x4002093")]
	[SerializeField]
	private bool _neededAlive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002094")]
	[SerializeField]
	private bool _needController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002095")]
	[SerializeField]
	private Actor.ControlledTypes _neededController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002096")]
	[SerializeField]
	private bool _needGang;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002097")]
	[SerializeField]
	private int _neededGangID;

	[Cpp2IlInjected.Token(Token = "0x6002619")]
	[Cpp2IlInjected.Address(RVA = "0x5F94B0", Offset = "0x5F84B0", VA = "0x1805F94B0", Slot = "4")]
	public bool Active()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600261A")]
	[Cpp2IlInjected.Address(RVA = "0x5F97E0", Offset = "0x5F87E0", VA = "0x1805F97E0", Slot = "5")]
	public bool Blocked(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600261B")]
	[Cpp2IlInjected.Address(RVA = "0x5F9800", Offset = "0x5F8800", VA = "0x1805F9800", Slot = "6")]
	public bool Trigger(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600261C")]
	[Cpp2IlInjected.Address(RVA = "0x5F9B50", Offset = "0x5F8B50", VA = "0x1805F9B50")]
	public TriggerEnterCheckActorChecker()
	{
	}
}
