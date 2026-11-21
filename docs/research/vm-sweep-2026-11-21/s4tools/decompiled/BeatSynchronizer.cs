using System.Collections.Generic;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000299")]
[RequireComponent(typeof(AudioSource))]
public class BeatSynchronizer : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200029A")]
	public delegate void AudioStartAction(double syncTime);

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DBA")]
	public float bpm;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000DBB")]
	public float startDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DBC")]
	public bool playOnStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000DBE")]
	private AudioSource audioSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000DBF")]
	public List<AudioSource> extraAudioSources;

	[Cpp2IlInjected.Token(Token = "0x14000015")]
	public static event AudioStartAction OnAudioStart
	{
		[Cpp2IlInjected.Token(Token = "0x6000DA1")]
		[Cpp2IlInjected.Address(RVA = "0x7B7E00", Offset = "0x7B6E00", VA = "0x1807B7E00")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6000DA2")]
		[Cpp2IlInjected.Address(RVA = "0x7B7EB0", Offset = "0x7B6EB0", VA = "0x1807B7EB0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000DA3")]
	[Cpp2IlInjected.Address(RVA = "0x7B7F60", Offset = "0x7B6F60", VA = "0x1807B7F60")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DA4")]
	[Cpp2IlInjected.Address(RVA = "0x7B8000", Offset = "0x7B7000", VA = "0x1807B8000")]
	public void StartAudio(double time)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DA5")]
	[Cpp2IlInjected.Address(RVA = "0x7B8350", Offset = "0x7B7350", VA = "0x1807B8350")]
	public void StopAudio()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DA6")]
	[Cpp2IlInjected.Address(RVA = "0x7B8560", Offset = "0x7B7560", VA = "0x1807B8560")]
	public BeatSynchronizer()
	{
	}
}
