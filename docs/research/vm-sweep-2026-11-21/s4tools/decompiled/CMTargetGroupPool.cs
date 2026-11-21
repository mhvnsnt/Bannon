using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cinemachine;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000D9")]
public class CMTargetGroupPool : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000316")]
	public List<TargetGroupAndTrackingInfo> InactiveTargetGroups;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000317")]
	public List<TargetGroupAndTrackingInfo> ActiveTargetGroups;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000318")]
	public TargetGroupAndTrackingInfo AllLiving;

	[Cpp2IlInjected.Token(Token = "0x4000319")]
	private static CMTargetGroupPool _instance;

	[Cpp2IlInjected.Token(Token = "0x1700005F")]
	public static CMTargetGroupPool Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6000448")]
		[Cpp2IlInjected.Address(RVA = "0x533120", Offset = "0x532120", VA = "0x180533120")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000447")]
	[Cpp2IlInjected.Address(RVA = "0x5330E0", Offset = "0x5320E0", VA = "0x1805330E0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000449")]
	[Cpp2IlInjected.Address(RVA = "0x533280", Offset = "0x532280", VA = "0x180533280")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600044A")]
	[Cpp2IlInjected.Address(RVA = "0x5332D0", Offset = "0x5322D0", VA = "0x1805332D0")]
	private void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600044B")]
	[Cpp2IlInjected.Address(RVA = "0x533510", Offset = "0x532510", VA = "0x180533510")]
	public bool Tracking(Transform trackedObject, [Optional] CinemachineTargetGroup group)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600044C")]
	[Cpp2IlInjected.Address(RVA = "0x5339B0", Offset = "0x5329B0", VA = "0x1805339B0")]
	public int NumOfGroupsTracking(Transform trackedObject, bool includeAllLiving = false)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600044D")]
	[Cpp2IlInjected.Address(RVA = "0x533CE0", Offset = "0x532CE0", VA = "0x180533CE0")]
	private void Add(Transform trackedObject, TargetGroupAndTrackingInfo targetAndTrackingInfo, float weight, float radius, bool markedToRemove)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600044E")]
	[Cpp2IlInjected.Address(RVA = "0x533EE0", Offset = "0x532EE0", VA = "0x180533EE0")]
	public void RemoveFromTargetGroup(Transform trackedObject, TargetGroupAndTrackingInfo targetAndTrackingInfo, bool removeFromAllLiving = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600044F")]
	[Cpp2IlInjected.Address(RVA = "0x534240", Offset = "0x533240", VA = "0x180534240")]
	public void SetupAllLivingGroup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000450")]
	[Cpp2IlInjected.Address(RVA = "0x5343A0", Offset = "0x5333A0", VA = "0x1805343A0")]
	public void SetupTargetGroup(int GangID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000451")]
	[Cpp2IlInjected.Address(RVA = "0x5346F0", Offset = "0x5336F0", VA = "0x1805346F0")]
	public TargetGroupAndTrackingInfo GetTargetGroup(int GangID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000452")]
	[Cpp2IlInjected.Address(RVA = "0x5347C0", Offset = "0x5337C0", VA = "0x1805347C0")]
	public TargetGroupAndTrackingInfo[] GetTargetGroups(Transform target)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000453")]
	[Cpp2IlInjected.Address(RVA = "0x534BC0", Offset = "0x533BC0", VA = "0x180534BC0")]
	public void AddToTargetGroup(Transform trackedObject, TargetGroupAndTrackingInfo targetAndTrackingInfo, bool Human, float weight, float radius, bool addToAllLiving = true, bool MarkedToRemove = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000454")]
	[Cpp2IlInjected.Address(RVA = "0x534E00", Offset = "0x533E00", VA = "0x180534E00")]
	public void ResetAllTargetGroups()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000455")]
	[Cpp2IlInjected.Address(RVA = "0x535240", Offset = "0x534240", VA = "0x180535240")]
	public void DeactivateTargetGroup(CinemachineTargetGroup group)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000456")]
	[Cpp2IlInjected.Address(RVA = "0x535620", Offset = "0x534620", VA = "0x180535620")]
	public void CleanUpTargetGroups(bool clearGangs = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000457")]
	[Cpp2IlInjected.Address(RVA = "0x5359D0", Offset = "0x5349D0", VA = "0x1805359D0")]
	public TargetGroupAndTrackingInfo GetLocalPlayerTargetGroup()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000458")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void TargetGroupDebugInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000459")]
	[Cpp2IlInjected.Address(RVA = "0x535C30", Offset = "0x534C30", VA = "0x180535C30")]
	public CMTargetGroupPool()
	{
	}
}
