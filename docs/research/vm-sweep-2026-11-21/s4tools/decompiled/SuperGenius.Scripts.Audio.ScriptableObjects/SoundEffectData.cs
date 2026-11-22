using System;
using Cpp2IlInjected;
using UnityEngine;

namespace SuperGenius.Scripts.Audio.ScriptableObjects;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20002F3")]
public class SoundEffectData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001077")]
	public AudioClip[] AudioClips;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001078")]
	[SerializeField]
	public float Volume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001079")]
	[Tooltip("Random Between Volume +- VolumeRandomOffset")]
	[SerializeField]
	public float VolumeRandomOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400107A")]
	[SerializeField]
	public float Pitch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x400107B")]
	[SerializeField]
	[Tooltip("Random Between Pitch +- PitchRandomOffset")]
	public float PitchRandomOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400107C")]
	public float MaxDistance;

	[Cpp2IlInjected.Token(Token = "0x17000142")]
	public float RandomVolume
	{
		[Cpp2IlInjected.Token(Token = "0x6000F34")]
		[Cpp2IlInjected.Address(RVA = "0x406CF0", Offset = "0x405CF0", VA = "0x180406CF0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000F35")]
		[Cpp2IlInjected.Address(RVA = "0x3B5270", Offset = "0x3B4270", VA = "0x1803B5270")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000143")]
	public float RandomPitch
	{
		[Cpp2IlInjected.Token(Token = "0x6000F36")]
		[Cpp2IlInjected.Address(RVA = "0x406D20", Offset = "0x405D20", VA = "0x180406D20")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000F37")]
		[Cpp2IlInjected.Address(RVA = "0x3B5270", Offset = "0x3B4270", VA = "0x1803B5270")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000F38")]
	[Cpp2IlInjected.Address(RVA = "0x406D50", Offset = "0x405D50", VA = "0x180406D50")]
	public AudioClip RandomAudioClip()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000F39")]
	[Cpp2IlInjected.Address(RVA = "0x406DE0", Offset = "0x405DE0", VA = "0x180406DE0", Slot = "4")]
	public virtual void Play(Vector3 position, Transform transform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F3A")]
	[Cpp2IlInjected.Address(RVA = "0x407120", Offset = "0x406120", VA = "0x180407120")]
	private float GetOffset(float value, float range)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000F3B")]
	[Cpp2IlInjected.Address(RVA = "0x407150", Offset = "0x406150", VA = "0x180407150")]
	public SoundEffectData()
	{
	}
}
