using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

[Cpp2IlInjected.Token(Token = "0x20001B2")]
public class OpaqueSurfaceFogRendererFeature : ScriptableRendererFeature
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20001B3")]
	public struct OpaqueSurfaceFogSettings
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400071A")]
		[ColorUsage(false, true)]
		public Color skyColor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400071B")]
		[ColorUsage(false, true)]
		public Color fogColor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400071C")]
		[Range(0f, 1f)]
		public float fogLightScatterIntensity;

		[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
		[Cpp2IlInjected.Token(Token = "0x400071D")]
		[Min(0.001f)]
		public float skyFogMaxDepth;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400071E")]
		[Min(0.001f)]
		public float skyFogElevation;

		[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
		[Cpp2IlInjected.Token(Token = "0x400071F")]
		[Min(0.001f)]
		public float groundFogMaxDepth;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4000720")]
		public float groundFogElevation;
	}

	[Cpp2IlInjected.Token(Token = "0x20001B4")]
	private class OpaqueSurfaceFogRenderPass : ScriptableRenderPass
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
		[Cpp2IlInjected.Token(Token = "0x4000721")]
		private readonly string profilerTag;

		[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
		[Cpp2IlInjected.Token(Token = "0x4000722")]
		private Material blitMaterial;

		[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
		[Cpp2IlInjected.Token(Token = "0x4000723")]
		private readonly int idViewDirBL;

		[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
		[Cpp2IlInjected.Token(Token = "0x4000724")]
		private readonly int idViewDirBR;

		[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
		[Cpp2IlInjected.Token(Token = "0x4000725")]
		private readonly int idViewDirTL;

		[Cpp2IlInjected.FieldOffset(Offset = "0xF4")]
		[Cpp2IlInjected.Token(Token = "0x4000726")]
		private readonly int idViewDirTR;

		[Cpp2IlInjected.Token(Token = "0x170000D8")]
		private RenderTargetIdentifier Source
		{
			[Cpp2IlInjected.Token(Token = "0x60008F1")]
			[Cpp2IlInjected.Address(RVA = "0x73FF30", Offset = "0x73EF30", VA = "0x18073FF30")]
			[CompilerGenerated]
			get
			{
				return default(RenderTargetIdentifier);
			}
			[Cpp2IlInjected.Token(Token = "0x60008F2")]
			[Cpp2IlInjected.Address(RVA = "0x73FF60", Offset = "0x73EF60", VA = "0x18073FF60")]
			[CompilerGenerated]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60008F3")]
		[Cpp2IlInjected.Address(RVA = "0x73FF90", Offset = "0x73EF90", VA = "0x18073FF90")]
		public OpaqueSurfaceFogRenderPass(string profilerTag)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008F4")]
		[Cpp2IlInjected.Address(RVA = "0x73FF60", Offset = "0x73EF60", VA = "0x18073FF60")]
		public void Setup(RenderTargetIdentifier source)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008F5")]
		[Cpp2IlInjected.Address(RVA = "0x740190", Offset = "0x73F190", VA = "0x180740190", Slot = "9")]
		public override void Execute(ScriptableRenderContext context, RenderingData renderingData)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008F6")]
		[Cpp2IlInjected.Address(RVA = "0x740360", Offset = "0x73F360", VA = "0x180740360")]
		public void InitializeBlitMaterial(Shader blitShader)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008F7")]
		[Cpp2IlInjected.Address(RVA = "0x740430", Offset = "0x73F430", VA = "0x180740430")]
		private void UpdateGlobalShaderProperties(CommandBuffer cmd, RenderingData renderingData)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008F8")]
		[Cpp2IlInjected.Address(RVA = "0x740DF0", Offset = "0x73FDF0", VA = "0x180740DF0")]
		private Vector3 GetWorldViewDirection(float horizontalClipPos, float verticalClipPos, Matrix4x4 inverseVPMatrix, Vector3 cameraWorldPosition, float cameraFarPlaneDistance)
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x400070F")]
	private const string ShaderName = "Hidden/GangBeasts/OpaqueSurfaceFog";

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000710")]
	private readonly int idSkyColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000711")]
	private readonly int idFogColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000712")]
	private readonly int idFogLightScatterIntensity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000713")]
	private readonly int idSkyFogMaxDepth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000714")]
	private readonly int idSkyFogElevation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000715")]
	private readonly int idGroundFogMaxDepth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000716")]
	private readonly int idGroundFogElevation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000717")]
	[SerializeField]
	private OpaqueSurfaceFogSettings opaqueFogSettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000718")]
	[SerializeField]
	private Shader opaqueFogShader;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000719")]
	private OpaqueSurfaceFogRenderPass renderPass;

	[Cpp2IlInjected.Token(Token = "0x60008EA")]
	[Cpp2IlInjected.Address(RVA = "0x73F680", Offset = "0x73E680", VA = "0x18073F680")]
	public void UpdateSettings(OpaqueSurfaceFogSettings settings)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008EB")]
	[Cpp2IlInjected.Address(RVA = "0x73F6B0", Offset = "0x73E6B0", VA = "0x18073F6B0", Slot = "5")]
	public override void Create()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008EC")]
	[Cpp2IlInjected.Address(RVA = "0x73F730", Offset = "0x73E730", VA = "0x18073F730", Slot = "7")]
	public override void AddRenderPasses(ScriptableRenderer renderer, RenderingData renderingData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008ED")]
	[Cpp2IlInjected.Address(RVA = "0x73F810", Offset = "0x73E810", VA = "0x18073F810")]
	private void InitializeRenderPassBlitMaterial()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008EE")]
	[Cpp2IlInjected.Address(RVA = "0x73F9B0", Offset = "0x73E9B0", VA = "0x18073F9B0")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008EF")]
	[Cpp2IlInjected.Address(RVA = "0x73F9C0", Offset = "0x73E9C0", VA = "0x18073F9C0")]
	private void UpdateGlobalShaderProperties()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008F0")]
	[Cpp2IlInjected.Address(RVA = "0x73FC80", Offset = "0x73EC80", VA = "0x18073FC80")]
	public OpaqueSurfaceFogRendererFeature()
	{
	}
}
