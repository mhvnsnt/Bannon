using CoreNet.Utils;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Utils.Spawn;

[Cpp2IlInjected.Token(Token = "0x2000839")]
public class GBSpawnCircle : GBMultiSpawnPoint
{
	[Cpp2IlInjected.Token(Token = "0x200083A")]
	private enum StartPoint
	{
		[Cpp2IlInjected.Token(Token = "0x4002966")]
		Round,
		[Cpp2IlInjected.Token(Token = "0x4002967")]
		Random,
		[Cpp2IlInjected.Token(Token = "0x4002968")]
		Out
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400295B")]
	private bool _setup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x400295C")]
	private int _size;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400295D")]
	[SerializeField]
	private bool _lookIn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x400295E")]
	[SerializeField]
	private float _raduis;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400295F")]
	[Range(0f, 1f)]
	[SerializeField]
	private float _segment;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4002960")]
	[SerializeField]
	private int _maxSize;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002961")]
	[SerializeField]
	private StartPoint _startPointType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4002962")]
	private Vector3 _offset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002963")]
	private float _rotationSet;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4002964")]
	private int _startPointIndex;

	[Cpp2IlInjected.Token(Token = "0x17000520")]
	public override int Size
	{
		[Cpp2IlInjected.Token(Token = "0x6003253")]
		[Cpp2IlInjected.Address(RVA = "0x4E3850", Offset = "0x4E2850", VA = "0x1804E3850", Slot = "14")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000521")]
	public override bool Locked
	{
		[Cpp2IlInjected.Token(Token = "0x6003254")]
		[Cpp2IlInjected.Address(RVA = "0x6F6880", Offset = "0x6F5880", VA = "0x1806F6880", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003255")]
	[Cpp2IlInjected.Address(RVA = "0x6F6890", Offset = "0x6F5890", VA = "0x1806F6890", Slot = "18")]
	public override void Use(SpawnParams param)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003256")]
	[Cpp2IlInjected.Address(RVA = "0x6F6A90", Offset = "0x6F5A90", VA = "0x1806F6A90")]
	private void Setup(int size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003257")]
	[Cpp2IlInjected.Address(RVA = "0x6F6BF0", Offset = "0x6F5BF0", VA = "0x1806F6BF0")]
	private int UseIndexAt(int i)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6003258")]
	[Cpp2IlInjected.Address(RVA = "0x6F6C20", Offset = "0x6F5C20", VA = "0x1806F6C20", Slot = "19")]
	protected override Vector3 ResultingPosition(int i)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6003259")]
	[Cpp2IlInjected.Address(RVA = "0x6F6F20", Offset = "0x6F5F20", VA = "0x1806F6F20", Slot = "20")]
	protected override Quaternion ResultingRotation(int i)
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x600325A")]
	[Cpp2IlInjected.Address(RVA = "0x6F71C0", Offset = "0x6F61C0", VA = "0x1806F71C0")]
	public GBSpawnCircle()
	{
	}
}
