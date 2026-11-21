using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001FB")]
public class VoiceTag
{
	[Cpp2IlInjected.Token(Token = "0x20001FC")]
	public enum VoiceType
	{
		[Cpp2IlInjected.Token(Token = "0x40008AB")]
		None,
		[Cpp2IlInjected.Token(Token = "0x40008AC")]
		VoiceLaugh,
		[Cpp2IlInjected.Token(Token = "0x40008AD")]
		VoiceKnockout,
		[Cpp2IlInjected.Token(Token = "0x40008AE")]
		VoiceDeath,
		[Cpp2IlInjected.Token(Token = "0x40008AF")]
		VoiceDeathFalling,
		[Cpp2IlInjected.Token(Token = "0x40008B0")]
		VoiceBreak,
		[Cpp2IlInjected.Token(Token = "0x40008B1")]
		VoiceMeh,
		[Cpp2IlInjected.Token(Token = "0x40008B2")]
		VoiceBudBud,
		[Cpp2IlInjected.Token(Token = "0x40008B3")]
		VoiceMungy,
		[Cpp2IlInjected.Token(Token = "0x40008B4")]
		VoiceVert
	}

	[Cpp2IlInjected.Token(Token = "0x20001FD")]
	private struct VoiceTagStruct
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40008B5")]
		public GameObject go;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40008B6")]
		public VoiceType voice;
	}

	[Cpp2IlInjected.Token(Token = "0x40008A9")]
	private static List<VoiceTagStruct> voiceTags;

	[Cpp2IlInjected.Token(Token = "0x6000A44")]
	[Cpp2IlInjected.Address(RVA = "0x75C870", Offset = "0x75B870", VA = "0x18075C870")]
	public static void RemoveVoiceGameObject(GameObject go)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A45")]
	[Cpp2IlInjected.Address(RVA = "0x75CB40", Offset = "0x75BB40", VA = "0x18075CB40")]
	public static void SetVoiceTag(GameObject go, VoiceType type)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A46")]
	[Cpp2IlInjected.Address(RVA = "0x75CEC0", Offset = "0x75BEC0", VA = "0x18075CEC0")]
	public static GameObject GetClosestVoiceTag(Vector3 position, [Out] VoiceType outType)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000A47")]
	[Cpp2IlInjected.Address(RVA = "0x75D100", Offset = "0x75C100", VA = "0x18075D100")]
	public static GameObject GetClosestVoiceTagInFov(Transform onlooker, float maxFov, [Out] VoiceType outType)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000A48")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public VoiceTag()
	{
	}
}
