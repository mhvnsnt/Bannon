using System;
using Cpp2IlInjected;
using UnityEngine;

namespace Audio;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000360")]
public class GlobalMusicConfig
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40013AF")]
	public AudioClip pauseMusic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40013B0")]
	public AudioClip loadingMusic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40013B1")]
	public AudioClip audioSettingsModified;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40013B2")]
	public float audioSettingsModifiedVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40013B3")]
	public float warpVolume;

	[Cpp2IlInjected.Token(Token = "0x60011F5")]
	[Cpp2IlInjected.Address(RVA = "0x472B50", Offset = "0x471B50", VA = "0x180472B50")]
	public GlobalMusicConfig()
	{
	}
}
