using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Rendering;

namespace UnityEditor.PostProcessing;

[Cpp2IlInjected.Token(Token = "0x200031E")]
public class GraphicsSettings : ScriptableObject
{
	[Cpp2IlInjected.Token(Token = "0x200031F")]
	public enum TextureQualitySetting
	{
		[Cpp2IlInjected.Token(Token = "0x400113D")]
		Low,
		[Cpp2IlInjected.Token(Token = "0x400113E")]
		Medium,
		[Cpp2IlInjected.Token(Token = "0x400113F")]
		High
	}

	[Cpp2IlInjected.Token(Token = "0x2000320")]
	public enum URPAntialiasingSetting
	{
		[Cpp2IlInjected.Token(Token = "0x4001141")]
		Off,
		[Cpp2IlInjected.Token(Token = "0x4001142")]
		FXAA,
		[Cpp2IlInjected.Token(Token = "0x4001143")]
		SMAALow,
		[Cpp2IlInjected.Token(Token = "0x4001144")]
		SMAAMedium,
		[Cpp2IlInjected.Token(Token = "0x4001145")]
		SMAAHigh
	}

	[Cpp2IlInjected.Token(Token = "0x2000321")]
	public enum ShadowSetting
	{
		[Cpp2IlInjected.Token(Token = "0x4001147")]
		Off,
		[Cpp2IlInjected.Token(Token = "0x4001148")]
		Lowest,
		[Cpp2IlInjected.Token(Token = "0x4001149")]
		Low,
		[Cpp2IlInjected.Token(Token = "0x400114A")]
		Medium,
		[Cpp2IlInjected.Token(Token = "0x400114B")]
		High
	}

	[Cpp2IlInjected.Token(Token = "0x2000322")]
	public enum ScreenSpaceReflectionSetting
	{
		[Cpp2IlInjected.Token(Token = "0x400114D")]
		Off,
		[Cpp2IlInjected.Token(Token = "0x400114E")]
		Low,
		[Cpp2IlInjected.Token(Token = "0x400114F")]
		High
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400112F")]
	public TextureQualitySetting TextureQuality;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001130")]
	public bool AnisotropicFiltering;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001131")]
	public URPAntialiasingSetting PostAntialiasing;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001132")]
	public bool VSync;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001133")]
	public int FramerateCap;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4001134")]
	public ShadowSetting Shadows;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001135")]
	public bool AmbientOcclusion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001136")]
	public ScreenSpaceReflectionSetting ScreenSpaceReflection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001137")]
	public bool Grain;

	[Cpp2IlInjected.FieldOffset(Offset = "0x39")]
	[Cpp2IlInjected.Token(Token = "0x4001138")]
	public bool DepthOfField;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3A")]
	[Cpp2IlInjected.Token(Token = "0x4001139")]
	public bool Bloom;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3B")]
	[Cpp2IlInjected.Token(Token = "0x400113A")]
	public bool ChromaticAberration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400113B")]
	public bool Vignette;

	[Cpp2IlInjected.Token(Token = "0x6000FEB")]
	[Cpp2IlInjected.Address(RVA = "0x41C000", Offset = "0x41B000", VA = "0x18041C000")]
	public static bool operator ==(GraphicsSettings a, GraphicsSettings b)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FEC")]
	[Cpp2IlInjected.Address(RVA = "0x41C0D0", Offset = "0x41B0D0", VA = "0x18041C0D0")]
	public static bool operator !=(GraphicsSettings a, GraphicsSettings b)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FED")]
	[Cpp2IlInjected.Address(RVA = "0x41C1A0", Offset = "0x41B1A0", VA = "0x18041C1A0", Slot = "0")]
	public override bool Equals(object other)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FEE")]
	[Cpp2IlInjected.Address(RVA = "0x41C2F0", Offset = "0x41B2F0", VA = "0x18041C2F0")]
	public VolumeProfile GetPostProcessingProfile()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000FEF")]
	[Cpp2IlInjected.Address(RVA = "0x41C710", Offset = "0x41B710", VA = "0x18041C710", Slot = "2")]
	public override int GetHashCode()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FF0")]
	[Cpp2IlInjected.Address(RVA = "0x41C820", Offset = "0x41B820", VA = "0x18041C820")]
	public GraphicsSettings()
	{
	}
}
