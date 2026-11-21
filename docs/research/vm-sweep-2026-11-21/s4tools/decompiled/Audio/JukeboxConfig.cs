using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Audio;

namespace Audio;

[Cpp2IlInjected.Token(Token = "0x200037B")]
public class JukeboxConfig : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400143B")]
	[SerializeField]
	public AudioMixer audioMixer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400143C")]
	[SerializeField]
	public List<JukeboxTrack> jukeboxTracks;

	[Cpp2IlInjected.Token(Token = "0x6001285")]
	[Cpp2IlInjected.Address(RVA = "0x47E490", Offset = "0x47D490", VA = "0x18047E490")]
	public JukeboxConfig()
	{
	}
}
