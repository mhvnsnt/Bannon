using Cpp2IlInjected;
using UnityEngine;

namespace GB.View;

[Cpp2IlInjected.Token(Token = "0x2000759")]
public class DisableableCameraAnchor : CameraAnchor
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40025AF")]
	[SerializeField]
	private CameraAnchor _fallthrough;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40025B0")]
	[SerializeField]
	private CameraAnchor[] _fallbackPreviousAnchor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40025B1")]
	[SerializeField]
	private CameraAnchor[] _fallbackNextAnchor;

	[Cpp2IlInjected.Token(Token = "0x17000487")]
	public override CameraAnchor PreviousAnchor
	{
		[Cpp2IlInjected.Token(Token = "0x6002CE0")]
		[Cpp2IlInjected.Address(RVA = "0x672D60", Offset = "0x671D60", VA = "0x180672D60", Slot = "4")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000488")]
	public override CameraAnchor NextAnchor
	{
		[Cpp2IlInjected.Token(Token = "0x6002CE1")]
		[Cpp2IlInjected.Address(RVA = "0x672F90", Offset = "0x671F90", VA = "0x180672F90", Slot = "5")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002CE2")]
	[Cpp2IlInjected.Address(RVA = "0x6731C0", Offset = "0x6721C0", VA = "0x1806731C0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CE3")]
	[Cpp2IlInjected.Address(RVA = "0x66FFD0", Offset = "0x66EFD0", VA = "0x18066FFD0")]
	public DisableableCameraAnchor()
	{
	}
}
