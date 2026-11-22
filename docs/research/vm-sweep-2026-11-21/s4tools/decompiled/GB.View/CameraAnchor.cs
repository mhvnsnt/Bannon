using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.View;

[Cpp2IlInjected.Token(Token = "0x2000757")]
public class CameraAnchor : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40025A3")]
	[SerializeField]
	private int _Id;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40025A4")]
	public CameraAnchor PreviousAnchorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40025A5")]
	public CameraAnchor NextAnchorRef;

	[Cpp2IlInjected.Token(Token = "0x40025A6")]
	public static bool alwaysShowGizmos;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40025A7")]
	[SerializeField]
	public List<Renderer> _disableList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40025A8")]
	[SerializeField]
	public bool isDefaultAnchor;

	[Cpp2IlInjected.Token(Token = "0x17000483")]
	public int ID
	{
		[Cpp2IlInjected.Token(Token = "0x6002CC3")]
		[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002CC2")]
		[Cpp2IlInjected.Address(RVA = "0x492180", Offset = "0x491180", VA = "0x180492180")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000484")]
	public virtual CameraAnchor PreviousAnchor
	{
		[Cpp2IlInjected.Token(Token = "0x6002CC4")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0", Slot = "4")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000485")]
	public virtual CameraAnchor NextAnchor
	{
		[Cpp2IlInjected.Token(Token = "0x6002CC5")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0", Slot = "5")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002CC6")]
	[Cpp2IlInjected.Address(RVA = "0x66F570", Offset = "0x66E570", VA = "0x18066F570")]
	public void Set(Transform t)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CC7")]
	[Cpp2IlInjected.Address(RVA = "0x66F7A0", Offset = "0x66E7A0", VA = "0x18066F7A0")]
	public void Set(Vector3 pos, Quaternion rot)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CC8")]
	[Cpp2IlInjected.Address(RVA = "0x66F920", Offset = "0x66E920", VA = "0x18066F920")]
	public static int compareID(CameraAnchor a, CameraAnchor b)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002CC9")]
	[Cpp2IlInjected.Address(RVA = "0x66FDD0", Offset = "0x66EDD0", VA = "0x18066FDD0")]
	public void LeftAnchor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CCA")]
	[Cpp2IlInjected.Address(RVA = "0x66FED0", Offset = "0x66EED0", VA = "0x18066FED0")]
	public void EnterAnchor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CCB")]
	[Cpp2IlInjected.Address(RVA = "0x66FFD0", Offset = "0x66EFD0", VA = "0x18066FFD0")]
	public CameraAnchor()
	{
	}
}
