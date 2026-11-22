using Cpp2IlInjected;
using UnityEngine;

namespace Colorful;

[Cpp2IlInjected.Token(Token = "0x20004E3")]
[ExecuteInEditMode]
[HelpURL("http://www.thomashourdel.com/colorful/doc/blur-effects/gaussian-blur.html")]
[AddComponentMenu("Colorful FX/Blur Effects/Gaussian Blur")]
public class GaussianBlur : BaseEffect
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001974")]
	[Range(0f, 10f)]
	[Tooltip("Amount of blurring pass to apply.")]
	public int Passes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4001975")]
	[Tooltip("Downscales the result for faster processing or heavier blur.")]
	[Range(1f, 16f)]
	public float Downscaling;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001976")]
	[Tooltip("Blending factor.")]
	[Range(0f, 1f)]
	public float Amount;

	[Cpp2IlInjected.Token(Token = "0x6001B94")]
	[Cpp2IlInjected.Address(RVA = "0x500DC0", Offset = "0x4FFDC0", VA = "0x180500DC0", Slot = "6")]
	protected override void OnRenderImage(RenderTexture source, RenderTexture destination)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B95")]
	[Cpp2IlInjected.Address(RVA = "0x500FF0", Offset = "0x4FFFF0", VA = "0x180500FF0", Slot = "7")]
	protected virtual void OnePassBlur(RenderTexture source, RenderTexture destination)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B96")]
	[Cpp2IlInjected.Address(RVA = "0x501250", Offset = "0x500250", VA = "0x180501250", Slot = "8")]
	protected virtual void MultiPassBlur(RenderTexture source, RenderTexture destination)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B97")]
	[Cpp2IlInjected.Address(RVA = "0x5016B0", Offset = "0x5006B0", VA = "0x1805016B0")]
	public GaussianBlur()
	{
	}
}
