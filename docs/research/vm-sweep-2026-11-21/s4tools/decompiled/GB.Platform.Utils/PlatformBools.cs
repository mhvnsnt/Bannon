using System;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Platform.Utils;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000559")]
public struct PlatformBools
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001BC4")]
	[SerializeField]
	public bool OnNone;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1")]
	[Cpp2IlInjected.Token(Token = "0x4001BC5")]
	[SerializeField]
	public bool OnSteam;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2")]
	[Cpp2IlInjected.Token(Token = "0x4001BC6")]
	[SerializeField]
	public bool OnPS4VR;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3")]
	[Cpp2IlInjected.Token(Token = "0x4001BC7")]
	[SerializeField]
	public bool OnPS4NoneVR;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
	[Cpp2IlInjected.Token(Token = "0x4001BC8")]
	[SerializeField]
	public bool OnOculusVR;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5")]
	[Cpp2IlInjected.Token(Token = "0x4001BC9")]
	[SerializeField]
	public bool OnOculusNoneVR;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6")]
	[Cpp2IlInjected.Token(Token = "0x4001BCA")]
	[SerializeField]
	public bool OnXboxOne;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7")]
	[Cpp2IlInjected.Token(Token = "0x4001BCB")]
	[SerializeField]
	public bool OnSwitch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
	[Cpp2IlInjected.Token(Token = "0x4001BCC")]
	[SerializeField]
	public PlatformOverride OnEditorOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC")]
	[Cpp2IlInjected.Token(Token = "0x4001BCD")]
	[SerializeField]
	public PlatformOverride OnOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001BCE")]
	private int value;

	[Cpp2IlInjected.Token(Token = "0x170002AA")]
	public bool Value
	{
		[Cpp2IlInjected.Token(Token = "0x6001EE7")]
		[Cpp2IlInjected.Address(RVA = "0x56CC10", Offset = "0x56BC10", VA = "0x18056CC10")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001EE6")]
	[Cpp2IlInjected.Address(RVA = "0x56CA10", Offset = "0x56BA10", VA = "0x18056CA10")]
	public void Check()
	{
	}
}
