using Cpp2IlInjected;
using Femur;
using GB.Game.Tool.ActorEvents;
using GB.Utils;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x2000646")]
public class JumpPad : MonoBehaviour, IActorOnTriggerEvent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40020C5")]
	[EnumUtils.EnumFlags]
	[SerializeField]
	private Actor.ControlledTypes _neededMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40020C6")]
	[SerializeField]
	private bool _immortalEffected;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1D")]
	[Cpp2IlInjected.Token(Token = "0x40020C7")]
	[SerializeField]
	private bool _needsImmortal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1E")]
	[Cpp2IlInjected.Token(Token = "0x40020C8")]
	[SerializeField]
	private bool _invulnerableEffected;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1F")]
	[Cpp2IlInjected.Token(Token = "0x40020C9")]
	[SerializeField]
	private bool _needsInvulnerable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40020CA")]
	[SerializeField]
	private bool _stateEffected;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40020CB")]
	[EnumUtils.EnumFlags]
	[SerializeField]
	private Actor.ActorState _needsState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40020CC")]
	[SerializeField]
	private Transform _landTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40020CD")]
	[SerializeField]
	private Vector2 _force;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40020CE")]
	[SerializeField]
	private ForceMode type;

	[Cpp2IlInjected.Token(Token = "0x6002644")]
	[Cpp2IlInjected.Address(RVA = "0x5FC850", Offset = "0x5FB850", VA = "0x1805FC850")]
	private bool CanUse(Actor actor)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002645")]
	[Cpp2IlInjected.Address(RVA = "0x5FC8E0", Offset = "0x5FB8E0", VA = "0x1805FC8E0", Slot = "4")]
	public void Event(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002646")]
	[Cpp2IlInjected.Address(RVA = "0x5FCC80", Offset = "0x5FBC80", VA = "0x1805FCC80")]
	public JumpPad()
	{
	}
}
