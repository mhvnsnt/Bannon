using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x200034A")]
public class ControlHandeler_Computer : ControlHandeler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4001293")]
	public float _punchFollowTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF4")]
	[Cpp2IlInjected.Token(Token = "0x4001294")]
	public float _punchFollowDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4001295")]
	public float _punchreachDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0xFC")]
	[Cpp2IlInjected.Token(Token = "0x4001296")]
	private float _stuckTimer;

	[Cpp2IlInjected.Token(Token = "0x4001297")]
	private const float STUCK_TIMER_MAX = 2f;

	[Cpp2IlInjected.Token(Token = "0x4001298")]
	private const float AGENT_MAX_DIST_FROM_ACTOR = 1f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4001299")]
	private new float fallTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x104")]
	[Cpp2IlInjected.Token(Token = "0x400129A")]
	private float legActionDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x400129B")]
	private float legActionTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x400129C")]
	private Collider leftKickTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x400129D")]
	private Collider rightKickTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x400129E")]
	private float leftKickTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x124")]
	[Cpp2IlInjected.Token(Token = "0x400129F")]
	private float rightKickTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x40012A0")]
	public float _liftTimerModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x12C")]
	[Cpp2IlInjected.Token(Token = "0x40012A1")]
	public float _liftModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x40012A2")]
	public float _windupTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x134")]
	[Cpp2IlInjected.Token(Token = "0x40012A3")]
	public float _punchTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x40012A4")]
	public float _resetPunchTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x13C")]
	[Cpp2IlInjected.Token(Token = "0x40012A5")]
	public float _punchDelayModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x40012A6")]
	private float armActionDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x144")]
	[Cpp2IlInjected.Token(Token = "0x40012A7")]
	private float leftArmActionTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x40012A8")]
	private float rightArmActionTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14C")]
	[Cpp2IlInjected.Token(Token = "0x40012A9")]
	private float leftPunchTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x40012AA")]
	private float rightPunchTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x154")]
	[Cpp2IlInjected.Token(Token = "0x40012AB")]
	private int time;

	[Cpp2IlInjected.Token(Token = "0x6001130")]
	[Cpp2IlInjected.Address(RVA = "0x458630", Offset = "0x457630", VA = "0x180458630", Slot = "13")]
	public override void ClimbCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001131")]
	[Cpp2IlInjected.Address(RVA = "0x458790", Offset = "0x457790", VA = "0x180458790", Slot = "4")]
	public override void DirectionCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001132")]
	[Cpp2IlInjected.Address(RVA = "0x458EC0", Offset = "0x457EC0", VA = "0x180458EC0")]
	private void ClampAgentDistance()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001133")]
	[Cpp2IlInjected.Address(RVA = "0x4591F0", Offset = "0x4581F0", VA = "0x1804591F0")]
	private void UpdateAgentDestination()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001134")]
	[Cpp2IlInjected.Address(RVA = "0x459CB0", Offset = "0x458CB0", VA = "0x180459CB0")]
	private void UpdateAgentDirection()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001135")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "11")]
	public override void DuckCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001136")]
	[Cpp2IlInjected.Address(RVA = "0x45A3E0", Offset = "0x4593E0", VA = "0x18045A3E0", Slot = "6")]
	public override void FallCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001137")]
	[Cpp2IlInjected.Address(RVA = "0x45A580", Offset = "0x459580", VA = "0x18045A580", Slot = "5")]
	public override void GroundCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001138")]
	[Cpp2IlInjected.Address(RVA = "0x45A680", Offset = "0x459680", VA = "0x18045A680", Slot = "10")]
	public override void JumpRunCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001139")]
	[Cpp2IlInjected.Address(RVA = "0x45A710", Offset = "0x459710", VA = "0x18045A710")]
	public void Jump()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600113A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public override void KickStompCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600113B")]
	[Cpp2IlInjected.Address(RVA = "0x45A780", Offset = "0x459780", VA = "0x18045A780", Slot = "12")]
	public override void LiftCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600113C")]
	[Cpp2IlInjected.Address(RVA = "0x45BB30", Offset = "0x45AB30", VA = "0x18045BB30", Slot = "7")]
	public override void PunchGrabCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600113D")]
	[Cpp2IlInjected.Address(RVA = "0x45C0F0", Offset = "0x45B0F0", VA = "0x18045C0F0")]
	private void LeftPunchGrabCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600113E")]
	[Cpp2IlInjected.Address(RVA = "0x45C2D0", Offset = "0x45B2D0", VA = "0x18045C2D0")]
	private void RightPunchGrabCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600113F")]
	[Cpp2IlInjected.Address(RVA = "0x45C4C0", Offset = "0x45B4C0", VA = "0x18045C4C0", Slot = "14")]
	public override void ResetVariables()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001140")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "15")]
	public override void ReviveCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001141")]
	[Cpp2IlInjected.Address(RVA = "0x45C5F0", Offset = "0x45B5F0", VA = "0x18045C5F0", Slot = "9")]
	public override void RunCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001142")]
	[Cpp2IlInjected.Address(RVA = "0x45C670", Offset = "0x45B670", VA = "0x18045C670", Slot = "17")]
	public override void SwimCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001143")]
	[Cpp2IlInjected.Address(RVA = "0x45CDD0", Offset = "0x45BDD0", VA = "0x18045CDD0")]
	public ControlHandeler_Computer()
	{
	}
}
