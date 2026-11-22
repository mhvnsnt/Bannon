using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002D7")]
public struct AudioDataResult
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4000FAD")]
	public AudioClip clip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
	[Cpp2IlInjected.Token(Token = "0x4000FAE")]
	public float volume;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC")]
	[Cpp2IlInjected.Token(Token = "0x4000FAF")]
	public float pitch;

	[Cpp2IlInjected.Token(Token = "0x6000EBD")]
	[Cpp2IlInjected.Address(RVA = "0x7DF400", Offset = "0x7DE400", VA = "0x1807DF400")]
	public static implicit operator bool(AudioDataResult result)
	{
		return default(bool);
	}
}
