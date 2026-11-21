using Cpp2IlInjected;
using UnityEngine;

namespace Audio;

[Cpp2IlInjected.Token(Token = "0x2000363")]
public static class VolumeLevels
{
	[Cpp2IlInjected.Token(Token = "0x2000364")]
	public enum SoundType
	{
		[Cpp2IlInjected.Token(Token = "0x40013C3")]
		Override,
		[Cpp2IlInjected.Token(Token = "0x40013C4")]
		SFX,
		[Cpp2IlInjected.Token(Token = "0x40013C5")]
		Interface,
		[Cpp2IlInjected.Token(Token = "0x40013C6")]
		Vocal,
		[Cpp2IlInjected.Token(Token = "0x40013C7")]
		Ambience
	}

	[Cpp2IlInjected.Token(Token = "0x40013BB")]
	public static bool kMusicEnabled;

	[Cpp2IlInjected.Token(Token = "0x40013BC")]
	public static float kMasterVolume;

	[Cpp2IlInjected.Token(Token = "0x40013BD")]
	public static float kMusicVolume;

	[Cpp2IlInjected.Token(Token = "0x40013BE")]
	public static float kAmbienceVolume;

	[Cpp2IlInjected.Token(Token = "0x40013BF")]
	public static float kSFXVolume;

	[Cpp2IlInjected.Token(Token = "0x40013C0")]
	public static float kVocalVolume;

	[Cpp2IlInjected.Token(Token = "0x40013C1")]
	public static float kInterfaceVolume;

	[Cpp2IlInjected.Token(Token = "0x60011F8")]
	[Cpp2IlInjected.Address(RVA = "0x472C00", Offset = "0x471C00", VA = "0x180472C00")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011F9")]
	[Cpp2IlInjected.Address(RVA = "0x472CD0", Offset = "0x471CD0", VA = "0x180472CD0")]
	public static void Reset()
	{
	}
}
