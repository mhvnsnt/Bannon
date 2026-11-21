using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Audio;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000362")]
public class KOSoundConfig
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40013B8")]
	public float koSoundVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40013B9")]
	public AudioClip finalKOSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40013BA")]
	[SerializeField]
	public List<AudioClip> KOSounds;

	[Cpp2IlInjected.Token(Token = "0x60011F7")]
	[Cpp2IlInjected.Address(RVA = "0x472B80", Offset = "0x471B80", VA = "0x180472B80")]
	public KOSoundConfig()
	{
	}
}
