using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000203")]
[AddComponentMenu("Image Effects/Sonic Ether/SESSAO")]
[ExecuteInEditMode]
[RequireComponent(typeof(Camera))]
public class SESSAO : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40008BF")]
	private Material material;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40008C0")]
	public bool visualizeSSAO;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40008C1")]
	private Texture2D ditherTexture;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40008C2")]
	private Texture2D ditherTextureSmall;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40008C3")]
	private bool skipThisFrame;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40008C4")]
	[Range(0.02f, 5f)]
	public float radius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40008C5")]
	[Range(-0.2f, 0.5f)]
	public float bias;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40008C6")]
	[Range(0.1f, 3f)]
	public float bilateralDepthTolerance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40008C7")]
	[Range(1f, 5f)]
	public float zThickness;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x40008C8")]
	[Range(0.5f, 5f)]
	public float occlusionIntensity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40008C9")]
	[Range(1f, 6f)]
	public float sampleDistributionCurve;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x40008CA")]
	[Range(0f, 1f)]
	public float colorBleedAmount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40008CB")]
	[Range(0.1f, 3f)]
	public float brightnessThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x40008CC")]
	public float drawDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40008CD")]
	public float drawDistanceFadeSize;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x40008CE")]
	public bool reduceSelfBleeding;

	[Cpp2IlInjected.FieldOffset(Offset = "0x65")]
	[Cpp2IlInjected.Token(Token = "0x40008CF")]
	public bool useDownsampling;

	[Cpp2IlInjected.FieldOffset(Offset = "0x66")]
	[Cpp2IlInjected.Token(Token = "0x40008D0")]
	public bool halfSampling;

	[Cpp2IlInjected.FieldOffset(Offset = "0x67")]
	[Cpp2IlInjected.Token(Token = "0x40008D1")]
	public bool preserveDetails;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40008D2")]
	[HideInInspector]
	public Camera attachedCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40008D3")]
	private object initChecker;

	[Cpp2IlInjected.Token(Token = "0x6000A59")]
	[Cpp2IlInjected.Address(RVA = "0x75F0A0", Offset = "0x75E0A0", VA = "0x18075F0A0")]
	private void CheckInit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A5A")]
	[Cpp2IlInjected.Address(RVA = "0x75F0B0", Offset = "0x75E0B0", VA = "0x18075F0B0")]
	private void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A5B")]
	[Cpp2IlInjected.Address(RVA = "0x75F310", Offset = "0x75E310", VA = "0x18075F310")]
	private void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A5C")]
	[Cpp2IlInjected.Address(RVA = "0x75F370", Offset = "0x75E370", VA = "0x18075F370")]
	private void SetupDitherTextureSmall()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A5D")]
	[Cpp2IlInjected.Address(RVA = "0x75F6C0", Offset = "0x75E6C0", VA = "0x18075F6C0")]
	private void SetupDitherTexture()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A5E")]
	[Cpp2IlInjected.Address(RVA = "0x75F0A0", Offset = "0x75E0A0", VA = "0x18075F0A0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A5F")]
	[Cpp2IlInjected.Address(RVA = "0x75F0A0", Offset = "0x75E0A0", VA = "0x18075F0A0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A60")]
	[Cpp2IlInjected.Address(RVA = "0x75F310", Offset = "0x75E310", VA = "0x18075F310")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A61")]
	[Cpp2IlInjected.Address(RVA = "0x75FA10", Offset = "0x75EA10", VA = "0x18075FA10")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A62")]
	[Cpp2IlInjected.Address(RVA = "0x75FA50", Offset = "0x75EA50", VA = "0x18075FA50")]
	[ImageEffectOpaque]
	private void OnRenderImage(RenderTexture source, RenderTexture destination)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A63")]
	[Cpp2IlInjected.Address(RVA = "0x7609C0", Offset = "0x75F9C0", VA = "0x1807609C0")]
	public SESSAO()
	{
	}
}
