using Cpp2IlInjected;
using UnityEngine;

namespace GB.Utils;

[Cpp2IlInjected.Token(Token = "0x20007E2")]
public class MeshBoundsChanger : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002806")]
	[SerializeField]
	private MeshFilter _meshRend;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002807")]
	[SerializeField]
	private bool _sharedMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
	[Cpp2IlInjected.Token(Token = "0x4002808")]
	[SerializeField]
	private bool _scaleCurrent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002809")]
	[SerializeField]
	private Vector3 _scale;

	[Cpp2IlInjected.Token(Token = "0x600305F")]
	[Cpp2IlInjected.Address(RVA = "0x6D8940", Offset = "0x6D7940", VA = "0x1806D8940")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003060")]
	[Cpp2IlInjected.Address(RVA = "0x6D8EA0", Offset = "0x6D7EA0", VA = "0x1806D8EA0")]
	public MeshBoundsChanger()
	{
	}
}
