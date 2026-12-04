using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x2000351")]
public class MovementHandeler
{
	[Cpp2IlInjected.Token(Token = "0x2000352")]
	public enum EmoteType
	{
		[Cpp2IlInjected.Token(Token = "0x4001317")]
		Laugh
	}

	[Cpp2IlInjected.Token(Token = "0x2000353")]
	public enum Side
	{
		[Cpp2IlInjected.Token(Token = "0x4001319")]
		Left,
		[Cpp2IlInjected.Token(Token = "0x400131A")]
		Right
	}

	[Cpp2IlInjected.Token(Token = "0x2000354")]
	public enum Pose
	{
		[Cpp2IlInjected.Token(Token = "0x400131C")]
		Bent,
		[Cpp2IlInjected.Token(Token = "0x400131D")]
		Forward,
		[Cpp2IlInjected.Token(Token = "0x400131E")]
		Straight,
		[Cpp2IlInjected.Token(Token = "0x400131F")]
		Behind
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001310")]
	public Transform localTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001311")]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001312")]
	public float armCheeringForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001313")]
	public bool stateChange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001314")]
	public float emoteTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4001315")]
	public EmoteType emoteType;

	[Cpp2IlInjected.Token(Token = "0x600117F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public virtual void Dead()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001180")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public virtual void Unconscious()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001181")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	public virtual void Stand()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001182")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "7")]
	public virtual void Run()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001183")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public virtual void Jump()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001184")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public virtual void Fall()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001185")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public virtual void Climb()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001186")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "11")]
	public virtual void Swim()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001187")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "12")]
	public virtual void Drive()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001188")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "13")]
	public virtual void Idle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001189")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "14")]
	public virtual void HeadActionReadying()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600118A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "15")]
	public virtual void HeadActionHeadbutting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600118B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "16")]
	public virtual void HeadActionResetting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600118C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "17")]
	public virtual void ArmActionReadying(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600118D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "18")]
	public virtual void ArmActionElbowReadying(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600118E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "19")]
	public virtual void ArmActionPunching(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600118F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "20")]
	public virtual void ArmActionFlailing(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001190")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "21")]
	public virtual void ArmActionElbowing(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001191")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "22")]
	public virtual void ArmActionGrabbing(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001192")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "23")]
	public virtual void ArmActionPunchResetting(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001193")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "24")]
	public virtual void ArmActionElbowResetting(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001194")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "25")]
	public virtual void ArmActionCheering()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001195")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "26")]
	public virtual void Emote()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001196")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "27")]
	public virtual void LegActionReadying(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001197")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "28")]
	public virtual void LegActionKicking(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001198")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "29")]
	public virtual void LegActionResetting(Side side)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001199")]
	[Cpp2IlInjected.Address(RVA = "0x4672B0", Offset = "0x4662B0", VA = "0x1804672B0")]
	public void SetEmote(EmoteType type, float time)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600119A")]
	[Cpp2IlInjected.Address(RVA = "0x4672C0", Offset = "0x4662C0", VA = "0x1804672C0")]
	public void AlignToVector(Rigidbody part, Vector3 alignmentVector, Vector3 targetVector, float stability, float speed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600119B")]
	[Cpp2IlInjected.Address(RVA = "0x4678A0", Offset = "0x4668A0", VA = "0x1804678A0")]
	public MovementHandeler()
	{
	}
}
