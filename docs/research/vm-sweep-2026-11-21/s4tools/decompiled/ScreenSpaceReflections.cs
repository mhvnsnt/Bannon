using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Experimental.Rendering;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

[Cpp2IlInjected.Token(Token = "0x20001B5")]
public class ScreenSpaceReflections : ScriptableRendererFeature
{
	[Cpp2IlInjected.Token(Token = "0x20001B6")]
	public enum ScreenSpaceReflectionPreset
	{
		[Cpp2IlInjected.Token(Token = "0x4000735")]
		Lower,
		[Cpp2IlInjected.Token(Token = "0x4000736")]
		Low,
		[Cpp2IlInjected.Token(Token = "0x4000737")]
		Medium,
		[Cpp2IlInjected.Token(Token = "0x4000738")]
		High,
		[Cpp2IlInjected.Token(Token = "0x4000739")]
		Higher,
		[Cpp2IlInjected.Token(Token = "0x400073A")]
		Ultra,
		[Cpp2IlInjected.Token(Token = "0x400073B")]
		Overkill,
		[Cpp2IlInjected.Token(Token = "0x400073C")]
		Custom
	}

	[Cpp2IlInjected.Token(Token = "0x20001B7")]
	public enum ScreenSpaceReflectionResolution
	{
		[Cpp2IlInjected.Token(Token = "0x400073E")]
		Downsampled,
		[Cpp2IlInjected.Token(Token = "0x400073F")]
		FullSize,
		[Cpp2IlInjected.Token(Token = "0x4000740")]
		Supersampled
	}

	[Cpp2IlInjected.Token(Token = "0x20001B8")]
	public class RenderGBuffer : ScriptableRenderPass
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
		[Cpp2IlInjected.Token(Token = "0x4000741")]
		private ProfilingSampler m_ProfilingSampler;

		[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
		[Cpp2IlInjected.Token(Token = "0x4000742")]
		private FilteringSettings m_FilteringSettings;

		[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
		[Cpp2IlInjected.Token(Token = "0x4000743")]
		private List<ShaderTagId> m_ShaderTagIdList;

		[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
		[Cpp2IlInjected.Token(Token = "0x4000744")]
		private RenderTargetHandle m_DepthTexture;

		[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
		[Cpp2IlInjected.Token(Token = "0x4000745")]
		private RenderTargetHandle[] m_GBufferHandles;

		[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
		[Cpp2IlInjected.Token(Token = "0x4000746")]
		private RenderTargetIdentifier[] m_GBufferIdentifiers;

		[Cpp2IlInjected.Token(Token = "0x60008FC")]
		[Cpp2IlInjected.Address(RVA = "0x741320", Offset = "0x740320", VA = "0x180741320")]
		public RenderGBuffer()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008FD")]
		[Cpp2IlInjected.Address(RVA = "0x7417D0", Offset = "0x7407D0", VA = "0x1807417D0", Slot = "6")]
		public override void Configure(CommandBuffer cmd, RenderTextureDescriptor cameraTextureDescriptor)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008FE")]
		[Cpp2IlInjected.Address(RVA = "0x741A80", Offset = "0x740A80", VA = "0x180741A80", Slot = "9")]
		public override void Execute(ScriptableRenderContext context, RenderingData renderingData)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60008FF")]
		[Cpp2IlInjected.Address(RVA = "0x741F20", Offset = "0x740F20", VA = "0x180741F20", Slot = "7")]
		public override void OnCameraCleanup(CommandBuffer cmd)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20001B9")]
	public class RenderReflections : ScriptableRenderPass
	{
		[Cpp2IlInjected.Token(Token = "0x20001BA")]
		public struct QualitySettings
		{
			[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
			[Cpp2IlInjected.Token(Token = "0x400075B")]
			public int maximumIterationCount;

			[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
			[Cpp2IlInjected.Token(Token = "0x400075C")]
			public float thickness;

			[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
			[Cpp2IlInjected.Token(Token = "0x400075D")]
			public ScreenSpaceReflectionResolution downsampling;
		}

		[Cpp2IlInjected.Token(Token = "0x20001BB")]
		private enum Pass
		{
			[Cpp2IlInjected.Token(Token = "0x400075F")]
			Test,
			[Cpp2IlInjected.Token(Token = "0x4000760")]
			Resolve,
			[Cpp2IlInjected.Token(Token = "0x4000761")]
			Reproject,
			[Cpp2IlInjected.Token(Token = "0x4000762")]
			Composite
		}

		[Cpp2IlInjected.Token(Token = "0x20001BC")]
		private class ShaderIds
		{
			[Cpp2IlInjected.Token(Token = "0x4000763")]
			internal static readonly int SSRResolveTemp;

			[Cpp2IlInjected.Token(Token = "0x4000764")]
			internal static readonly int NoiseId;

			[Cpp2IlInjected.Token(Token = "0x4000765")]
			internal static readonly int Test;

			[Cpp2IlInjected.Token(Token = "0x4000766")]
			internal static readonly int Resolve;

			[Cpp2IlInjected.Token(Token = "0x4000767")]
			internal static readonly int MainTex;

			[Cpp2IlInjected.Token(Token = "0x4000768")]
			internal static readonly int History;

			[Cpp2IlInjected.Token(Token = "0x4000769")]
			internal static readonly int ViewMatrix;

			[Cpp2IlInjected.Token(Token = "0x400076A")]
			internal static readonly int InverseViewMatrix;

			[Cpp2IlInjected.Token(Token = "0x400076B")]
			internal static readonly int InverseProjectionMatrix;

			[Cpp2IlInjected.Token(Token = "0x400076C")]
			internal static readonly int ScreenSpaceProjectionMatrix;

			[Cpp2IlInjected.Token(Token = "0x400076D")]
			internal static readonly int Params;

			[Cpp2IlInjected.Token(Token = "0x400076E")]
			internal static readonly int Params2;

			[Cpp2IlInjected.Token(Token = "0x6000905")]
			[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
			public ShaderIds()
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x4000747")]
		public static readonly QualitySettings[] QualityPresets;

		[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
		[Cpp2IlInjected.Token(Token = "0x4000748")]
		private ProfilingSampler m_ProfilingSampler;

		[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
		[Cpp2IlInjected.Token(Token = "0x4000749")]
		private RenderTargetHandle m_GBufferColor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
		[Cpp2IlInjected.Token(Token = "0x400074A")]
		private RenderTargetHandle m_GBufferNormalsWS_Smoothness;

		[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
		[Cpp2IlInjected.Token(Token = "0x400074B")]
		private RenderTexture m_Resolve;

		[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
		[Cpp2IlInjected.Token(Token = "0x400074C")]
		private RenderTexture m_History;

		[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
		[Cpp2IlInjected.Token(Token = "0x400074D")]
		private int[] m_MipIDs;

		[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
		[Cpp2IlInjected.Token(Token = "0x400074E")]
		private Material m_ScreenSpaceReflectionMaterial;

		[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
		[Cpp2IlInjected.Token(Token = "0x400074F")]
		private ComputeShader m_GuassianDownsample;

		[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
		[Cpp2IlInjected.Token(Token = "0x4000750")]
		private Texture2D m_BlueNoise256;

		[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
		[Cpp2IlInjected.Token(Token = "0x4000751")]
		private RenderTargetIdentifier m_Source;

		[Cpp2IlInjected.FieldOffset(Offset = "0x198")]
		[Cpp2IlInjected.Token(Token = "0x4000752")]
		private RenderTargetHandle m_OpaqueColor;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1C8")]
		[Cpp2IlInjected.Token(Token = "0x4000753")]
		private Material m_BlitMaterial;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1D0")]
		[Cpp2IlInjected.Token(Token = "0x4000754")]
		private bool m_ResetHistory;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1D4")]
		[Cpp2IlInjected.Token(Token = "0x4000755")]
		private QualitySettings m_settings;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1E0")]
		[Cpp2IlInjected.Token(Token = "0x4000756")]
		private float m_MaximumMarchDistance;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1E4")]
		[Cpp2IlInjected.Token(Token = "0x4000757")]
		private float m_Vignette;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1E8")]
		[Cpp2IlInjected.Token(Token = "0x4000758")]
		private float m_DistanceFade;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1EC")]
		[Cpp2IlInjected.Token(Token = "0x4000759")]
		private readonly GraphicsFormat ReflectionsGraphicsFormat;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1F0")]
		[Cpp2IlInjected.Token(Token = "0x400075A")]
		private readonly RenderTextureFormat ReflectionsTextureFormat;

		[Cpp2IlInjected.Token(Token = "0x6000900")]
		[Cpp2IlInjected.Address(RVA = "0x742030", Offset = "0x741030", VA = "0x180742030")]
		public RenderReflections(Material screenSpaceReflectionShader, ComputeShader guassianDownsample, Texture2D blueNoises256)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000901")]
		[Cpp2IlInjected.Address(RVA = "0x742190", Offset = "0x741190", VA = "0x180742190")]
		internal void CheckRT(RenderTexture rt, int width, int height, FilterMode filterMode, bool useMipMap, RenderTextureFormat format)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000902")]
		[Cpp2IlInjected.Address(RVA = "0x742620", Offset = "0x741620", VA = "0x180742620")]
		public void Setup(RenderTargetIdentifier source, QualitySettings settings, float maximumMarchDistance, float vignette, float distanceFade)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000903")]
		[Cpp2IlInjected.Address(RVA = "0x742690", Offset = "0x741690", VA = "0x180742690", Slot = "9")]
		public override void Execute(ScriptableRenderContext context, RenderingData renderingData)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000728")]
	[Tooltip("Choose a quality preset, or use \"Custom\" to create your own custom preset. Don't use a preset higher than \"Medium\" if you desire good performance on consoles.")]
	public ScreenSpaceReflectionPreset preset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000729")]
	[Tooltip("Maximum number of steps in the raymarching pass. Higher values mean more reflections.")]
	[Range(0f, 256f)]
	public int maximumIterationCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400072A")]
	[Tooltip("Changes the size of the SSR buffer. Downsample it to maximize performances or supersample it for higher quality results with reduced performance.")]
	public ScreenSpaceReflectionResolution resolution;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x400072B")]
	[Range(1f, 64f)]
	[Tooltip("Ray thickness. Lower values are more expensive but allow the effect to detect smaller details.")]
	public float thickness;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400072C")]
	[Tooltip("Maximum distance to traverse after which it will stop drawing reflections.")]
	public float maximumMarchDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x400072D")]
	[Tooltip("Fades reflections close to the near planes.")]
	[Range(0f, 1f)]
	public float distanceFade;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400072E")]
	[Range(0f, 1f)]
	[Tooltip("Fades reflections close to the screen edges.")]
	public float vignette;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400072F")]
	public Texture2D blueNoise256;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000730")]
	public Material ScreenSpaceReflectionsMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000731")]
	public ComputeShader GaussianDownsample;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000732")]
	private RenderGBuffer m_RenderGBufferPass;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000733")]
	private RenderReflections m_RenderReflectionsPass;

	[Cpp2IlInjected.Token(Token = "0x60008F9")]
	[Cpp2IlInjected.Address(RVA = "0x740F30", Offset = "0x73FF30", VA = "0x180740F30", Slot = "7")]
	public override void AddRenderPasses(ScriptableRenderer renderer, RenderingData renderingData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008FA")]
	[Cpp2IlInjected.Address(RVA = "0x741110", Offset = "0x740110", VA = "0x180741110", Slot = "5")]
	public override void Create()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008FB")]
	[Cpp2IlInjected.Address(RVA = "0x7412E0", Offset = "0x7402E0", VA = "0x1807412E0")]
	public ScreenSpaceReflections()
	{
	}
}
