using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000DB")]
public class CMTrackingInfo : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20000DC")]
	public enum trackType
	{
		[Cpp2IlInjected.Token(Token = "0x400032F")]
		Gang,
		[Cpp2IlInjected.Token(Token = "0x4000330")]
		AllLiving,
		[Cpp2IlInjected.Token(Token = "0x4000331")]
		All
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400032A")]
	public trackType TrackingType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400032B")]
	public int GangID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400032C")]
	private Vector3 velocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x400032D")]
	public bool AllowRefresh;

	[Cpp2IlInjected.Token(Token = "0x6000464")]
	[Cpp2IlInjected.Address(RVA = "0x537780", Offset = "0x536780", VA = "0x180537780")]
	public CMTrackingInfo()
	{
	}
}
