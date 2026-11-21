using System.Runtime.InteropServices;
using Audio;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Stages.Vents;

[Cpp2IlInjected.Token(Token = "0x200053F")]
[RequireComponent(typeof(Animator))]
public class FanController : NetworkBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000540")]
	private enum FanState
	{
		[Cpp2IlInjected.Token(Token = "0x4001B5F")]
		NotSpinning,
		[Cpp2IlInjected.Token(Token = "0x4001B60")]
		Clockwise,
		[Cpp2IlInjected.Token(Token = "0x4001B61")]
		Anticlockwise
	}

	[Cpp2IlInjected.Token(Token = "0x4001B34")]
	private const string FAN_START_TRIGGER = "StartSpinning";

	[Cpp2IlInjected.Token(Token = "0x4001B35")]
	private const string FAN_STOP_TRIGGER = "StopSpinning";

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001B36")]
	[SerializeField]
	private Transform audioSourcePlayTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001B37")]
	[SerializeField]
	private AudioClip[] _fanActiveSounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001B38")]
	[SerializeField]
	private float _fanActiveVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001B39")]
	[SerializeField]
	private AudioClip[] _fanChangeSounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001B3A")]
	[SerializeField]
	private float _fanChangeVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001B3B")]
	[SerializeField]
	private AudioClip _fanOnOneShot;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001B3C")]
	[SerializeField]
	private float _fanOnOneShotVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001B3D")]
	[SerializeField]
	private AudioClip _fanOffOneShot;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001B3E")]
	[SerializeField]
	private float _fanOffOneShotVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001B3F")]
	private AudioController.PooledAudioSource _fanLoopSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001B40")]
	[SerializeField]
	private float _gravityMultiplayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001B41")]
	[Tooltip("Reference to the effector field tied to the fan animation - affects beasts only")]
	[SerializeField]
	private PushVolume _beastEffectorVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001B42")]
	[Tooltip("The magnitude of force to be applied by the effector field - affects beasts only")]
	[SerializeField]
	private float _beastVolumeThrustMagnitude;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001B43")]
	[SerializeField]
	[Tooltip("Reference to the effector field tied to the fan animation - affects everything but beasts")]
	private PushVolume _nonBeastEffectorVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001B44")]
	[Tooltip("The magnitude of force to be applied by the effector field - affects everything but beasts")]
	[SerializeField]
	private float _nonBeastVolumeThrustMagnitude;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001B45")]
	private Animator _animatorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4001B46")]
	private bool _nextSpinClockwise;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB1")]
	[Cpp2IlInjected.Token(Token = "0x4001B47")]
	[SyncVar(hook = "OnTriggerMoveSync")]
	private bool _shouldTriggerFanMove;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB2")]
	[Cpp2IlInjected.Token(Token = "0x4001B48")]
	private bool _localTriggeredFanMove;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB3")]
	[Cpp2IlInjected.Token(Token = "0x4001B49")]
	[SyncVar(hook = "OnTriggerStopSync")]
	private bool _shouldTriggerFanStop;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x4001B4A")]
	private bool _localTriggeredFanStop;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001B4B")]
	[SyncVar(hook = "OnAnimationSpeedChange")]
	private float _animationSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x4001B4C")]
	[SerializeField]
	private float FanSpinTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001B4D")]
	[SerializeField]
	private float FanWindupTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC4")]
	[Cpp2IlInjected.Token(Token = "0x4001B4E")]
	[SerializeField]
	private float FanDisabledTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4001B4F")]
	[SerializeField]
	private float FanSpinSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xCC")]
	[Cpp2IlInjected.Token(Token = "0x4001B50")]
	[Tooltip("How fast the fan should spin while turned off, expressed as a decimal percentage of the main spin speed")]
	[SerializeField]
	private float FanOffLazySpinPercent;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4001B51")]
	[Tooltip("At what percentage speed should the force effectors switch off?")]
	[SerializeField]
	private float FanSpeedPercentCutoff;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4001B52")]
	private float _animationActiveTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4001B53")]
	private FanState _currentFanState;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDC")]
	[Cpp2IlInjected.Token(Token = "0x4001B54")]
	private bool _nextSpinCW;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDD")]
	[Cpp2IlInjected.Token(Token = "0x4001B55")]
	private bool _needsInitialFlip;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDE")]
	[Cpp2IlInjected.Token(Token = "0x4001B56")]
	private bool _stoppedForces;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4001B57")]
	private float _flipSoundDelayCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x4001B58")]
	private bool wasPaused;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4001B59")]
	[SyncVar(hook = "OnSpeedChanged")]
	private float FanSpeedTValue;

	[Cpp2IlInjected.Token(Token = "0x4001B5A")]
	private static int kRpcRpc_TriggerCWFlip;

	[Cpp2IlInjected.Token(Token = "0x4001B5B")]
	private static int kRpcRpc_TriggerACFlip;

	[Cpp2IlInjected.Token(Token = "0x4001B5C")]
	private static int kRpcRpc_NotifyFanStarted;

	[Cpp2IlInjected.Token(Token = "0x4001B5D")]
	private static int kRpcRpc_NotifyFanStopped;

	[Cpp2IlInjected.Token(Token = "0x17000292")]
	public bool Network_shouldTriggerFanMove
	{
		[Cpp2IlInjected.Token(Token = "0x6001E2C")]
		[Cpp2IlInjected.Address(RVA = "0x561710", Offset = "0x560710", VA = "0x180561710")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001E2D")]
		[Cpp2IlInjected.Address(RVA = "0x561720", Offset = "0x560720", VA = "0x180561720")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000293")]
	public bool Network_shouldTriggerFanStop
	{
		[Cpp2IlInjected.Token(Token = "0x6001E2E")]
		[Cpp2IlInjected.Address(RVA = "0x561820", Offset = "0x560820", VA = "0x180561820")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001E2F")]
		[Cpp2IlInjected.Address(RVA = "0x561830", Offset = "0x560830", VA = "0x180561830")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000294")]
	public float Network_animationSpeed
	{
		[Cpp2IlInjected.Token(Token = "0x6001E30")]
		[Cpp2IlInjected.Address(RVA = "0x561920", Offset = "0x560920", VA = "0x180561920")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6001E31")]
		[Cpp2IlInjected.Address(RVA = "0x561930", Offset = "0x560930", VA = "0x180561930")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000295")]
	public float NetworkFanSpeedTValue
	{
		[Cpp2IlInjected.Token(Token = "0x6001E32")]
		[Cpp2IlInjected.Address(RVA = "0x561A20", Offset = "0x560A20", VA = "0x180561A20")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6001E33")]
		[Cpp2IlInjected.Address(RVA = "0x561A30", Offset = "0x560A30", VA = "0x180561A30")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001E12")]
	[Cpp2IlInjected.Address(RVA = "0x55E8D0", Offset = "0x55D8D0", VA = "0x18055E8D0")]
	private void OnTriggerMoveSync(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E13")]
	[Cpp2IlInjected.Address(RVA = "0x55E8F0", Offset = "0x55D8F0", VA = "0x18055E8F0")]
	private void OnTriggerStopSync(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E14")]
	[Cpp2IlInjected.Address(RVA = "0x55E900", Offset = "0x55D900", VA = "0x18055E900")]
	private void OnAnimationSpeedChange(float value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E15")]
	[Cpp2IlInjected.Address(RVA = "0x55EA30", Offset = "0x55DA30", VA = "0x18055EA30")]
	private void OnSpeedChanged(float value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E16")]
	[Cpp2IlInjected.Address(RVA = "0x55EB00", Offset = "0x55DB00", VA = "0x18055EB00")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E17")]
	[Cpp2IlInjected.Address(RVA = "0x55EC50", Offset = "0x55DC50", VA = "0x18055EC50")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E18")]
	[Cpp2IlInjected.Address(RVA = "0x55ECD0", Offset = "0x55DCD0", VA = "0x18055ECD0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E19")]
	[Cpp2IlInjected.Address(RVA = "0x55F810", Offset = "0x55E810", VA = "0x18055F810")]
	[ClientRpc]
	public void Rpc_TriggerCWFlip()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E1A")]
	[Cpp2IlInjected.Address(RVA = "0x55F820", Offset = "0x55E820", VA = "0x18055F820")]
	private void CWFlip()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E1B")]
	[Cpp2IlInjected.Address(RVA = "0x55F940", Offset = "0x55E940", VA = "0x18055F940")]
	[ClientRpc]
	public void Rpc_TriggerACFlip()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E1C")]
	[Cpp2IlInjected.Address(RVA = "0x55F950", Offset = "0x55E950", VA = "0x18055F950")]
	private void ACFlip()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E1D")]
	[Cpp2IlInjected.Address(RVA = "0x55FA70", Offset = "0x55EA70", VA = "0x18055FA70")]
	[ClientRpc]
	public void Rpc_NotifyFanStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E1E")]
	[Cpp2IlInjected.Address(RVA = "0x55FDB0", Offset = "0x55EDB0", VA = "0x18055FDB0")]
	[ClientRpc]
	public void Rpc_NotifyFanStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E1F")]
	[Cpp2IlInjected.Address(RVA = "0x55FF80", Offset = "0x55EF80", VA = "0x18055FF80")]
	private void CheckAnimTriggers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E20")]
	[Cpp2IlInjected.Address(RVA = "0x560320", Offset = "0x55F320", VA = "0x180560320")]
	private void TriggerNextAnimationSegment()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E21")]
	[Cpp2IlInjected.Address(RVA = "0x560450", Offset = "0x55F450", VA = "0x180560450")]
	private void TriggerNextAnimStop()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E22")]
	[Cpp2IlInjected.Address(RVA = "0x560570", Offset = "0x55F570", VA = "0x180560570")]
	private void StartClockwiseAnimation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E23")]
	[Cpp2IlInjected.Address(RVA = "0x560570", Offset = "0x55F570", VA = "0x180560570")]
	private void StartAnticlockwiseAnimation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E24")]
	[Cpp2IlInjected.Address(RVA = "0x560580", Offset = "0x55F580", VA = "0x180560580")]
	private void StopAnimation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E25")]
	[Cpp2IlInjected.Address(RVA = "0x5609E0", Offset = "0x55F9E0", VA = "0x1805609E0")]
	public void ReceiveRotationStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E26")]
	[Cpp2IlInjected.Address(RVA = "0x560AA0", Offset = "0x55FAA0", VA = "0x180560AA0")]
	public void ReceiveRotationStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E27")]
	[Cpp2IlInjected.Address(RVA = "0x5610A0", Offset = "0x5600A0", VA = "0x1805610A0")]
	public FanController()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E2B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E34")]
	[Cpp2IlInjected.Address(RVA = "0x561B20", Offset = "0x560B20", VA = "0x180561B20")]
	protected static void InvokeRpcRpc_TriggerCWFlip(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E35")]
	[Cpp2IlInjected.Address(RVA = "0x561C40", Offset = "0x560C40", VA = "0x180561C40")]
	protected static void InvokeRpcRpc_TriggerACFlip(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E36")]
	[Cpp2IlInjected.Address(RVA = "0x561D60", Offset = "0x560D60", VA = "0x180561D60")]
	protected static void InvokeRpcRpc_NotifyFanStarted(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E37")]
	[Cpp2IlInjected.Address(RVA = "0x561E80", Offset = "0x560E80", VA = "0x180561E80")]
	protected static void InvokeRpcRpc_NotifyFanStopped(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E38")]
	[Cpp2IlInjected.Address(RVA = "0x562160", Offset = "0x561160", VA = "0x180562160")]
	public void CallRpc_TriggerCWFlip()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E39")]
	[Cpp2IlInjected.Address(RVA = "0x562380", Offset = "0x561380", VA = "0x180562380")]
	public void CallRpc_TriggerACFlip()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E3A")]
	[Cpp2IlInjected.Address(RVA = "0x5625A0", Offset = "0x5615A0", VA = "0x1805625A0")]
	public void CallRpc_NotifyFanStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E3B")]
	[Cpp2IlInjected.Address(RVA = "0x5627C0", Offset = "0x5617C0", VA = "0x1805627C0")]
	public void CallRpc_NotifyFanStopped()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E3C")]
	[Cpp2IlInjected.Address(RVA = "0x5629E0", Offset = "0x5619E0", VA = "0x1805629E0")]
	static FanController()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E3D")]
	[Cpp2IlInjected.Address(RVA = "0x562DC0", Offset = "0x561DC0", VA = "0x180562DC0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001E3E")]
	[Cpp2IlInjected.Address(RVA = "0x562F80", Offset = "0x561F80", VA = "0x180562F80", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E3F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
