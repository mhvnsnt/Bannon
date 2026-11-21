using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002D8")]
public class GeneralAudioData : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000FB0")]
	public AudioClip[] clips;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000FB1")]
	public float minVolumeModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000FB2")]
	public float maxVolumeModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000FB3")]
	public float minPitchModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000FB4")]
	public float maxPitchModifier;

	[Cpp2IlInjected.Token(Token = "0x6000EBE")]
	[Cpp2IlInjected.Address(RVA = "0x7DF4F0", Offset = "0x7DE4F0", VA = "0x1807DF4F0")]
	public AudioDataResult GetClip()
	{
		return default(AudioDataResult);
	}

	[Cpp2IlInjected.Token(Token = "0x6000EBF")]
	[Cpp2IlInjected.Address(RVA = "0x7DF5E0", Offset = "0x7DE5E0", VA = "0x1807DF5E0")]
	public GeneralAudioData()
	{
	}
}
