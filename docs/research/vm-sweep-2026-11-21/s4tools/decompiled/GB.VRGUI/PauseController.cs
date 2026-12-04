using Cpp2IlInjected;
using UnityEngine;

namespace GB.VRGUI;

[Cpp2IlInjected.Token(Token = "0x2000598")]
public class PauseController : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000599")]
	private struct CameraEffects
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001D0E")]
		private bool setup;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001D0F")]
		private Bloom bloom;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001D10")]
		private SunShafts sunShafts;

		[Cpp2IlInjected.Token(Token = "0x6002160")]
		[Cpp2IlInjected.Address(RVA = "0x5A0880", Offset = "0x59F880", VA = "0x1805A0880")]
		public CameraEffects(Camera mainCam)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002161")]
		[Cpp2IlInjected.Address(RVA = "0x5A0940", Offset = "0x59F940", VA = "0x1805A0940")]
		public void SetCameraEffectsActive(bool active)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001D07")]
	public float zDistanceFromCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001D08")]
	private bool paused;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001D09")]
	private CameraEffects camEffects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001D0A")]
	private Camera mainCam;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001D0B")]
	private int originalLayerMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001D0C")]
	public GameObject menu;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001D0D")]
	public GameObject skydome;

	[Cpp2IlInjected.Token(Token = "0x1700031A")]
	public bool IsPaused
	{
		[Cpp2IlInjected.Token(Token = "0x6002159")]
		[Cpp2IlInjected.Address(RVA = "0x3B51E0", Offset = "0x3B41E0", VA = "0x1803B51E0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600215A")]
	[Cpp2IlInjected.Address(RVA = "0x59FD40", Offset = "0x59ED40", VA = "0x18059FD40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600215B")]
	[Cpp2IlInjected.Address(RVA = "0x59FEC0", Offset = "0x59EEC0", VA = "0x18059FEC0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600215C")]
	[Cpp2IlInjected.Address(RVA = "0x5A0220", Offset = "0x59F220", VA = "0x1805A0220")]
	private void UpdateControlsDisplay()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600215D")]
	[Cpp2IlInjected.Address(RVA = "0x5A0790", Offset = "0x59F790", VA = "0x1805A0790")]
	private void SetPauseItemsActive(bool active)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600215E")]
	[Cpp2IlInjected.Address(RVA = "0x3F6B10", Offset = "0x3F5B10", VA = "0x1803F6B10")]
	public PauseController()
	{
	}
}
