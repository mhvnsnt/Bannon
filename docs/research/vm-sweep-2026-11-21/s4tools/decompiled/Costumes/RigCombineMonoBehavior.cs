using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004DB")]
public class RigCombineMonoBehavior : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001954")]
	public GameObject ParentGameObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001955")]
	public GameObject[] GameObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001956")]
	public bool Run;

	[Cpp2IlInjected.FieldOffset(Offset = "0x29")]
	[Cpp2IlInjected.Token(Token = "0x4001957")]
	public bool ColapsJoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2A")]
	[Cpp2IlInjected.Token(Token = "0x4001958")]
	public bool ReduceMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001959")]
	public RemoveUnseenMesh RemoveUnseenMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400195A")]
	private readonly RigCombine _rigCombine;

	[Cpp2IlInjected.Token(Token = "0x6001B6B")]
	[Cpp2IlInjected.Address(RVA = "0x4FEA30", Offset = "0x4FDA30", VA = "0x1804FEA30")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B6C")]
	[Cpp2IlInjected.Address(RVA = "0x4FEB60", Offset = "0x4FDB60", VA = "0x1804FEB60")]
	public RigCombineMonoBehavior()
	{
	}
}
