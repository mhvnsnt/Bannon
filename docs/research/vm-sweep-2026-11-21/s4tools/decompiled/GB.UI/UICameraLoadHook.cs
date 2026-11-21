using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006C5")]
[RequireComponent(typeof(Camera))]
public class UICameraLoadHook : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400227B")]
	private Camera _localCameraRef;

	[Cpp2IlInjected.Token(Token = "0x60028B2")]
	[Cpp2IlInjected.Address(RVA = "0x61BA30", Offset = "0x61AA30", VA = "0x18061BA30")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028B3")]
	[Cpp2IlInjected.Address(RVA = "0x61BB10", Offset = "0x61AB10", VA = "0x18061BB10")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028B4")]
	[Cpp2IlInjected.Address(RVA = "0x61BBD0", Offset = "0x61ABD0", VA = "0x18061BBD0")]
	public void AlertHotLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028B5")]
	[Cpp2IlInjected.Address(RVA = "0x61BE00", Offset = "0x61AE00", VA = "0x18061BE00")]
	private void OnLoadScreenShow()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028B6")]
	[Cpp2IlInjected.Address(RVA = "0x61BF40", Offset = "0x61AF40", VA = "0x18061BF40")]
	private void OnLoadScreenDismiss()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028B7")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public UICameraLoadHook()
	{
	}
}
