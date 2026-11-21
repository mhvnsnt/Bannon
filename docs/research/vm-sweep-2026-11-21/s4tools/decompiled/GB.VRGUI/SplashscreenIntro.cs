using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.XR;

namespace GB.VRGUI;

[Cpp2IlInjected.Token(Token = "0x200059A")]
public class SplashscreenIntro : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200059B")]
	private enum SplashscreenStates
	{
		[Cpp2IlInjected.Token(Token = "0x4001D1A")]
		Intro,
		[Cpp2IlInjected.Token(Token = "0x4001D1B")]
		WaitToStart,
		[Cpp2IlInjected.Token(Token = "0x4001D1C")]
		WaitToCentreCamera,
		[Cpp2IlInjected.Token(Token = "0x4001D1D")]
		Finished
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001D11")]
	private SplashscreenStates state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001D12")]
	public string levelToload;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001D13")]
	public string introAnimation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001D14")]
	public string startTextAnimation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001D15")]
	public string cameraResetTextAnimation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001D16")]
	private bool playedAnimation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001D17")]
	private Animation animComponent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001D18")]
	private List<InputDevice> _devices;

	[Cpp2IlInjected.Token(Token = "0x6002162")]
	[Cpp2IlInjected.Address(RVA = "0x5A0A10", Offset = "0x59FA10", VA = "0x1805A0A10")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002163")]
	[Cpp2IlInjected.Address(RVA = "0x5A0A50", Offset = "0x59FA50", VA = "0x1805A0A50")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002164")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnAnimationCompleted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002165")]
	[Cpp2IlInjected.Address(RVA = "0x5A1140", Offset = "0x5A0140", VA = "0x1805A1140")]
	public SplashscreenIntro()
	{
	}
}
