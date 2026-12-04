using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

[Cpp2IlInjected.Token(Token = "0x20001AE")]
public class KawaseBlur : ScriptableRendererFeature
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20001AF")]
	public class KawaseBlurSettings
	{
		[Cpp2IlInjected.Token(Token = "0x20001B0")]
		public enum BlurSize
		{
			[Cpp2IlInjected.Token(Token = "0x40006F4")]
			VerySmall,
			[Cpp2IlInjected.Token(Token = "0x40006F5")]
			Small,
			[Cpp2IlInjected.Token(Token = "0x40006F6")]
			Medium,
			[Cpp2IlInjected.Token(Token = "0x40006F7")]
			Large,
			[Cpp2IlInjected.Token(Token = "0x40006F8")]
			VeryLarge,
			[Cpp2IlInjected.Token(Token = "0x40006F9")]
			Extreme
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40006EC")]
		public RenderPassEvent renderPassEvent;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40006ED")]
		public Material blurMaterial;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40006EE")]
		public Material blurCompositeMaterial;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40006EF")]
		public BlurSize blurSize;

		[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
		[Cpp2IlInjected.Token(Token = "0x40006F0")]
		[Range(1f, 8f)]
		public int downsample;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40006F1")]
		public bool copyToFramebuffer;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x40006F2")]
		public string targetName;

		[Cpp2IlInjected.Token(Token = "0x60008E3")]
		[Cpp2IlInjected.Address(RVA = "0x73E780", Offset = "0x73D780", VA = "0x18073E780")]
		public KawaseBlurSettings()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20001B1")]
	private class CustomRenderPass : ScriptableRenderPass
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
		[Cpp2IlInjected.Token(Token = "0x40006FA")]
		public Material blurMaterial;

		[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
		[Cpp2IlInjected.Token(Token = "0x40006FB")]
		public Material blurCompositeMaterial;

		[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
		[Cpp2IlInjected.Token(Token = "0x40006FC")]
		public KawaseBlurSettings.BlurSize blurSize;

		[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
		[Cpp2IlInjected.Token(Token = "0x40006FD")]
		public int downsample;

		[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
		[Cpp2IlInjected.Token(Token = "0x40006FE")]
		public bool copyToFramebuffer;

		[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
		[Cpp2IlInjected.Token(Token = "0x40006FF")]
		public string targetName;

		[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
		[Cpp2IlInjected.Token(Token = "0x4000700")]
		private string profilerTag;

		[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
		[Cpp2IlInjected.Token(Token = "0x4000701")]
		private float blurAmount;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10C")]
		[Cpp2IlInjected.Token(Token = "0x4000702")]
		private int tmpId1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
		[Cpp2IlInjected.Token(Token = "0x4000703")]
		private int tmpId2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x114")]
		[Cpp2IlInjected.Token(Token = "0x4000704")]
		private readonly int idOffset;

		[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
		[Cpp2IlInjected.Token(Token = "0x4000705")]
		private readonly int idAlpha;

		[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
		[Cpp2IlInjected.Token(Token = "0x4000706")]
		private RenderTargetIdentifier tmpRT1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
		[Cpp2IlInjected.Token(Token = "0x4000707")]
		private RenderTargetIdentifier tmpRT2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
		[Cpp2IlInjected.Token(Token = "0x4000708")]
		private readonly float[] FilterSizeVerySmall;

		[Cpp2IlInjected.FieldOffset(Offset = "0x178")]
		[Cpp2IlInjected.Token(Token = "0x4000709")]
		private readonly float[] FilterSizeSmall;

		[Cpp2IlInjected.FieldOffset(Offset = "0x180")]
		[Cpp2IlInjected.Token(Token = "0x400070A")]
		private readonly float[] FilterSizeMedium;

		[Cpp2IlInjected.FieldOffset(Offset = "0x188")]
		[Cpp2IlInjected.Token(Token = "0x400070B")]
		private readonly float[] FilterSizeLarge;

		[Cpp2IlInjected.FieldOffset(Offset = "0x190")]
		[Cpp2IlInjected.Token(Token = "0x400070C")]
		private readonly float[] FilterSizeVeryLarge;

		[Cpp2IlInjected.FieldOffset(Offset = "0x198")]
		[Cpp2IlInjected.Token(Token = "0x400070D")]
		private readonly float[] FilterSizeExtreme;

		[Cpp2IlInjected.Token(Token = "0x170000D7")]
		private RenderTargetIdentifier source
		{
			[Cpp2IlInjected.Token(Token = "0x60008E4")]
			[Cpp2IlInjected.Address(RVA = "0x73E7D0", Offset = "0x73D7D0", VA = "0x18073E7D0")]
			[CompilerGenerated]
			get
			{
				return default(RenderTargetIdentifier);
			}
			[Cpp2IlInjected.Token(Token = "0x60008E5")]
			[Cpp2IlInjected.Address(RVA = "0x73E800", Offset = "0x73D800", VA = "0x18073E800")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60008E6")]
		[Cpp2IlInjected.Address(RVA = "0x73E830", Offset = "0x73D830", VA = "0x18073E830")]
		public void Setup(RenderTargetIdentifier source, float blurAmount)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008E7")]
		[Cpp2IlInjected.Address(RVA = "0x73E860", Offset = "0x73D860", VA = "0x18073E860")]
		public CustomRenderPass(string profilerTag)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008E8")]
		[Cpp2IlInjected.Address(RVA = "0x73EAC0", Offset = "0x73DAC0", VA = "0x18073EAC0", Slot = "6")]
		public override void Configure(CommandBuffer cmd, RenderTextureDescriptor cameraTextureDescriptor)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008E9")]
		[Cpp2IlInjected.Address(RVA = "0x73EDC0", Offset = "0x73DDC0", VA = "0x18073EDC0", Slot = "9")]
		public override void Execute(ScriptableRenderContext context, RenderingData renderingData)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40006E6")]
	public KawaseBlurSettings settings;

	[Cpp2IlInjected.Token(Token = "0x40006E7")]
	public static Action<bool> OnBlurSet;

	[Cpp2IlInjected.Token(Token = "0x40006E8")]
	public static bool enableBlur;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40006EB")]
	private CustomRenderPass scriptablePass;

	[Cpp2IlInjected.Token(Token = "0x170000D4")]
	public static bool EnableBlur
	{
		[Cpp2IlInjected.Token(Token = "0x60008DA")]
		[Cpp2IlInjected.Address(RVA = "0x73E130", Offset = "0x73D130", VA = "0x18073E130")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60008DB")]
		[Cpp2IlInjected.Address(RVA = "0x73E170", Offset = "0x73D170", VA = "0x18073E170")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000D5")]
	public static float BlurAmount
	{
		[Cpp2IlInjected.Token(Token = "0x60008DC")]
		[Cpp2IlInjected.Address(RVA = "0x73E1E0", Offset = "0x73D1E0", VA = "0x18073E1E0")]
		[CompilerGenerated]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x60008DD")]
		[Cpp2IlInjected.Address(RVA = "0x73E220", Offset = "0x73D220", VA = "0x18073E220")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000D6")]
	public static Camera BlurCamera
	{
		[Cpp2IlInjected.Token(Token = "0x60008DE")]
		[Cpp2IlInjected.Address(RVA = "0x73E270", Offset = "0x73D270", VA = "0x18073E270")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60008DF")]
		[Cpp2IlInjected.Address(RVA = "0x73E2B0", Offset = "0x73D2B0", VA = "0x18073E2B0")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60008E0")]
	[Cpp2IlInjected.Address(RVA = "0x73E2F0", Offset = "0x73D2F0", VA = "0x18073E2F0", Slot = "5")]
	public override void Create()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008E1")]
	[Cpp2IlInjected.Address(RVA = "0x73E430", Offset = "0x73D430", VA = "0x18073E430", Slot = "7")]
	public override void AddRenderPasses(ScriptableRenderer renderer, RenderingData renderingData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008E2")]
	[Cpp2IlInjected.Address(RVA = "0x73E6E0", Offset = "0x73D6E0", VA = "0x18073E6E0")]
	public KawaseBlur()
	{
	}
}
