using System.Collections.Generic;
using Cinemachine;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000DD")]
public class TargetGroupAndTrackingInfo
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4000332")]
	public CinemachineTargetGroup group;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000333")]
	public CMTrackingInfo trackingInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000334")]
	private HashSet<Transform> markedToRemove;

	[Cpp2IlInjected.Token(Token = "0x6000465")]
	[Cpp2IlInjected.Address(RVA = "0x537810", Offset = "0x536810", VA = "0x180537810")]
	public bool IsMarkedToRemove(int targetIndex)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000466")]
	[Cpp2IlInjected.Address(RVA = "0x5378A0", Offset = "0x5368A0", VA = "0x1805378A0")]
	public bool IsMarkedToRemove(Transform target)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000467")]
	[Cpp2IlInjected.Address(RVA = "0x537900", Offset = "0x536900", VA = "0x180537900")]
	public void MarkToRemove(int targetIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000468")]
	[Cpp2IlInjected.Address(RVA = "0x5379A0", Offset = "0x5369A0", VA = "0x1805379A0")]
	public void RemoveMarkedToRemove(Transform target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000469")]
	[Cpp2IlInjected.Address(RVA = "0x537A00", Offset = "0x536A00", VA = "0x180537A00")]
	public void SetMarkedToRemove(int targetIndex, bool markToRemove)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600046A")]
	[Cpp2IlInjected.Address(RVA = "0x537B00", Offset = "0x536B00", VA = "0x180537B00")]
	public TargetGroupAndTrackingInfo()
	{
	}
}
