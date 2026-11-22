using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x2000355")]
public class MovementHandeler_HumanoidMediumEctomorph : MovementHandeler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001320")]
	public float airSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001321")]
	public float _cycleModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001322")]
	public float cycleTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001323")]
	public float cycleSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001324")]
	public Pose leftLegPose;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001325")]
	public Pose rightLegPose;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001326")]
	public Pose leftArmPose;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4001327")]
	public Pose rightArmPose;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001328")]
	public float runForce;

	[Cpp2IlInjected.Token(Token = "0x4001329")]
	private static Vector3 runVectorForce10;

	[Cpp2IlInjected.Token(Token = "0x400132A")]
	private static Vector3 runVectorForce5;

	[Cpp2IlInjected.Token(Token = "0x400132B")]
	private static Vector3 runVectorForce2;

	[Cpp2IlInjected.Token(Token = "0x400132C")]
	private static Vector3 counterForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x400132D")]
	public float swimCycleTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400132E")]
	public float swimCycleSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x400132F")]
	public Pose swimLeftLegPose;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001330")]
	public Pose swimRightLegPose;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4001331")]
	public Pose swimLeftArmPose;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001332")]
	public Pose swimRightArmPose;

	[Cpp2IlInjected.Token(Token = "0x600119C")]
	[Cpp2IlInjected.Address(RVA = "0x439F80", Offset = "0x438F80", VA = "0x180439F80", Slot = "14")]
	public override void HeadActionReadying()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600119D")]
	[Cpp2IlInjected.Address(RVA = "0x43ABC0", Offset = "0x439BC0", VA = "0x18043ABC0", Slot = "15")]
	public override void HeadActionHeadbutting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600119E")]
	[Cpp2IlInjected.Address(RVA = "0x43B790", Offset = "0x43A790", VA = "0x18043B790", Slot = "16")]
	public override void HeadActionResetting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600119F")]
	[Cpp2IlInjected.Address(RVA = "0x43B7D0", Offset = "0x43A7D0", VA = "0x18043B7D0", Slot = "17")]
	public override void ArmActionReadying(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011A0")]
	[Cpp2IlInjected.Address(RVA = "0x43BB10", Offset = "0x43AB10", VA = "0x18043BB10", Slot = "19")]
	public override void ArmActionPunching(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011A1")]
	[Cpp2IlInjected.Address(RVA = "0x43C8D0", Offset = "0x43B8D0", VA = "0x18043C8D0", Slot = "21")]
	public override void ArmActionElbowing(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011A2")]
	[Cpp2IlInjected.Address(RVA = "0x43D540", Offset = "0x43C540", VA = "0x18043D540", Slot = "22")]
	public override void ArmActionGrabbing(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011A3")]
	[Cpp2IlInjected.Address(RVA = "0x43EE80", Offset = "0x43DE80", VA = "0x18043EE80", Slot = "23")]
	public override void ArmActionPunchResetting(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011A4")]
	[Cpp2IlInjected.Address(RVA = "0x43F5B0", Offset = "0x43E5B0", VA = "0x18043F5B0", Slot = "24")]
	public override void ArmActionElbowResetting(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011A5")]
	[Cpp2IlInjected.Address(RVA = "0x43FAA0", Offset = "0x43EAA0", VA = "0x18043FAA0", Slot = "25")]
	public override void ArmActionCheering()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011A6")]
	[Cpp2IlInjected.Address(RVA = "0x4401A0", Offset = "0x43F1A0", VA = "0x1804401A0", Slot = "10")]
	public override void Climb()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011A7")]
	[Cpp2IlInjected.Address(RVA = "0x441E10", Offset = "0x440E10", VA = "0x180441E10", Slot = "4")]
	public override void Dead()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011A8")]
	[Cpp2IlInjected.Address(RVA = "0x442020", Offset = "0x441020", VA = "0x180442020", Slot = "12")]
	public override void Drive()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011A9")]
	[Cpp2IlInjected.Address(RVA = "0x442D60", Offset = "0x441D60", VA = "0x180442D60", Slot = "26")]
	public override void Emote()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011AA")]
	[Cpp2IlInjected.Address(RVA = "0x443150", Offset = "0x442150", VA = "0x180443150", Slot = "9")]
	public override void Fall()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011AB")]
	[Cpp2IlInjected.Address(RVA = "0x443F40", Offset = "0x442F40", VA = "0x180443F40", Slot = "13")]
	public override void Idle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011AC")]
	[Cpp2IlInjected.Address(RVA = "0x4451E0", Offset = "0x4441E0", VA = "0x1804451E0", Slot = "8")]
	public override void Jump()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011AD")]
	[Cpp2IlInjected.Address(RVA = "0x449D90", Offset = "0x448D90", VA = "0x180449D90", Slot = "27")]
	public override void LegActionReadying(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011AE")]
	[Cpp2IlInjected.Address(RVA = "0x44A020", Offset = "0x449020", VA = "0x18044A020", Slot = "28")]
	public override void LegActionKicking(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011AF")]
	[Cpp2IlInjected.Address(RVA = "0x44B640", Offset = "0x44A640", VA = "0x18044B640", Slot = "29")]
	public override void LegActionResetting(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011B0")]
	[Cpp2IlInjected.Address(RVA = "0x44B720", Offset = "0x44A720", VA = "0x18044B720", Slot = "7")]
	public override void Run()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011B1")]
	[Cpp2IlInjected.Address(RVA = "0x44B9D0", Offset = "0x44A9D0", VA = "0x18044B9D0")]
	private void RunCycleUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011B2")]
	[Cpp2IlInjected.Address(RVA = "0x44BAA0", Offset = "0x44AAA0", VA = "0x18044BAA0")]
	private void RunCyclePoseBody()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011B3")]
	[Cpp2IlInjected.Address(RVA = "0x44F120", Offset = "0x44E120", VA = "0x18044F120")]
	private void RunCyclePoseArm(Side side, Pose pose)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011B4")]
	[Cpp2IlInjected.Address(RVA = "0x450770", Offset = "0x44F770", VA = "0x180450770")]
	private void RunCyclePoseLeg(Side side, Pose pose)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011B5")]
	[Cpp2IlInjected.Address(RVA = "0x452550", Offset = "0x451550", VA = "0x180452550")]
	private void RunCycleRotateBall()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011B6")]
	[Cpp2IlInjected.Address(RVA = "0x452F30", Offset = "0x451F30", VA = "0x180452F30", Slot = "6")]
	public override void Stand()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011B7")]
	[Cpp2IlInjected.Address(RVA = "0x4545F0", Offset = "0x4535F0", VA = "0x1804545F0", Slot = "11")]
	public override void Swim()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011B8")]
	[Cpp2IlInjected.Address(RVA = "0x454810", Offset = "0x453810", VA = "0x180454810")]
	private void SwimCycleUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011B9")]
	[Cpp2IlInjected.Address(RVA = "0x4548D0", Offset = "0x4538D0", VA = "0x1804548D0")]
	private void SwimCyclePoseBody()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011BA")]
	[Cpp2IlInjected.Address(RVA = "0x455510", Offset = "0x454510", VA = "0x180455510")]
	private void SwimCyclePoseArm(Side side, Pose pose)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011BB")]
	[Cpp2IlInjected.Address(RVA = "0x456020", Offset = "0x455020", VA = "0x180456020")]
	private void SwimCyclePoseLeg(Side side, Pose pose)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011BC")]
	[Cpp2IlInjected.Address(RVA = "0x4563D0", Offset = "0x4553D0", VA = "0x1804563D0", Slot = "5")]
	public override void Unconscious()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011BD")]
	[Cpp2IlInjected.Address(RVA = "0x4567E0", Offset = "0x4557E0", VA = "0x1804567E0")]
	public MovementHandeler_HumanoidMediumEctomorph()
	{
	}
}
