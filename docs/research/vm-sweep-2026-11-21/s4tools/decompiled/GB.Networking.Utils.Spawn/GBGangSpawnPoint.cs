using System;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Utils.Spawn;

[Cpp2IlInjected.Token(Token = "0x2000836")]
public class GBGangSpawnPoint : GBMultiSpawnPoint
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000837")]
	private struct Options
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002958")]
		public Vector3 offset;

		[Cpp2IlInjected.FieldOffset(Offset = "0xC")]
		[Cpp2IlInjected.Token(Token = "0x4002959")]
		public Vector3 rotation;

		[Cpp2IlInjected.Token(Token = "0x600324B")]
		[Cpp2IlInjected.Address(RVA = "0x38C3D0", Offset = "0x38B3D0", VA = "0x18038C3D0")]
		public Options(Vector3 _offset, Vector3 _rotation)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002957")]
	[SerializeField]
	private Options[] _options;

	[Cpp2IlInjected.Token(Token = "0x1700051A")]
	public override bool Locked
	{
		[Cpp2IlInjected.Token(Token = "0x6003246")]
		[Cpp2IlInjected.Address(RVA = "0x6F6130", Offset = "0x6F5130", VA = "0x1806F6130", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700051B")]
	public override int Size
	{
		[Cpp2IlInjected.Token(Token = "0x6003247")]
		[Cpp2IlInjected.Address(RVA = "0x59E690", Offset = "0x59D690", VA = "0x18059E690", Slot = "14")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003248")]
	[Cpp2IlInjected.Address(RVA = "0x6F6160", Offset = "0x6F5160", VA = "0x1806F6160", Slot = "19")]
	protected override Vector3 ResultingPosition(int i)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6003249")]
	[Cpp2IlInjected.Address(RVA = "0x6F63B0", Offset = "0x6F53B0", VA = "0x1806F63B0", Slot = "20")]
	protected override Quaternion ResultingRotation(int i)
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x600324A")]
	[Cpp2IlInjected.Address(RVA = "0x6F66F0", Offset = "0x6F56F0", VA = "0x1806F66F0")]
	public GBGangSpawnPoint()
	{
	}
}
