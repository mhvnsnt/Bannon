using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Audio;

namespace Audio;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000378")]
[CreateAssetMenu(fileName = "SceneAudioConfig", menuName = "Gang Beasts/Data/Scene Audio Config", order = 1)]
public class SceneAudioConfig : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001432")]
	[SerializeField]
	public AudioMixer audioMixer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001433")]
	[SerializeField]
	public MusicAudioConfig musicData;

	[Cpp2IlInjected.Token(Token = "0x6001280")]
	[Cpp2IlInjected.Address(RVA = "0x47E420", Offset = "0x47D420", VA = "0x18047E420")]
	public SceneAudioConfig()
	{
	}
}
