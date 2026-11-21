using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x200034B")]
public class ControlHandeler_Human : ControlHandeler
{
	[Cpp2IlInjected.Token(Token = "0x200034C")]
	private enum Arm
	{
		[Cpp2IlInjected.Token(Token = "0x40012D1")]
		Left,
		[Cpp2IlInjected.Token(Token = "0x40012D2")]
		Right
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x40012AC")]
	private IControlHandeler_DriveTarget driveTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x40012AD")]
	private float driveReleaseDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xFC")]
	[Cpp2IlInjected.Token(Token = "0x40012AE")]
	private bool prepForRelease;

	[Cpp2IlInjected.Token(Token = "0x40012AF")]
	private const string BODY_HARMFUL_TAG = "Body (Harmful)";

	[Cpp2IlInjected.Token(Token = "0x40012B0")]
	private const string BODY_HIGH_PRIORITY = "Body (High Priority)";

	[Cpp2IlInjected.Token(Token = "0x40012B1")]
	private const string VOICEBOX_NAME = "helper_voiceBox";

	[Cpp2IlInjected.Token(Token = "0x40012B2")]
	private const string UNTAGGED_TAG = "Untagged";

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x40012B3")]
	private float duckTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x104")]
	[Cpp2IlInjected.Token(Token = "0x40012B4")]
	private float headbuttDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x40012B5")]
	private bool validInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x40012B6")]
	private Transform[] _cachedHeadSubObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x40012B7")]
	private Transform[] _cachedVoiceBoxHeadSubObjects;

	[Cpp2IlInjected.Token(Token = "0x40012B8")]
	private const float SIT_DELAY = 0.5f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x40012B9")]
	private float idleTimeMod;

	[Cpp2IlInjected.FieldOffset(Offset = "0x124")]
	[Cpp2IlInjected.Token(Token = "0x40012BA")]
	private float sitDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x40012BB")]
	private float legActionDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x12C")]
	[Cpp2IlInjected.Token(Token = "0x40012BC")]
	private float legActionTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x40012BD")]
	private Collider leftKickTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x40012BE")]
	private Collider rightKickTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x40012BF")]
	private float leftKickTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x144")]
	[Cpp2IlInjected.Token(Token = "0x40012C0")]
	private float rightKickTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x40012C1")]
	private float armActionDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14C")]
	[Cpp2IlInjected.Token(Token = "0x40012C2")]
	private float actionDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x40012C3")]
	private float armActionTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x154")]
	[Cpp2IlInjected.Token(Token = "0x40012C4")]
	private float leftArmActionTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x40012C5")]
	private float rightArmActionTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x15C")]
	[Cpp2IlInjected.Token(Token = "0x40012C6")]
	private bool grab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x15D")]
	[Cpp2IlInjected.Token(Token = "0x40012C7")]
	private bool punch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x40012C8")]
	private ConfigurableJoint grabJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
	[Cpp2IlInjected.Token(Token = "0x40012C9")]
	private Rigidbody grabRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
	[Cpp2IlInjected.Token(Token = "0x40012CA")]
	private Transform grabTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x178")]
	[Cpp2IlInjected.Token(Token = "0x40012CB")]
	private MovementHandeler.Side side;

	[Cpp2IlInjected.FieldOffset(Offset = "0x17C")]
	[Cpp2IlInjected.Token(Token = "0x40012CC")]
	private float punchTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x180")]
	[Cpp2IlInjected.Token(Token = "0x40012CD")]
	private float leftPunchTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x184")]
	[Cpp2IlInjected.Token(Token = "0x40012CE")]
	private float rightPunchTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x188")]
	[Cpp2IlInjected.Token(Token = "0x40012CF")]
	private int time;

	[Cpp2IlInjected.Token(Token = "0x1700016C")]
	private Transform[] CachedHeadSubObjects
	{
		[Cpp2IlInjected.Token(Token = "0x6001148")]
		[Cpp2IlInjected.Address(RVA = "0x45DFE0", Offset = "0x45CFE0", VA = "0x18045DFE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700016D")]
	private Transform[] CachedVoiceBoxHeadSubObjects
	{
		[Cpp2IlInjected.Token(Token = "0x6001149")]
		[Cpp2IlInjected.Address(RVA = "0x45E240", Offset = "0x45D240", VA = "0x18045E240")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001144")]
	[Cpp2IlInjected.Address(RVA = "0x45CE90", Offset = "0x45BE90", VA = "0x18045CE90", Slot = "13")]
	public override void ClimbCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001145")]
	[Cpp2IlInjected.Address(RVA = "0x45D150", Offset = "0x45C150", VA = "0x18045D150", Slot = "4")]
	public override void DirectionCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001146")]
	[Cpp2IlInjected.Address(RVA = "0x45DE10", Offset = "0x45CE10", VA = "0x18045DE10", Slot = "18")]
	public override void DriveCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001147")]
	[Cpp2IlInjected.Address(RVA = "0x45DF90", Offset = "0x45CF90", VA = "0x18045DF90", Slot = "20")]
	public override void SetDriveTarget(IControlHandeler_DriveTarget target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600114A")]
	[Cpp2IlInjected.Address(RVA = "0x45E500", Offset = "0x45D500", VA = "0x18045E500", Slot = "11")]
	public override void DuckCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600114B")]
	[Cpp2IlInjected.Address(RVA = "0x45EBE0", Offset = "0x45DBE0", VA = "0x18045EBE0", Slot = "6")]
	public override void FallCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600114C")]
	[Cpp2IlInjected.Address(RVA = "0x45ECF0", Offset = "0x45DCF0", VA = "0x18045ECF0", Slot = "5")]
	public override void GroundCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600114D")]
	[Cpp2IlInjected.Address(RVA = "0x45EE70", Offset = "0x45DE70", VA = "0x18045EE70", Slot = "16")]
	public override void IdleCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600114E")]
	[Cpp2IlInjected.Address(RVA = "0x45F3A0", Offset = "0x45E3A0", VA = "0x18045F3A0", Slot = "19")]
	public override void IdleCheckClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600114F")]
	[Cpp2IlInjected.Address(RVA = "0x45F4C0", Offset = "0x45E4C0", VA = "0x18045F4C0", Slot = "10")]
	public override void JumpRunCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001150")]
	[Cpp2IlInjected.Address(RVA = "0x45FE30", Offset = "0x45EE30", VA = "0x18045FE30", Slot = "8")]
	public override void KickStompCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001151")]
	[Cpp2IlInjected.Address(RVA = "0x460C50", Offset = "0x45FC50", VA = "0x180460C50", Slot = "12")]
	public override void LiftCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001152")]
	[Cpp2IlInjected.Address(RVA = "0x4610C0", Offset = "0x4600C0", VA = "0x1804610C0", Slot = "7")]
	public override void PunchGrabCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001153")]
	[Cpp2IlInjected.Address(RVA = "0x461220", Offset = "0x460220", VA = "0x180461220")]
	private void PunchGrab(Arm arm)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001154")]
	[Cpp2IlInjected.Address(RVA = "0x462270", Offset = "0x461270", VA = "0x180462270")]
	private bool IsThisArmHeldDown(Arm arm)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001155")]
	[Cpp2IlInjected.Address(RVA = "0x4622D0", Offset = "0x4612D0", VA = "0x1804622D0")]
	private bool IsThisArmJustUp(Arm arm)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001156")]
	[Cpp2IlInjected.Address(RVA = "0x462330", Offset = "0x461330", VA = "0x180462330")]
	private bool IsThisArmJustDown(Arm arm)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001157")]
	[Cpp2IlInjected.Address(RVA = "0x462390", Offset = "0x461390", VA = "0x180462390", Slot = "14")]
	public override void ResetVariables()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001158")]
	[Cpp2IlInjected.Address(RVA = "0x4624C0", Offset = "0x4614C0", VA = "0x1804624C0", Slot = "15")]
	public override void ReviveCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001159")]
	[Cpp2IlInjected.Address(RVA = "0x462770", Offset = "0x461770", VA = "0x180462770", Slot = "9")]
	public override void RunCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600115A")]
	[Cpp2IlInjected.Address(RVA = "0x462800", Offset = "0x461800", VA = "0x180462800", Slot = "17")]
	public override void SwimCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600115B")]
	[Cpp2IlInjected.Address(RVA = "0x462F60", Offset = "0x461F60", VA = "0x180462F60")]
	public ControlHandeler_Human()
	{
	}
}
