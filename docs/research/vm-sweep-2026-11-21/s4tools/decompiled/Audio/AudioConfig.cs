using Cpp2IlInjected;
using UnityEngine;

namespace Audio;

[Cpp2IlInjected.Token(Token = "0x200035E")]
public class AudioConfig : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40013A5")]
	[SerializeField]
	public GlobalMusicConfig globalMusicConfig;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40013A6")]
	[SerializeField]
	public TransitionTimes transitionTimeData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40013A7")]
	[SerializeField]
	public UISoundConfig uiDefaultConfig;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40013A8")]
	[SerializeField]
	public KOSoundConfig koSoundConfig;

	[Cpp2IlInjected.Token(Token = "0x60011F3")]
	[Cpp2IlInjected.Address(RVA = "0x4729C0", Offset = "0x4719C0", VA = "0x1804729C0")]
	public AudioConfig()
	{
	}
}
