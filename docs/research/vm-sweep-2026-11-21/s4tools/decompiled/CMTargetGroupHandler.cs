using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cinemachine;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Objects;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000CF")]
public class CMTargetGroupHandler : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20000D0")]
	private struct GroupTargetWeight
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40002F7")]
		public Transform t;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40002F8")]
		public CinemachineTargetGroup g;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40002F9")]
		public int idx;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x40002FA")]
		public float curWeight;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40002FB")]
		public float goalWeight;
	}

	[Cpp2IlInjected.Token(Token = "0x20000D1")]
	public delegate void CamTargetsChangedDel();

	[Cpp2IlInjected.Token(Token = "0x20000D2")]
	public delegate void SpectatingTargetDel(CinemachineTargetGroup.Target t);

	[Cpp2IlInjected.Token(Token = "0x20000D3")]
	[CompilerGenerated]
	private sealed class _003CRemoveFromGroup_003Ed__33 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40002FC")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40002FD")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40002FE")]
		public TargetGroupAndTrackingInfo targetAndTracking;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40002FF")]
		public CMTargetGroupHandler _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4000300")]
		public CMTrackedObject trackedObject;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4000301")]
		private bool _003CisLocalGroup_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x39")]
		[Cpp2IlInjected.Token(Token = "0x4000302")]
		private bool _003CisLocalGangMember_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4000303")]
		private CinemachineTargetGroup _003Cgroup_003E5__4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x4000304")]
		private bool _003CSwapToSpectator_003E5__5;

		[Cpp2IlInjected.FieldOffset(Offset = "0x49")]
		[Cpp2IlInjected.Token(Token = "0x4000305")]
		private bool _003Cweight_003E5__6;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4A")]
		[Cpp2IlInjected.Token(Token = "0x4000306")]
		private bool _003Cradius_003E5__7;

		[Cpp2IlInjected.Token(Token = "0x1700005B")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000437")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700005C")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000439")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000434")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CRemoveFromGroup_003Ed__33(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000435")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000436")]
		[Cpp2IlInjected.Address(RVA = "0x5312C0", Offset = "0x5302C0", VA = "0x1805312C0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000438")]
		[Cpp2IlInjected.Address(RVA = "0x5325E0", Offset = "0x5315E0", VA = "0x1805325E0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20000D7")]
	[CompilerGenerated]
	private sealed class _003CGroupTargetWeightRoutine_003Ed__53 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400030D")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400030E")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400030F")]
		public CMTargetGroupHandler _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700005D")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000443")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700005E")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000445")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000440")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CGroupTargetWeightRoutine_003Ed__53(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000441")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000442")]
		[Cpp2IlInjected.Address(RVA = "0x532C60", Offset = "0x531C60", VA = "0x180532C60", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000444")]
		[Cpp2IlInjected.Address(RVA = "0x533060", Offset = "0x532060", VA = "0x180533060", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40002E0")]
	public CMTargetGroupPool TargetGroupPool;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40002E1")]
	private List<CMTrackedObject> trackedObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40002E2")]
	private List<CMVcamTargeter> vCams;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40002E3")]
	public int ItemsBeingTracked;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40002E4")]
	public float remoteActorDistanceThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40002E5")]
	public float remoteActorDistanceMaxThreshold;

	[Cpp2IlInjected.Token(Token = "0x40002E6")]
	public static float _HumanTrackingWeight;

	[Cpp2IlInjected.Token(Token = "0x40002E7")]
	public static float _HumanTrackingRadius;

	[Cpp2IlInjected.Token(Token = "0x40002E8")]
	public static float _AITrackingWeight;

	[Cpp2IlInjected.Token(Token = "0x40002E9")]
	public static float _AITrackingRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40002EA")]
	public float WeightLerpSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40002EB")]
	public float RadiusLerpSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40002EC")]
	private bool RoundSetupComplete;

	[Cpp2IlInjected.FieldOffset(Offset = "0x45")]
	[Cpp2IlInjected.Token(Token = "0x40002ED")]
	private bool Spectating;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40002EE")]
	private CinemachineTargetGroup.Target _SpectatingTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40002EF")]
	public bool TrackAI;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x40002F0")]
	public float DeadBeastRemovalDelay;

	[Cpp2IlInjected.Token(Token = "0x40002F1")]
	private static CMTargetGroupHandler _instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40002F2")]
	public float newTargetInterpolateTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40002F3")]
	private Coroutine groupTargetWeightRoutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40002F4")]
	private List<GroupTargetWeight> newlyAddedTargets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40002F5")]
	public CamTargetsChangedDel OnTrackingTargetChanged;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40002F6")]
	public SpectatingTargetDel OnLocalGroupDead;

	[Cpp2IlInjected.Token(Token = "0x17000058")]
	public List<CMTrackedObject> TrackedObjects
	{
		[Cpp2IlInjected.Token(Token = "0x6000405")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000059")]
	public List<CMVcamTargeter> VirtualCameras
	{
		[Cpp2IlInjected.Token(Token = "0x6000406")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700005A")]
	public static CMTargetGroupHandler Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6000408")]
		[Cpp2IlInjected.Address(RVA = "0x3F9500", Offset = "0x3F8500", VA = "0x1803F9500")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000407")]
	[Cpp2IlInjected.Address(RVA = "0x3F9450", Offset = "0x3F8450", VA = "0x1803F9450")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000409")]
	[Cpp2IlInjected.Address(RVA = "0x3F9680", Offset = "0x3F8680", VA = "0x1803F9680")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600040A")]
	[Cpp2IlInjected.Address(RVA = "0x3F96E0", Offset = "0x3F86E0", VA = "0x1803F96E0")]
	private void OnGameSetup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600040B")]
	[Cpp2IlInjected.Address(RVA = "0x3F9710", Offset = "0x3F8710", VA = "0x1803F9710")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600040C")]
	[Cpp2IlInjected.Address(RVA = "0x3F98E0", Offset = "0x3F88E0", VA = "0x1803F98E0")]
	private void RegisterForNetworkManagerEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600040D")]
	[Cpp2IlInjected.Address(RVA = "0x3F9A10", Offset = "0x3F8A10", VA = "0x1803F9A10")]
	public void AddTrackedObject(CMTrackedObject obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600040E")]
	[Cpp2IlInjected.Address(RVA = "0x3F9AB0", Offset = "0x3F8AB0", VA = "0x1803F9AB0")]
	public void RemoveTrackedObject(CMTrackedObject obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600040F")]
	[Cpp2IlInjected.Address(RVA = "0x3F9B50", Offset = "0x3F8B50", VA = "0x1803F9B50")]
	public void AddVcam(CMVcamTargeter cam)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000410")]
	[Cpp2IlInjected.Address(RVA = "0x3F9BF0", Offset = "0x3F8BF0", VA = "0x1803F9BF0")]
	public void RemoveVcam(CMVcamTargeter cam)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000411")]
	[Cpp2IlInjected.Address(RVA = "0x3F9C90", Offset = "0x3F8C90", VA = "0x1803F9C90")]
	[IteratorStateMachine(typeof(_003CRemoveFromGroup_003Ed__33))]
	private IEnumerator RemoveFromGroup(CMTrackedObject trackedObject, TargetGroupAndTrackingInfo targetAndTracking)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000412")]
	[Cpp2IlInjected.Address(RVA = "0x3F9D00", Offset = "0x3F8D00", VA = "0x1803F9D00")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000413")]
	[Cpp2IlInjected.Address(RVA = "0x3F9DA0", Offset = "0x3F8DA0", VA = "0x1803F9DA0")]
	private void OnGameEnded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000414")]
	[Cpp2IlInjected.Address(RVA = "0x3F9DB0", Offset = "0x3F8DB0", VA = "0x1803F9DB0")]
	private void OnPreLevelLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000415")]
	[Cpp2IlInjected.Address(RVA = "0x3F9ED0", Offset = "0x3F8ED0", VA = "0x1803F9ED0")]
	public void OnClientStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000416")]
	[Cpp2IlInjected.Address(RVA = "0x3F9DB0", Offset = "0x3F8DB0", VA = "0x1803F9DB0")]
	private void ResetTrackedObjects()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000417")]
	[Cpp2IlInjected.Address(RVA = "0x3FA400", Offset = "0x3F9400", VA = "0x1803FA400")]
	public void OnClientStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000418")]
	[Cpp2IlInjected.Address(RVA = "0x3FA7A0", Offset = "0x3F97A0", VA = "0x1803FA7A0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000419")]
	[Cpp2IlInjected.Address(RVA = "0x3FADC0", Offset = "0x3F9DC0", VA = "0x1803FADC0")]
	private void OnNetGangAdded(NetGang gang)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600041A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnNetGangUpdated(NetGang gang)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600041B")]
	[Cpp2IlInjected.Address(RVA = "0x3FAEE0", Offset = "0x3F9EE0", VA = "0x1803FAEE0")]
	private void OnNetGangRemoved(NetGang gang)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600041C")]
	[Cpp2IlInjected.Address(RVA = "0x3FAF30", Offset = "0x3F9F30", VA = "0x1803FAF30")]
	public Actor GetActorFromTransform(Transform Ball)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600041D")]
	[Cpp2IlInjected.Address(RVA = "0x3FB4B0", Offset = "0x3FA4B0", VA = "0x1803FB4B0")]
	private void FillTargetGroups(TargetGroupAndTrackingInfo targetAndTracking, bool isLocalGame)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600041E")]
	[Cpp2IlInjected.Address(RVA = "0x3FBD30", Offset = "0x3FAD30", VA = "0x1803FBD30")]
	public CMVcamTargeter GetActiveCamera()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600041F")]
	[Cpp2IlInjected.Address(RVA = "0x3FBEF0", Offset = "0x3FAEF0", VA = "0x1803FBEF0")]
	private void SetBeastAsGroupTarget(Actor beasts, TargetGroupAndTrackingInfo targetAndTracking, bool localGame)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000420")]
	[Cpp2IlInjected.Address(RVA = "0x3FCD50", Offset = "0x3FBD50", VA = "0x1803FCD50")]
	private void RefreshTrackingWeight(TargetGroupAndTrackingInfo oldTargetsInfo, int groupIdx)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000421")]
	[Cpp2IlInjected.Address(RVA = "0x3FD530", Offset = "0x3FC530", VA = "0x1803FD530")]
	[IteratorStateMachine(typeof(_003CGroupTargetWeightRoutine_003Ed__53))]
	private IEnumerator GroupTargetWeightRoutine()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000422")]
	[Cpp2IlInjected.Address(RVA = "0x3FD580", Offset = "0x3FC580", VA = "0x1803FD580")]
	public void RefreshTargetGroups()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000423")]
	[Cpp2IlInjected.Address(RVA = "0x3FD7B0", Offset = "0x3FC7B0", VA = "0x1803FD7B0")]
	public void RefreshGangs()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000424")]
	[Cpp2IlInjected.Address(RVA = "0x3FDB00", Offset = "0x3FCB00", VA = "0x1803FDB00")]
	private void OnActorSetup(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000425")]
	[Cpp2IlInjected.Address(RVA = "0x3FDB00", Offset = "0x3FCB00", VA = "0x1803FDB00")]
	private void OnNetBeastAdded(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000426")]
	[Cpp2IlInjected.Address(RVA = "0x3FDB00", Offset = "0x3FCB00", VA = "0x1803FDB00")]
	private void OnNetBeastUpdated(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000427")]
	[Cpp2IlInjected.Address(RVA = "0x3FDB00", Offset = "0x3FCB00", VA = "0x1803FDB00")]
	private void OnNetBeastRemoved(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000428")]
	[Cpp2IlInjected.Address(RVA = "0x3FDB10", Offset = "0x3FCB10", VA = "0x1803FDB10")]
	private void CheckForNullTrackedObject()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000429")]
	[Cpp2IlInjected.Address(RVA = "0x3FDF30", Offset = "0x3FCF30", VA = "0x1803FDF30")]
	public int GetLocalPlayersInGang(TargetGroupAndTrackingInfo targetAndTrackingInfo)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600042A")]
	[Cpp2IlInjected.Address(RVA = "0x3FE230", Offset = "0x3FD230", VA = "0x1803FE230")]
	public CMTargetGroupHandler()
	{
	}
}
