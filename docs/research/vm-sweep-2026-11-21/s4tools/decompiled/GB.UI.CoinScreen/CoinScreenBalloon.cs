using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.CoinScreen;

[Cpp2IlInjected.Token(Token = "0x200070F")]
public class CoinScreenBalloon : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40023DD")]
	[SerializeField]
	private BalloonState _CachedState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40023DE")]
	public AnimationCurve inflateAnimCurve;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40023DF")]
	private AnimationCurve activeAnimationCurve;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40023E0")]
	public AudioClip InflateAudioClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40023E1")]
	public AudioClip PopAudioClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40023E2")]
	private bool sfxFired;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40023E3")]
	private float _setBaseScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40023E4")]
	private bool _shouldPingPong;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x40023E5")]
	private float _minScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40023E6")]
	private float _scaleDiff;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x40023E7")]
	private float _pingPongSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40023E8")]
	private bool _shouldLinearAnimate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x40023E9")]
	private float _scaleDuration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40023EA")]
	private float _animTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x40023EB")]
	private float _scaleDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40023EC")]
	private bool _shouldRotateAroundY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x40023ED")]
	private float _yRotateSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40023EE")]
	private float _yRotateLength;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x40023EF")]
	private float _scaleCounter;

	[Cpp2IlInjected.Token(Token = "0x6002B00")]
	[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
	public BalloonState GetState()
	{
		return default(BalloonState);
	}

	[Cpp2IlInjected.Token(Token = "0x6002B01")]
	[Cpp2IlInjected.Address(RVA = "0x649370", Offset = "0x648370", VA = "0x180649370")]
	public void SetupState(BalloonState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B02")]
	[Cpp2IlInjected.Address(RVA = "0x649380", Offset = "0x648380", VA = "0x180649380")]
	public void SetupScale(int numEntries)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B03")]
	[Cpp2IlInjected.Address(RVA = "0x649650", Offset = "0x648650", VA = "0x180649650")]
	private void StartAnimating()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B04")]
	[Cpp2IlInjected.Address(RVA = "0x6498C0", Offset = "0x6488C0", VA = "0x1806498C0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B05")]
	[Cpp2IlInjected.Address(RVA = "0x64A020", Offset = "0x649020", VA = "0x18064A020")]
	public CoinScreenBalloon()
	{
	}
}
