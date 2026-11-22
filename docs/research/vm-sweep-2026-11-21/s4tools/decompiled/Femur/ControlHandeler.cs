using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x2000348")]
public class ControlHandeler
{
	[Cpp2IlInjected.Token(Token = "0x2000349")]
	public enum AgentAreaMask
	{
		[Cpp2IlInjected.Token(Token = "0x4001291")]
		jump = 2,
		[Cpp2IlInjected.Token(Token = "0x4001292")]
		Climb = 4
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400125A")]
	public Transform localTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400125B")]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400125C")]
	public Vector3 direction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x400125D")]
	public Vector3 rawDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400125E")]
	public bool onGround;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400125F")]
	public float offGroundDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001260")]
	public float groundCheckDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001261")]
	public bool onMovingPlatform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001262")]
	public Transform currentMovingPlatform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001263")]
	public bool leftCanClimb;

	[Cpp2IlInjected.FieldOffset(Offset = "0x51")]
	[Cpp2IlInjected.Token(Token = "0x4001264")]
	public bool rightCanClimb;

	[Cpp2IlInjected.FieldOffset(Offset = "0x52")]
	[Cpp2IlInjected.Token(Token = "0x4001265")]
	public bool inWater;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4001266")]
	public float swimCheckDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001267")]
	public Vector3 velocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4001268")]
	public float smoothTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001269")]
	public Vector3 lookDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x400126A")]
	public Vector3 drivingLookDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400126B")]
	public Vector3 moveDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x400126C")]
	public Vector3 lockedDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x400126D")]
	public bool leftArmOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x99")]
	[Cpp2IlInjected.Token(Token = "0x400126E")]
	public bool rightArmOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9A")]
	[Cpp2IlInjected.Token(Token = "0x400126F")]
	public bool leftLegOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9B")]
	[Cpp2IlInjected.Token(Token = "0x4001270")]
	public bool rightLegOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x4001271")]
	public float jumpDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001272")]
	public bool leftGrab;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA1")]
	[Cpp2IlInjected.Token(Token = "0x4001273")]
	public bool rightGrab;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA2")]
	[Cpp2IlInjected.Token(Token = "0x4001274")]
	public bool leftPunch;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA3")]
	[Cpp2IlInjected.Token(Token = "0x4001275")]
	public bool rightPunch;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA4")]
	[Cpp2IlInjected.Token(Token = "0x4001276")]
	public bool lift;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA5")]
	[Cpp2IlInjected.Token(Token = "0x4001277")]
	public bool liftSelf;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA6")]
	[Cpp2IlInjected.Token(Token = "0x4001278")]
	public bool jump;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA7")]
	[Cpp2IlInjected.Token(Token = "0x4001279")]
	public bool grabJump;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x400127A")]
	public float grabJumpCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAC")]
	[Cpp2IlInjected.Token(Token = "0x400127B")]
	public bool duck;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAD")]
	[Cpp2IlInjected.Token(Token = "0x400127C")]
	public bool leftKick;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAE")]
	[Cpp2IlInjected.Token(Token = "0x400127D")]
	public bool rightKick;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAF")]
	[Cpp2IlInjected.Token(Token = "0x400127E")]
	public bool kickDuck;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x400127F")]
	public bool backFlip;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x4001280")]
	public float grabDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001281")]
	public float reviveDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x4001282")]
	public float idleTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001283")]
	public float liftTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC4")]
	[Cpp2IlInjected.Token(Token = "0x4001284")]
	public bool run;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4001285")]
	public float runTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xCC")]
	[Cpp2IlInjected.Token(Token = "0x4001286")]
	public float jumpTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4001287")]
	public float fallTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4001288")]
	public Vector3 slideDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4001289")]
	public bool canDive;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE1")]
	[Cpp2IlInjected.Token(Token = "0x400128A")]
	public bool headbutt;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x400128B")]
	public float headbuttTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x400128C")]
	public bool ForceUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE9")]
	[Cpp2IlInjected.Token(Token = "0x400128D")]
	public bool dropkickFix;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEA")]
	[Cpp2IlInjected.Token(Token = "0x400128E")]
	public bool burning;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEB")]
	[Cpp2IlInjected.Token(Token = "0x400128F")]
	public bool driving;

	[Cpp2IlInjected.Token(Token = "0x6001118")]
	[Cpp2IlInjected.Address(RVA = "0x457D20", Offset = "0x456D20", VA = "0x180457D20")]
	protected float GetAnalogInput(string key)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6001119")]
	[Cpp2IlInjected.Address(RVA = "0x457E60", Offset = "0x456E60", VA = "0x180457E60")]
	protected bool GetDigitalInput(string key)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600111A")]
	[Cpp2IlInjected.Address(RVA = "0x457FE0", Offset = "0x456FE0", VA = "0x180457FE0")]
	protected bool GetDigitalInputJustDown(string key)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600111B")]
	[Cpp2IlInjected.Address(RVA = "0x458160", Offset = "0x457160", VA = "0x180458160")]
	protected bool GetDigitalInputJustUp(string key)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600111C")]
	[Cpp2IlInjected.Address(RVA = "0x4582E0", Offset = "0x4572E0", VA = "0x1804582E0")]
	public void GetInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600111D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public virtual void DirectionCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600111E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public virtual void GroundCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600111F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	public virtual void FallCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001120")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "7")]
	public virtual void PunchGrabCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001121")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public virtual void KickStompCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001122")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public virtual void RunCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001123")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public virtual void JumpRunCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001124")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "11")]
	public virtual void DuckCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001125")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "12")]
	public virtual void LiftCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001126")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "13")]
	public virtual void ClimbCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001127")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "14")]
	public virtual void ResetVariables()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001128")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "15")]
	public virtual void ReviveCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001129")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "16")]
	public virtual void IdleCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600112A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "17")]
	public virtual void SwimCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600112B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "18")]
	public virtual void DriveCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600112C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "19")]
	public virtual void IdleCheckClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600112D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "20")]
	public virtual void SetDriveTarget(IControlHandeler_DriveTarget target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600112E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void InputSpamCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600112F")]
	[Cpp2IlInjected.Address(RVA = "0x457CB0", Offset = "0x456CB0", VA = "0x180457CB0")]
	public ControlHandeler()
	{
	}
}
