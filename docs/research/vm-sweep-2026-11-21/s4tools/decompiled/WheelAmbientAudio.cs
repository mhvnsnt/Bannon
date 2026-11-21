using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x200028F")]
[NetworkSettings(channel = 1, sendInterval = 1f)]
public class WheelAmbientAudio : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000D61")]
	private float _lastUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000D62")]
	private float _currentWheelSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000D63")]
	[SyncVar]
	private float _targetWheelSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000D64")]
	[SerializeField]
	private AudioClip _wheelAxelAmbientAudioClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000D65")]
	[SerializeField]
	private float _wheelAxelAmbientAudioMaxPitchMaxSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000D66")]
	[SerializeField]
	private AnimationCurve _wheelPitchCurve;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000D67")]
	[SerializeField]
	private ParticleSystem[] _particles;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000D68")]
	[SerializeField]
	private WheelRotator _wheelRotator;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000D69")]
	private AudioSource _playingAudioSource;

	[Cpp2IlInjected.Token(Token = "0x4000D6A")]
	private static int kRpcRpcOnEsclation;

	[Cpp2IlInjected.Token(Token = "0x17000124")]
	public float WheelSpeed
	{
		[Cpp2IlInjected.Token(Token = "0x6000D58")]
		[Cpp2IlInjected.Address(RVA = "0x7B4600", Offset = "0x7B3600", VA = "0x1807B4600")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000D59")]
		[Cpp2IlInjected.Address(RVA = "0x7B46B0", Offset = "0x7B36B0", VA = "0x1807B46B0")]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000125")]
	public float Network_targetWheelSpeed
	{
		[Cpp2IlInjected.Token(Token = "0x6000D62")]
		[Cpp2IlInjected.Address(RVA = "0x7B4DD0", Offset = "0x7B3DD0", VA = "0x1807B4DD0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000D63")]
		[Cpp2IlInjected.Address(RVA = "0x7B4DE0", Offset = "0x7B3DE0", VA = "0x1807B4DE0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000D5A")]
	[Cpp2IlInjected.Address(RVA = "0x7B4720", Offset = "0x7B3720", VA = "0x1807B4720")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D5B")]
	[Cpp2IlInjected.Address(RVA = "0x7B4790", Offset = "0x7B3790", VA = "0x1807B4790")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D5C")]
	[Cpp2IlInjected.Address(RVA = "0x7B4A70", Offset = "0x7B3A70", VA = "0x1807B4A70")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D5D")]
	[Cpp2IlInjected.Address(RVA = "0x7B4C80", Offset = "0x7B3C80", VA = "0x1807B4C80")]
	private float GetWheelSpeed()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000D5E")]
	[Cpp2IlInjected.Address(RVA = "0x7B4D40", Offset = "0x7B3D40", VA = "0x1807B4D40")]
	private void OnEsclation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D5F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	[ClientRpc]
	private void RpcOnEsclation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D60")]
	[Cpp2IlInjected.Address(RVA = "0x7B4D50", Offset = "0x7B3D50", VA = "0x1807B4D50")]
	public WheelAmbientAudio()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D61")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D64")]
	[Cpp2IlInjected.Address(RVA = "0x7B4E40", Offset = "0x7B3E40", VA = "0x1807B4E40")]
	protected static void InvokeRpcRpcOnEsclation(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D65")]
	[Cpp2IlInjected.Address(RVA = "0x7B4F50", Offset = "0x7B3F50", VA = "0x1807B4F50")]
	public void CallRpcOnEsclation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D66")]
	[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "20")]
	public override int GetNetworkChannel()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000D67")]
	[Cpp2IlInjected.Address(RVA = "0x5664A0", Offset = "0x5654A0", VA = "0x1805664A0", Slot = "21")]
	public override float GetNetworkSendInterval()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000D68")]
	[Cpp2IlInjected.Address(RVA = "0x7B5170", Offset = "0x7B4170", VA = "0x1807B5170")]
	static WheelAmbientAudio()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D69")]
	[Cpp2IlInjected.Address(RVA = "0x7B52B0", Offset = "0x7B42B0", VA = "0x1807B52B0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000D6A")]
	[Cpp2IlInjected.Address(RVA = "0x7B5360", Offset = "0x7B4360", VA = "0x1807B5360", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D6B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
