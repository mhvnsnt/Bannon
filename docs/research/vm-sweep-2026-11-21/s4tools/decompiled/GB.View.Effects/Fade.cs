using System;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.Effects;

[Cpp2IlInjected.Token(Token = "0x200076F")]
[ExecuteInEditMode]
public class Fade : Effect
{
	[Cpp2IlInjected.Token(Token = "0x2000770")]
	public delegate void OnFadeCreated(Fade fade);

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002609")]
	public Color Color;

	[Cpp2IlInjected.Token(Token = "0x400260A")]
	public static OnFadeCreated onFadeCreatedDel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400260B")]
	private float Amount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400260C")]
	private AnimationCurve _AnimationCurve;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400260D")]
	private AnimFloat _FloatAnim;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400260E")]
	private Material _Material;

	[Cpp2IlInjected.Token(Token = "0x6002D5A")]
	[Cpp2IlInjected.Address(RVA = "0x67C640", Offset = "0x67B640", VA = "0x18067C640")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D5B")]
	[Cpp2IlInjected.Address(RVA = "0x67C680", Offset = "0x67B680", VA = "0x18067C680")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D5C")]
	[Cpp2IlInjected.Address(RVA = "0x67C780", Offset = "0x67B780", VA = "0x18067C780")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D5D")]
	[Cpp2IlInjected.Address(RVA = "0x67C7D0", Offset = "0x67B7D0", VA = "0x18067C7D0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D5E")]
	[Cpp2IlInjected.Address(RVA = "0x67C8D0", Offset = "0x67B8D0", VA = "0x18067C8D0")]
	public void ForceFadeToValue(float val)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D5F")]
	[Cpp2IlInjected.Address(RVA = "0x67C950", Offset = "0x67B950", VA = "0x18067C950")]
	private void OnRenderImage(RenderTexture source, RenderTexture destination)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D60")]
	[Cpp2IlInjected.Address(RVA = "0x67CA60", Offset = "0x67BA60", VA = "0x18067CA60", Slot = "5")]
	protected override string GetEffectKey()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002D61")]
	[Cpp2IlInjected.Address(RVA = "0x67CA90", Offset = "0x67BA90", VA = "0x18067CA90", Slot = "4")]
	public override void Play(Action callback, params object[] args)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D62")]
	[Cpp2IlInjected.Address(RVA = "0x67CCC0", Offset = "0x67BCC0", VA = "0x18067CCC0")]
	private void PlayFade(float fadeTime, float from, float to, Action callback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D63")]
	[Cpp2IlInjected.Address(RVA = "0x67CF10", Offset = "0x67BF10", VA = "0x18067CF10")]
	public Fade()
	{
	}
}
