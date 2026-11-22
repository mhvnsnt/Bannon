using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Audio;

namespace GB.Stages.Wheel;

[Cpp2IlInjected.Token(Token = "0x200052C")]
public class AudioSwap : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001A9B")]
	[SerializeField]
	private AudioSource _source;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001A9C")]
	[SerializeField]
	private AudioMixerGroup _controller;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001A9D")]
	[SerializeField]
	private bool _playASide;

	[Cpp2IlInjected.Token(Token = "0x6001D80")]
	[Cpp2IlInjected.Address(RVA = "0x550A50", Offset = "0x54FA50", VA = "0x180550A50")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D81")]
	[Cpp2IlInjected.Address(RVA = "0x550E70", Offset = "0x54FE70", VA = "0x180550E70")]
	public AudioSwap()
	{
	}
}
