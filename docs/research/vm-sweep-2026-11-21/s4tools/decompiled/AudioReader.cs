using System;
using Cpp2IlInjected;
using GB.Utils;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000279")]
public class AudioReader : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200027A")]
	[Flags]
	public enum AudioSourceMask
	{
		[Cpp2IlInjected.Token(Token = "0x4000CF6")]
		ASide = 1,
		[Cpp2IlInjected.Token(Token = "0x4000CF7")]
		BSide = 2,
		[Cpp2IlInjected.Token(Token = "0x4000CF8")]
		Drums = 4
	}

	[Cpp2IlInjected.Token(Token = "0x200027B")]
	public enum AudioBlending
	{
		[Cpp2IlInjected.Token(Token = "0x4000CFA")]
		Additive,
		[Cpp2IlInjected.Token(Token = "0x4000CFB")]
		Multiplicative
	}

	[Cpp2IlInjected.Token(Token = "0x4000CE9")]
	public const int k_sampleCount = 512;

	[Cpp2IlInjected.Token(Token = "0x4000CEA")]
	public const int k_bandCount = 8;

	[Cpp2IlInjected.Token(Token = "0x4000CEB")]
	public static float[] samples;

	[Cpp2IlInjected.Token(Token = "0x4000CEC")]
	public static float[] freqBand;

	[Cpp2IlInjected.Token(Token = "0x4000CED")]
	public static float[] bandBuffer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000CEE")]
	[EnumUtils.EnumFlags]
	public AudioBlending audioBlending;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000CEF")]
	public bool accountForVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1D")]
	[Cpp2IlInjected.Token(Token = "0x4000CF0")]
	public bool _pushSelectedAudioSourceIntoCustom;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000CF1")]
	public AudioSource _customAudioSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000CF2")]
	private float[] bufferDecrease;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000CF3")]
	private float[] tempSamples;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000CF4")]
	private bool hasInitalSamples;

	[Cpp2IlInjected.Token(Token = "0x6000CE5")]
	[Cpp2IlInjected.Address(RVA = "0x7AD830", Offset = "0x7AC830", VA = "0x1807AD830")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CE6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CE7")]
	[Cpp2IlInjected.Address(RVA = "0x7AD900", Offset = "0x7AC900", VA = "0x1807AD900")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CE8")]
	[Cpp2IlInjected.Address(RVA = "0x7ADA80", Offset = "0x7ACA80", VA = "0x1807ADA80")]
	private void GetSpectrumAudioSource()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CE9")]
	[Cpp2IlInjected.Address(RVA = "0x7ADE10", Offset = "0x7ACE10", VA = "0x1807ADE10")]
	private void AccountForVolume(float[] sourceSamples, float volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CEA")]
	[Cpp2IlInjected.Address(RVA = "0x7ADE60", Offset = "0x7ACE60", VA = "0x1807ADE60")]
	private void AddSamples(float[] sourceSamples, float[] addingSamples)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CEB")]
	[Cpp2IlInjected.Address(RVA = "0x7ADF90", Offset = "0x7ACF90", VA = "0x1807ADF90")]
	private bool IsSourceEnabled(AudioSourceMask checkFor, AudioSourceMask checking)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000CEC")]
	[Cpp2IlInjected.Address(RVA = "0x7ADFA0", Offset = "0x7ACFA0", VA = "0x1807ADFA0")]
	private void MakeFrequencyBands()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CED")]
	[Cpp2IlInjected.Address(RVA = "0x7AE110", Offset = "0x7AD110", VA = "0x1807AE110")]
	private void BandBuffer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CEE")]
	[Cpp2IlInjected.Address(RVA = "0x7AE310", Offset = "0x7AD310", VA = "0x1807AE310")]
	public AudioReader()
	{
	}
}
