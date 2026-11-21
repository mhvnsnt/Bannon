using System.Collections.Generic;
using System.Runtime.CompilerServices;
using CoreNet.StateSync.Triggers;
using Cpp2IlInjected;
using GB.Environment.Breakable;
using UnityEngine;

namespace GB.Stages.Wheel;

[Cpp2IlInjected.Token(Token = "0x200052E")]
[SingularComponent]
public class RandomPierBreak : BaseSyncTrigger, IBreakable
{
	[Cpp2IlInjected.Token(Token = "0x4001AA2")]
	private static HashSet<Rigidbody> excludedWheelParts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001AA4")]
	private bool _isBroken;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001AA5")]
	private Joint[] thisJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001AA6")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001AA7")]
	[SerializeField]
	private List<RandomPierBreak> neighbours;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001AA8")]
	[SerializeField]
	private List<PierBreakInfluence> influences;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001AA9")]
	public bool _beAffectedByBeastsStanding;

	[Cpp2IlInjected.FieldOffset(Offset = "0x61")]
	[Cpp2IlInjected.Token(Token = "0x4001AAA")]
	public bool _beAffectedByInfluences;

	[Cpp2IlInjected.FieldOffset(Offset = "0x62")]
	[Cpp2IlInjected.Token(Token = "0x4001AAB")]
	public bool _beAffectedByDurationOfMatch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4001AAC")]
	public float _baseBreakPotentialMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001AAD")]
	public float _baseBreakPotentialMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4001AAE")]
	public float timeUntilFullBreakPotential;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001AAF")]
	public float timePotentialBreakModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001AB0")]
	public float distancePotenrialBreakModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001AB1")]
	public float _dwellTimeUntilFullBreakPotentialMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4001AB2")]
	public float _dwellTimeUntilFullBreakPotentialMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001AB3")]
	public float _dwellTimeLossPerSecond;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4001AB4")]
	public float _dwellTimeBreakModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001AB5")]
	public AudioClip[] _pierCreakAudioClips;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001AB6")]
	public float _pierCreakAudioStartThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4001AB7")]
	public float _pierCreakAudioResetThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001AB8")]
	public float _pierCreakAudioPitchMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x4001AB9")]
	public float _pierCreakAudioPitchMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001ABA")]
	public float _pierCreakAudioVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001ABB")]
	public AudioClip[] _pierBreakAudioClips;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4001ABC")]
	public float _pierBreakAudioPitchMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x4001ABD")]
	public float _pierBreakAudioPitchMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001ABE")]
	public float _pierBreakAudioVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x4001ABF")]
	public float _pierBreakDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001AC0")]
	private bool _pierCreakAudioPlayed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4001AC1")]
	[SerializeField]
	private PierSoundRouter _pierSoundRouter;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4001AC2")]
	[SerializeField]
	private float _maxDwellTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4001AC3")]
	[SerializeField]
	private float _currentDwellTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4001AC4")]
	[SerializeField]
	private float _currentBasePotential;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDC")]
	[Cpp2IlInjected.Token(Token = "0x4001AC5")]
	private float _checkPeriodInSeconds;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4001AC6")]
	private float _lastCheckTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x4001AC7")]
	private float _roundRunningTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4001AC8")]
	private int _beastsStoodOn;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
	[Cpp2IlInjected.Token(Token = "0x4001AC9")]
	private int _fallenNeighbours;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4001ACA")]
	private Vector3 averageLocalPosition;

	[Cpp2IlInjected.Token(Token = "0x17000281")]
	public bool IsBroken
	{
		[Cpp2IlInjected.Token(Token = "0x6001D88")]
		[Cpp2IlInjected.Address(RVA = "0x551330", Offset = "0x550330", VA = "0x180551330", Slot = "5")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000282")]
	private static bool JointsActive
	{
		[Cpp2IlInjected.Token(Token = "0x6001D89")]
		[Cpp2IlInjected.Address(RVA = "0x551340", Offset = "0x550340", VA = "0x180551340")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000049")]
	public event IBreakable.BreakableEvent OnBroken
	{
		[Cpp2IlInjected.Token(Token = "0x6001D86")]
		[Cpp2IlInjected.Address(RVA = "0x551210", Offset = "0x550210", VA = "0x180551210", Slot = "7")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001D87")]
		[Cpp2IlInjected.Address(RVA = "0x5512A0", Offset = "0x5502A0", VA = "0x1805512A0", Slot = "8")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001D8A")]
	[Cpp2IlInjected.Address(RVA = "0x5513E0", Offset = "0x5503E0", VA = "0x1805513E0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D8B")]
	[Cpp2IlInjected.Address(RVA = "0x5517B0", Offset = "0x5507B0", VA = "0x1805517B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D8C")]
	[Cpp2IlInjected.Address(RVA = "0x551B70", Offset = "0x550B70", VA = "0x180551B70")]
	private void CheckCreakAudio(float potential)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D8D")]
	[Cpp2IlInjected.Address(RVA = "0x551D00", Offset = "0x550D00", VA = "0x180551D00")]
	private void OnNeighbourFallen(IBreakable neighbour, object info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D8E")]
	[Cpp2IlInjected.Address(RVA = "0x551E00", Offset = "0x550E00", VA = "0x180551E00", Slot = "6")]
	[ContextMenu("Break")]
	public void Break()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D8F")]
	[Cpp2IlInjected.Address(RVA = "0x5523E0", Offset = "0x5513E0", VA = "0x1805523E0")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D90")]
	[Cpp2IlInjected.Address(RVA = "0x5525E0", Offset = "0x5515E0", VA = "0x1805525E0")]
	private void OnCollisionExit(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D91")]
	[Cpp2IlInjected.Address(RVA = "0x552610", Offset = "0x551610", VA = "0x180552610")]
	private bool StoodOn(Collision collision)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001D92")]
	[Cpp2IlInjected.Address(RVA = "0x552870", Offset = "0x551870", VA = "0x180552870")]
	[ContextMenu("Gather Neighbours")]
	private void GatherNeighbours()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D93")]
	[Cpp2IlInjected.Address(RVA = "0x552F10", Offset = "0x551F10", VA = "0x180552F10")]
	private Vector3 GatherAveragePosition()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001D94")]
	[Cpp2IlInjected.Address(RVA = "0x553150", Offset = "0x552150", VA = "0x180553150")]
	public float CalculateInfluence(bool isPlaying = true)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6001D95")]
	[Cpp2IlInjected.Address(RVA = "0x553530", Offset = "0x552530", VA = "0x180553530")]
	public void PlayBreakSound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D96")]
	[Cpp2IlInjected.Address(RVA = "0x553670", Offset = "0x552670", VA = "0x180553670")]
	public void PlayBreakSound(int soundIndex, float pitch)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D97")]
	[Cpp2IlInjected.Address(RVA = "0x553810", Offset = "0x552810", VA = "0x180553810")]
	public void PlayCreakSound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D98")]
	[Cpp2IlInjected.Address(RVA = "0x553950", Offset = "0x552950", VA = "0x180553950")]
	public void PlayCreakSound(int soundIndex, float pitch)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D99")]
	[Cpp2IlInjected.Address(RVA = "0x553AF0", Offset = "0x552AF0", VA = "0x180553AF0")]
	public RandomPierBreak()
	{
	}
}
