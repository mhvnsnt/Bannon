using System;
using Cpp2IlInjected;
using UnityEngine;

namespace Audio;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200037C")]
public class JukeboxTrack
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400143D")]
	public AudioClip aSide;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400143E")]
	public AudioClip bSide;

	[Cpp2IlInjected.Token(Token = "0x6001286")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public JukeboxTrack()
	{
	}
}
