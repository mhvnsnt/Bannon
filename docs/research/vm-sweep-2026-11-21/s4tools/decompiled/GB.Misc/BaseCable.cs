using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Misc;

[Cpp2IlInjected.Token(Token = "0x20005A5")]
public class BaseCable : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20005A6")]
	public delegate void BeastAction(Actor beast);

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001D5E")]
	private bool _jointBroken;

	[Cpp2IlInjected.Token(Token = "0x14000069")]
	public event BeastAction OnBreak
	{
		[Cpp2IlInjected.Token(Token = "0x60021C4")]
		[Cpp2IlInjected.Address(RVA = "0x5A78B0", Offset = "0x5A68B0", VA = "0x1805A78B0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60021C5")]
		[Cpp2IlInjected.Address(RVA = "0x5A7940", Offset = "0x5A6940", VA = "0x1805A7940")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60021C6")]
	[Cpp2IlInjected.Address(RVA = "0x497900", Offset = "0x496900", VA = "0x180497900")]
	public bool IsJointBroken()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60021C7")]
	[Cpp2IlInjected.Address(RVA = "0x5A79D0", Offset = "0x5A69D0", VA = "0x1805A79D0")]
	protected void TriggerJointBreakEvent(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021C8")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BaseCable()
	{
	}
}
