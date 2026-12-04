using Cpp2IlInjected;
using UnityEngine;

namespace GB.Platform.Utils;

[Cpp2IlInjected.Token(Token = "0x2000557")]
public class BeastPin : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001BBC")]
	private Transform[] _startingPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001BBD")]
	private Vector3[] _PosPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001BBE")]
	private Quaternion[] _RotPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001BBF")]
	private Vector3[] _ScaPoint;

	[Cpp2IlInjected.Token(Token = "0x6001EE3")]
	[Cpp2IlInjected.Address(RVA = "0x56C4A0", Offset = "0x56B4A0", VA = "0x18056C4A0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EE4")]
	[Cpp2IlInjected.Address(RVA = "0x56C7C0", Offset = "0x56B7C0", VA = "0x18056C7C0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EE5")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BeastPin()
	{
	}
}
