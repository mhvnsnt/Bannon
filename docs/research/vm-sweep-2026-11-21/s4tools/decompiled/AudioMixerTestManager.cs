using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Audio;

[Cpp2IlInjected.Token(Token = "0x2000292")]
public class AudioMixerTestManager : MonoSingleton<AudioMixerTestManager>
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000293")]
	public class AudioData
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000D9A")]
		public AudioClip clip;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000D9B")]
		public float tempo;

		[Cpp2IlInjected.Token(Token = "0x6000D82")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public AudioData()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000294")]
	[CompilerGenerated]
	private sealed class _003CUpdateWeights_003Ed__47 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000D9C")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000D9D")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000D9E")]
		public AudioMixerTestManager _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4000D9F")]
		public bool toRight;

		[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
		[Cpp2IlInjected.Token(Token = "0x4000DA0")]
		private float _003CtrackTransitionLength_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4000DA1")]
		private float _003CdrumTransitionLength_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x17000126")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000D86")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000127")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000D88")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000D83")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CUpdateWeights_003Ed__47(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000D84")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000D85")]
		[Cpp2IlInjected.Address(RVA = "0x7B6BF0", Offset = "0x7B5BF0", VA = "0x1807B6BF0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000D87")]
		[Cpp2IlInjected.Address(RVA = "0x7B7150", Offset = "0x7B6150", VA = "0x1807B7150", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000D75")]
	[SerializeField]
	private List<AudioData> _audioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000D76")]
	[SerializeField]
	private AudioSource leftA;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000D77")]
	[SerializeField]
	private AudioSource leftB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000D78")]
	[SerializeField]
	private AudioSource leftDrums;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000D79")]
	[SerializeField]
	private AudioSource rightA;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000D7A")]
	[SerializeField]
	private AudioSource rightB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000D7B")]
	[SerializeField]
	private AudioSource rightDrums;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000D7C")]
	[SerializeField]
	private AudioMixerSnapshot bothDrums;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000D7D")]
	[SerializeField]
	private AudioMixerSnapshot bothTracks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000D7E")]
	[SerializeField]
	private AudioMixer DJMixer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000D7F")]
	[Space(10f)]
	[SerializeField]
	private float tempoLeft;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4000D80")]
	[SerializeField]
	private float tempoRight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000D81")]
	[Space(10f)]
	[SerializeField]
	private float trackTransitionTimeInBars;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4000D82")]
	[SerializeField]
	private float drumTransitionTimeInBars;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000D83")]
	[SerializeField]
	private float drumTransitionTimeMultiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4000D84")]
	[SerializeField]
	private float trackTransitionTimeMultiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000D85")]
	[SerializeField]
	private BeatObserver leftBeatObserver;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000D86")]
	[SerializeField]
	private BeatObserver rightBeatObserver;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000D87")]
	[SerializeField]
	private BeatCounter leftBeatCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000D88")]
	[SerializeField]
	private BeatCounter rightBeatCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000D89")]
	[SerializeField]
	private BeatSynchronizer leftBeatSynchronizer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4000D8A")]
	[SerializeField]
	private BeatSynchronizer rightBeatSynchronizer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000D8B")]
	[Space(10f)]
	public bool StartTransitionFakeButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB1")]
	[Cpp2IlInjected.Token(Token = "0x4000D8C")]
	private bool leftSidePlaying;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB2")]
	[Cpp2IlInjected.Token(Token = "0x4000D8D")]
	private bool trackplaying;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x4000D8E")]
	private float bothDrumWeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4000D8F")]
	private float bothTrackWeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x4000D90")]
	private float bothDrumWeightTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4000D91")]
	private float bothTracksWeightTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC4")]
	[Cpp2IlInjected.Token(Token = "0x4000D92")]
	private float lTargetTrackSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4000D93")]
	private float rTargetTrackSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xCC")]
	[Cpp2IlInjected.Token(Token = "0x4000D94")]
	private float tDrum;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4000D95")]
	private float tTrack;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4000D96")]
	private float[] weights;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4000D97")]
	private AudioMixerSnapshot[] snaps;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4000D98")]
	[HideInInspector]
	public bool beatDetected;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE9")]
	[Cpp2IlInjected.Token(Token = "0x4000D99")]
	[HideInInspector]
	public bool waitingForBeat;

	[Cpp2IlInjected.Token(Token = "0x6000D77")]
	[Cpp2IlInjected.Address(RVA = "0x7B60C0", Offset = "0x7B50C0", VA = "0x1807B60C0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D78")]
	[Cpp2IlInjected.Address(RVA = "0x7B6210", Offset = "0x7B5210", VA = "0x1807B6210")]
	private AudioClip[] GetAllSongsInProject()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000D79")]
	[Cpp2IlInjected.Address(RVA = "0x7B6250", Offset = "0x7B5250", VA = "0x1807B6250")]
	private float GetBeatLengthInSeconds(float tempo)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000D7A")]
	[Cpp2IlInjected.Address(RVA = "0x7B6260", Offset = "0x7B5260", VA = "0x1807B6260")]
	private float GetNewTrackSpeed(float startingTempo, float endingTempo)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000D7B")]
	[Cpp2IlInjected.Address(RVA = "0x7B6270", Offset = "0x7B5270", VA = "0x1807B6270")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D7C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D7D")]
	[Cpp2IlInjected.Address(RVA = "0x7B6350", Offset = "0x7B5350", VA = "0x1807B6350")]
	private void BeginTransition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D7E")]
	[Cpp2IlInjected.Address(RVA = "0x7B6420", Offset = "0x7B5420", VA = "0x1807B6420")]
	private void UpdateSnapshots(float trackTransitionLength, float drumTransitionLength)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D7F")]
	[Cpp2IlInjected.Address(RVA = "0x7B6A40", Offset = "0x7B5A40", VA = "0x1807B6A40")]
	public void BeatDetected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D80")]
	[Cpp2IlInjected.Address(RVA = "0x7B6AB0", Offset = "0x7B5AB0", VA = "0x1807B6AB0")]
	[IteratorStateMachine(typeof(_003CUpdateWeights_003Ed__47))]
	private IEnumerator UpdateWeights(bool toRight)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000D81")]
	[Cpp2IlInjected.Address(RVA = "0x7B6B10", Offset = "0x7B5B10", VA = "0x1807B6B10")]
	public AudioMixerTestManager()
	{
	}
}
