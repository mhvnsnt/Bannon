using System.Runtime.InteropServices;
using Audio;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x2000282")]
public class BurgerDwell : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000D1C")]
	[SerializeField]
	private float _dwellTimeUntilCollapseMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000D1D")]
	[SerializeField]
	private float _dwellTimeUntilCollapseMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000D1E")]
	[SerializeField]
	private Joint[] _joints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000D1F")]
	[SerializeField]
	private AudioClip[] _creakingAudioClips;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000D20")]
	[SerializeField]
	private float _percentageBerforeStartCreaking;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000D21")]
	[SerializeField]
	private AnimationCurve _creakingCurve;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000D22")]
	[SerializeField]
	private AudioClip _snapAudioClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000D23")]
	[SyncVar]
	private int m_beastsInside;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4000D24")]
	[SyncVar]
	private bool _broken;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000D25")]
	[SyncVar]
	private float _percentage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4000D26")]
	private float _currentDwellTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000D27")]
	private float _maxDwellTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4000D28")]
	private int _lastClipIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000D29")]
	private AudioController.PooledAudioSource _creakingAudioSource;

	[Cpp2IlInjected.Token(Token = "0x4000D2A")]
	private const string _actorTag = "Actor";

	[Cpp2IlInjected.Token(Token = "0x17000118")]
	private int _beastsInside
	{
		[Cpp2IlInjected.Token(Token = "0x6000D10")]
		[Cpp2IlInjected.Address(RVA = "0x596EB0", Offset = "0x595EB0", VA = "0x180596EB0")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6000D11")]
		[Cpp2IlInjected.Address(RVA = "0x7B0240", Offset = "0x7AF240", VA = "0x1807B0240")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000119")]
	public int Networkm_beastsInside
	{
		[Cpp2IlInjected.Token(Token = "0x6000D1B")]
		[Cpp2IlInjected.Address(RVA = "0x596EB0", Offset = "0x595EB0", VA = "0x180596EB0")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6000D1C")]
		[Cpp2IlInjected.Address(RVA = "0x7B0FF0", Offset = "0x7AFFF0", VA = "0x1807B0FF0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700011A")]
	public bool Network_broken
	{
		[Cpp2IlInjected.Token(Token = "0x6000D1D")]
		[Cpp2IlInjected.Address(RVA = "0x5C2340", Offset = "0x5C1340", VA = "0x1805C2340")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000D1E")]
		[Cpp2IlInjected.Address(RVA = "0x7B1050", Offset = "0x7B0050", VA = "0x1807B1050")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700011B")]
	public float Network_percentage
	{
		[Cpp2IlInjected.Token(Token = "0x6000D1F")]
		[Cpp2IlInjected.Address(RVA = "0x7B10B0", Offset = "0x7B00B0", VA = "0x1807B10B0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000D20")]
		[Cpp2IlInjected.Address(RVA = "0x7B10C0", Offset = "0x7B00C0", VA = "0x1807B10C0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000D12")]
	[Cpp2IlInjected.Address(RVA = "0x7B02B0", Offset = "0x7AF2B0", VA = "0x1807B02B0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D13")]
	[Cpp2IlInjected.Address(RVA = "0x7B0350", Offset = "0x7AF350", VA = "0x1807B0350")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D14")]
	[Cpp2IlInjected.Address(RVA = "0x7B0460", Offset = "0x7AF460", VA = "0x1807B0460")]
	private void OnTriggerExit(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D15")]
	[Cpp2IlInjected.Address(RVA = "0x7B0570", Offset = "0x7AF570", VA = "0x1807B0570")]
	private void Break()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D16")]
	[Cpp2IlInjected.Address(RVA = "0x7B0810", Offset = "0x7AF810", VA = "0x1807B0810")]
	private AudioClip GetClip()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000D17")]
	[Cpp2IlInjected.Address(RVA = "0x7B08D0", Offset = "0x7AF8D0", VA = "0x1807B08D0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D18")]
	[Cpp2IlInjected.Address(RVA = "0x7B0DB0", Offset = "0x7AFDB0", VA = "0x1807B0DB0")]
	private void OnCreakingFinished()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D19")]
	[Cpp2IlInjected.Address(RVA = "0x7B0F60", Offset = "0x7AFF60", VA = "0x1807B0F60")]
	public BurgerDwell()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D1A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D21")]
	[Cpp2IlInjected.Address(RVA = "0x7B1120", Offset = "0x7B0120", VA = "0x1807B1120", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000D22")]
	[Cpp2IlInjected.Address(RVA = "0x7B1280", Offset = "0x7B0280", VA = "0x1807B1280", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D23")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
