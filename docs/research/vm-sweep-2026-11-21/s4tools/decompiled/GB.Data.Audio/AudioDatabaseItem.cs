using System;
using Audio;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Data.Audio;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006C1")]
public class AudioDatabaseItem
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400226F")]
	public AudioClip clip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002270")]
	public AudioMixerController.MixerGroup mixerGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002271")]
	public float volume;

	[Cpp2IlInjected.Token(Token = "0x60028A8")]
	[Cpp2IlInjected.Address(RVA = "0x61AE10", Offset = "0x619E10", VA = "0x18061AE10")]
	public AudioDatabaseItem()
	{
	}
}
