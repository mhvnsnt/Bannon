using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002D9")]
public class PhysicsAudioData : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000FB5")]
	public float enableCooldownDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000FB6")]
	public float softTriggerThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000FB7")]
	public float hardTriggerThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000FB8")]
	public float softImpactVolumeModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000FB9")]
	public float hardImpactVolumeModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000FBA")]
	public float minSoftImpactPitchModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000FBB")]
	public float maxSoftImpactPitchModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000FBC")]
	public float minHardImpactPitchModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000FBD")]
	public float maxHardImpactPitchModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000FBE")]
	public AudioClip[] softDirectImpactSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000FBF")]
	public AudioClip[] hardDirectImpactSound;

	[Cpp2IlInjected.Token(Token = "0x6000EC0")]
	[Cpp2IlInjected.Address(RVA = "0x7DF610", Offset = "0x7DE610", VA = "0x1807DF610")]
	public PhysicsAudioData()
	{
	}
}
