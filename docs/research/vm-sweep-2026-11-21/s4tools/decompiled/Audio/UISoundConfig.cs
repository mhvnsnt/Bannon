using System;
using Cpp2IlInjected;
using UnityEngine;

namespace Audio;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200035F")]
public class UISoundConfig
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40013A9")]
	public AudioClip hightlightSFX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40013AA")]
	public float highlightSFXVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40013AB")]
	public AudioClip clickSFX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40013AC")]
	public float clickSFXVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40013AD")]
	public AudioClip changeValSFX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40013AE")]
	public float changeValSFXVolume;

	[Cpp2IlInjected.Token(Token = "0x60011F4")]
	[Cpp2IlInjected.Address(RVA = "0x472B30", Offset = "0x471B30", VA = "0x180472B30")]
	public UISoundConfig()
	{
	}
}
