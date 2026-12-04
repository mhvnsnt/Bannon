using System;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Achievements;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20007EB")]
public class CompositeBreak
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002851")]
	[SerializeField]
	[Tooltip("Break objects referenced by this composite break group")]
	private JointBreakDetect[] ReferencedBreakDectections;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002852")]
	[Tooltip("Number of referenced objects that must break for this group to be considered satisfied")]
	[SerializeField]
	private int BreaksRequired;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002853")]
	private bool triggeredAlready;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002854")]
	private int numBreaksOccured;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002855")]
	private AchievementBreakDetector parentDetector;

	[Cpp2IlInjected.Token(Token = "0x60030B7")]
	[Cpp2IlInjected.Address(RVA = "0x6DF620", Offset = "0x6DE620", VA = "0x1806DF620")]
	public void Initialise(AchievementBreakDetector detector)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030B8")]
	[Cpp2IlInjected.Address(RVA = "0x6DF940", Offset = "0x6DE940", VA = "0x1806DF940")]
	public void AlertJointBroke(JointBreakDetect joint, Actor breakingBeast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030B9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public CompositeBreak()
	{
	}
}
