using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000284")]
public class CreateVisualizer : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000D2B")]
	public GameObject prefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000D2C")]
	public float maxScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000D2D")]
	private GameObject[] prefabs;

	[Cpp2IlInjected.Token(Token = "0x6000D25")]
	[Cpp2IlInjected.Address(RVA = "0x7B1340", Offset = "0x7B0340", VA = "0x1807B1340")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D26")]
	[Cpp2IlInjected.Address(RVA = "0x7B1A00", Offset = "0x7B0A00", VA = "0x1807B1A00")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D27")]
	[Cpp2IlInjected.Address(RVA = "0x7B1B70", Offset = "0x7B0B70", VA = "0x1807B1B70")]
	public CreateVisualizer()
	{
	}
}
