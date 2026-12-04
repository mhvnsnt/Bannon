using System;
using Cpp2IlInjected;
using UnityEngine;

namespace Audio;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000379")]
public class MusicAudioConfig
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001434")]
	public float maxVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001435")]
	public AudioClip aSide;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001436")]
	public AudioClip bSide;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001437")]
	public AudioClip drums;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001438")]
	public AudioClip warpA;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001439")]
	public AudioClip warpB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400143A")]
	public AudioClip ambience;

	[Cpp2IlInjected.Token(Token = "0x6001281")]
	[Cpp2IlInjected.Address(RVA = "0x47E480", Offset = "0x47D480", VA = "0x18047E480")]
	public MusicAudioConfig()
	{
	}
}
