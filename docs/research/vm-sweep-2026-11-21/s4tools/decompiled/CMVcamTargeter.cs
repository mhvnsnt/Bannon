using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cinemachine;
using Cpp2IlInjected;
using Femur;
using UnityEngine;
using UnityEngine.InputSystem.Users;

[Cpp2IlInjected.Token(Token = "0x20000DE")]
public class CMVcamTargeter : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20000DF")]
	public enum trackType
	{
		[Cpp2IlInjected.Token(Token = "0x400035A")]
		Single,
		[Cpp2IlInjected.Token(Token = "0x400035B")]
		Gang,
		[Cpp2IlInjected.Token(Token = "0x400035C")]
		All
	}

	[Cpp2IlInjected.Token(Token = "0x20000E0")]
	private enum OrbitDir
	{
		[Cpp2IlInjected.Token(Token = "0x400035E")]
		Left = -1,
		[Cpp2IlInjected.Token(Token = "0x400035F")]
		Right = 1
	}

	[Cpp2IlInjected.Token(Token = "0x20000E1")]
	[CompilerGenerated]
	private sealed class _003CScaleRemotePlayers_003Ed__54 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000360")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000361")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000362")]
		public CMVcamTargeter _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000061")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000496")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000062")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000498")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000493")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CScaleRemotePlayers_003Ed__54(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000494")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000495")]
		[Cpp2IlInjected.Address(RVA = "0x53EFD0", Offset = "0x53DFD0", VA = "0x18053EFD0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000497")]
		[Cpp2IlInjected.Address(RVA = "0x53F910", Offset = "0x53E910", VA = "0x18053F910", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000335")]
	private CinemachineVirtualCamera _MyVcam;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000336")]
	private GangBeastsGroupComposer _AimSettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000337")]
	private CinemachineTransposer _transposer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000338")]
	private CinemachineOrbitalTransposer _OrbitalTransposer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000339")]
	private CMOffsets _CameraSettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400033A")]
	private CMTargetGroupPool _TargetGroups;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400033B")]
	private TargetGroupAndTrackingInfo _CurrentTargetGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400033C")]
	private Transform _CurrentTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400033D")]
	private CinemachineTargetGroup.Target _LocalBeast;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400033E")]
	private TargetGroupAndTrackingInfo _LocalBeastGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400033F")]
	[Tooltip("When this object is not null it pauses regular gang tracking and looks at this instead (the Aim Target).")]
	public Transform TargetOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000340")]
	[Tooltip("When this object is not null it pauses regular gang tracking and follows this instead (the Body Target).")]
	public Transform FollowOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000341")]
	[Tooltip("Dolly in value which will override the current dolly in (Max Dolly in) when a winner is declared.")]
	[HideInInspector]
	public float WinnerDollyIn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4000342")]
	[Tooltip("Time taken to interpolate to the WinnerDollyIn distance towards the target.")]
	[HideInInspector]
	public float WinnerZoomDuration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000343")]
	[Tooltip("Height Offset the camera will attempt to maintain from the target when orbiting.")]
	private int OrbitHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x4000344")]
	[Tooltip("Minimum orbit velocity, is doubled when pressed in the same direction twice.")]
	[HideInInspector]
	public float OrbitVel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000345")]
	private float _CurrentOrbitVel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4000346")]
	private bool _OrbitEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000347")]
	[HideInInspector]
	public trackType myTrackType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x4000348")]
	private bool _LoopingOrientations;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000349")]
	private int _CurrentIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA4")]
	[Cpp2IlInjected.Token(Token = "0x400034A")]
	private Vector3 orbitRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x400034B")]
	private float _ArchivedDeadZoneHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x400034C")]
	private float _ArchivedDeadZoneWidth;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x400034D")]
	private float _ArchivedSoftZoneHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x400034E")]
	private float _ArchivedSoftZoneWidth;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x400034F")]
	private bool _DeadZonesDisabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000350")]
	private AnimFloat animOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4000351")]
	private Vector3 animStartFollow;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDC")]
	[Cpp2IlInjected.Token(Token = "0x4000352")]
	[HideInInspector]
	public bool AllowFollow;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDD")]
	[Cpp2IlInjected.Token(Token = "0x4000353")]
	private bool _CullingDistantPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDE")]
	[Cpp2IlInjected.Token(Token = "0x4000354")]
	private bool _LateJoiners;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDF")]
	[Cpp2IlInjected.Token(Token = "0x4000355")]
	private bool _Spectating;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4000356")]
	private bool _Initialized;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE1")]
	[Cpp2IlInjected.Token(Token = "0x4000357")]
	private bool _RoundOver;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x4000358")]
	private float timeout;

	[Cpp2IlInjected.Token(Token = "0x600046B")]
	[Cpp2IlInjected.Address(RVA = "0x537BA0", Offset = "0x536BA0", VA = "0x180537BA0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600046C")]
	[Cpp2IlInjected.Address(RVA = "0x537C90", Offset = "0x536C90", VA = "0x180537C90")]
	private void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600046D")]
	[Cpp2IlInjected.Address(RVA = "0x538370", Offset = "0x537370", VA = "0x180538370")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600046E")]
	[Cpp2IlInjected.Address(RVA = "0x539350", Offset = "0x538350", VA = "0x180539350")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600046F")]
	[Cpp2IlInjected.Address(RVA = "0x539780", Offset = "0x538780", VA = "0x180539780")]
	private void WinnerDeclared()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000470")]
	[Cpp2IlInjected.Address(RVA = "0x539790", Offset = "0x538790", VA = "0x180539790")]
	private void OnLocalGroupDead(CinemachineTargetGroup.Target t)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000471")]
	[Cpp2IlInjected.Address(RVA = "0x539800", Offset = "0x538800", VA = "0x180539800")]
	private void OnActorSetup(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000472")]
	[Cpp2IlInjected.Address(RVA = "0x5398A0", Offset = "0x5388A0", VA = "0x1805398A0")]
	private void UpdateTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000473")]
	[Cpp2IlInjected.Address(RVA = "0x53ABB0", Offset = "0x539BB0", VA = "0x18053ABB0")]
	private void StartSpectating([Optional] Transform spectatingTarget)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000474")]
	[Cpp2IlInjected.Address(RVA = "0x53B050", Offset = "0x53A050", VA = "0x18053B050")]
	private void LocalCameraOptions()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000475")]
	[Cpp2IlInjected.Address(RVA = "0x53B1A0", Offset = "0x53A1A0", VA = "0x18053B1A0")]
	private void OnlineCameraOptions()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000476")]
	[Cpp2IlInjected.Address(RVA = "0x53B370", Offset = "0x53A370", VA = "0x18053B370")]
	private void HandleLateJoiners()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000477")]
	[Cpp2IlInjected.Address(RVA = "0x53B470", Offset = "0x53A470", VA = "0x18053B470")]
	public void SetCameraTarget(Transform target, bool follow)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000478")]
	[Cpp2IlInjected.Address(RVA = "0x53B490", Offset = "0x53A490", VA = "0x18053B490")]
	public void ClearCameraTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000479")]
	[Cpp2IlInjected.Address(RVA = "0x53B4B0", Offset = "0x53A4B0", VA = "0x18053B4B0")]
	public void SetTrackingState(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600047A")]
	[Cpp2IlInjected.Address(RVA = "0x53B520", Offset = "0x53A520", VA = "0x18053B520")]
	private void LookAtTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600047B")]
	[Cpp2IlInjected.Address(RVA = "0x53B7F0", Offset = "0x53A7F0", VA = "0x18053B7F0")]
	private void FollowTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600047C")]
	[Cpp2IlInjected.Address(RVA = "0x53B930", Offset = "0x53A930", VA = "0x18053B930")]
	[IteratorStateMachine(typeof(_003CScaleRemotePlayers_003Ed__54))]
	private IEnumerator ScaleRemotePlayers()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600047D")]
	[Cpp2IlInjected.Address(RVA = "0x53B980", Offset = "0x53A980", VA = "0x18053B980")]
	private void CycleTrackingWeight()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600047E")]
	[Cpp2IlInjected.Address(RVA = "0x53C630", Offset = "0x53B630", VA = "0x18053C630")]
	private void ProcessPrevCameraInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600047F")]
	[Cpp2IlInjected.Address(RVA = "0x53C780", Offset = "0x53B780", VA = "0x18053C780")]
	private void ProcessNextCameraInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000480")]
	[Cpp2IlInjected.Address(RVA = "0x53C8E0", Offset = "0x53B8E0", VA = "0x18053C8E0")]
	private void ProcessPlayerInput([In] InputUser inputUser)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000481")]
	[Cpp2IlInjected.Address(RVA = "0x53CAA0", Offset = "0x53BAA0", VA = "0x18053CAA0")]
	public void GetOrientations()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000482")]
	[Cpp2IlInjected.Address(RVA = "0x53D1F0", Offset = "0x53C1F0", VA = "0x18053D1F0")]
	public void SetOrientation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000483")]
	[Cpp2IlInjected.Address(RVA = "0x53D2F0", Offset = "0x53C2F0", VA = "0x18053D2F0")]
	private void ResetOrientation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000484")]
	[Cpp2IlInjected.Address(RVA = "0x53D340", Offset = "0x53C340", VA = "0x18053D340")]
	private void CycleTrackingType()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000485")]
	[Cpp2IlInjected.Address(RVA = "0x53D4A0", Offset = "0x53C4A0", VA = "0x18053D4A0")]
	private void CycleTrackingTypeSpectator()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000486")]
	[Cpp2IlInjected.Address(RVA = "0x53D4C0", Offset = "0x53C4C0", VA = "0x18053D4C0")]
	private void CycleSpecificTargetInGroup(CinemachineTargetGroup Group, bool forward = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000487")]
	[Cpp2IlInjected.Address(RVA = "0x53D8C0", Offset = "0x53C8C0", VA = "0x18053D8C0")]
	public Transform GetSpectatingCurrentTarget()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000488")]
	[Cpp2IlInjected.Address(RVA = "0x53D920", Offset = "0x53C920", VA = "0x18053D920")]
	private void SetSpectatingWeight()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000489")]
	[Cpp2IlInjected.Address(RVA = "0x53DD70", Offset = "0x53CD70", VA = "0x18053DD70")]
	private void ProcessSpectatingInput()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600048A")]
	[Cpp2IlInjected.Address(RVA = "0x53E1E0", Offset = "0x53D1E0", VA = "0x18053E1E0")]
	private bool TrackingLocalPlayers()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600048B")]
	[Cpp2IlInjected.Address(RVA = "0x53E530", Offset = "0x53D530", VA = "0x18053E530")]
	public Actor GetActorFromTransform(Transform target)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600048C")]
	[Cpp2IlInjected.Address(RVA = "0x53EAB0", Offset = "0x53DAB0", VA = "0x18053EAB0")]
	private void Orbit(float vel)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600048D")]
	[Cpp2IlInjected.Address(RVA = "0x53EB90", Offset = "0x53DB90", VA = "0x18053EB90")]
	private void SetOrbitVel(OrbitDir dir)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600048E")]
	[Cpp2IlInjected.Address(RVA = "0x53EC00", Offset = "0x53DC00", VA = "0x18053EC00")]
	private void HandleSpectating()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600048F")]
	[Cpp2IlInjected.Address(RVA = "0x53ECE0", Offset = "0x53DCE0", VA = "0x18053ECE0")]
	private void ZoomOnWinners()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000490")]
	[Cpp2IlInjected.Address(RVA = "0x53EDA0", Offset = "0x53DDA0", VA = "0x18053EDA0")]
	public void DisableDeadZones()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000491")]
	[Cpp2IlInjected.Address(RVA = "0x53EE20", Offset = "0x53DE20", VA = "0x18053EE20")]
	public void EnableDeadZones()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000492")]
	[Cpp2IlInjected.Address(RVA = "0x53EE90", Offset = "0x53DE90", VA = "0x18053EE90")]
	public CMVcamTargeter()
	{
	}
}
