using Cpp2IlInjected;
using UnityEngine;

namespace SuperGenius.Scripts.Audio.ScriptableObjects;

[Cpp2IlInjected.Token(Token = "0x20002F4")]
public class SoundEffectScriptable : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400107D")]
	public SoundEffectData SoundEffectData;

	[Cpp2IlInjected.Token(Token = "0x6000F3C")]
	[Cpp2IlInjected.Address(RVA = "0x4071B0", Offset = "0x4061B0", VA = "0x1804071B0")]
	public void Play(Vector3 position, Transform transform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F3D")]
	[Cpp2IlInjected.Address(RVA = "0x4071F0", Offset = "0x4061F0", VA = "0x1804071F0")]
	public SoundEffectScriptable()
	{
	}
}
