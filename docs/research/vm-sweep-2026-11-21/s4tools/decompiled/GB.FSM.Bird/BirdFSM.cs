using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Game.Critters;
using UnityEngine;

namespace GB.FSM.Bird;

[Cpp2IlInjected.Token(Token = "0x2000525")]
[RequireComponent(typeof(BirdActor))]
public class BirdFSM : StateMachine
{
	[Cpp2IlInjected.Token(Token = "0x2000526")]
	public delegate void StateChange(int stateID);

	[Cpp2IlInjected.Token(Token = "0x2000527")]
	public enum BirdStateID
	{
		[Cpp2IlInjected.Token(Token = "0x4001A7B")]
		Sleeping,
		[Cpp2IlInjected.Token(Token = "0x4001A7C")]
		Perch,
		[Cpp2IlInjected.Token(Token = "0x4001A7D")]
		Idle,
		[Cpp2IlInjected.Token(Token = "0x4001A7E")]
		Wandering,
		[Cpp2IlInjected.Token(Token = "0x4001A7F")]
		AttackEnvironment,
		[Cpp2IlInjected.Token(Token = "0x4001A80")]
		AttackActor,
		[Cpp2IlInjected.Token(Token = "0x4001A81")]
		DropOnActor,
		[Cpp2IlInjected.Token(Token = "0x4001A82")]
		CarryEnvironemnt,
		[Cpp2IlInjected.Token(Token = "0x4001A83")]
		CarryActor,
		[Cpp2IlInjected.Token(Token = "0x4001A84")]
		Unconscious
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001A6B")]
	private BirdStateID currentStateId;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001A6D")]
	[HideInInspector]
	public BirdActor birdActor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001A6E")]
	[HideInInspector]
	public float maxTimeInState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001A6F")]
	[HideInInspector]
	public float currTimeInState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001A70")]
	[HideInInspector]
	public SleepState sleepState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001A71")]
	[HideInInspector]
	public IdleState idleState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001A72")]
	[HideInInspector]
	public PerchState perchState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001A73")]
	[HideInInspector]
	public WanderingState wanderingState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001A74")]
	[HideInInspector]
	public AttackingEnvironmentState attackingEnvironmentState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001A75")]
	[HideInInspector]
	public AttackingActorState attackingActorState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001A76")]
	[HideInInspector]
	public CarryEnvironmentState carryEnvironmentState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001A77")]
	[HideInInspector]
	public CarryActorState carryActorState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001A78")]
	[HideInInspector]
	public DropOnActorState dropOnActorState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001A79")]
	[HideInInspector]
	public UnconciousState unconciousState;

	[Cpp2IlInjected.Token(Token = "0x14000048")]
	public event StateChange onStateChange
	{
		[Cpp2IlInjected.Token(Token = "0x6001D5A")]
		[Cpp2IlInjected.Address(RVA = "0x52EFE0", Offset = "0x52DFE0", VA = "0x18052EFE0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001D5B")]
		[Cpp2IlInjected.Address(RVA = "0x52F070", Offset = "0x52E070", VA = "0x18052F070")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001D5C")]
	[Cpp2IlInjected.Address(RVA = "0x52F100", Offset = "0x52E100", VA = "0x18052F100")]
	public void SetStateID(BirdStateID newID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D5D")]
	[Cpp2IlInjected.Address(RVA = "0x52F110", Offset = "0x52E110", VA = "0x18052F110")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D5E")]
	[Cpp2IlInjected.Address(RVA = "0x52F570", Offset = "0x52E570", VA = "0x18052F570", Slot = "4")]
	public override void ChangeState(BaseState newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D5F")]
	[Cpp2IlInjected.Address(RVA = "0x4B0040", Offset = "0x4AF040", VA = "0x1804B0040", Slot = "5")]
	protected override BaseState GetInitialState()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001D60")]
	[Cpp2IlInjected.Address(RVA = "0x529950", Offset = "0x528950", VA = "0x180529950")]
	public BirdStateID GetCurrentStateID()
	{
		return default(BirdStateID);
	}

	[Cpp2IlInjected.Token(Token = "0x6001D61")]
	[Cpp2IlInjected.Address(RVA = "0x52F5B0", Offset = "0x52E5B0", VA = "0x18052F5B0")]
	public void SetStateByID(int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D62")]
	[Cpp2IlInjected.Address(RVA = "0x52F5C0", Offset = "0x52E5C0", VA = "0x18052F5C0")]
	public void SetStateByID(BirdStateID id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D63")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BirdFSM()
	{
	}
}
