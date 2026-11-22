using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000FA")]
public class DebugManager : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20000FB")]
	private enum Adjustment
	{
		[Cpp2IlInjected.Token(Token = "0x40003E6")]
		Down,
		[Cpp2IlInjected.Token(Token = "0x40003E7")]
		Up,
		[Cpp2IlInjected.Token(Token = "0x40003E8")]
		Reset
	}

	[Cpp2IlInjected.Token(Token = "0x20000FC")]
	private enum Scale
	{
		[Cpp2IlInjected.Token(Token = "0x40003EA")]
		Small,
		[Cpp2IlInjected.Token(Token = "0x40003EB")]
		Medium,
		[Cpp2IlInjected.Token(Token = "0x40003EC")]
		Large
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40003DE")]
	public GameObject[] prefabObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40003DF")]
	public GameObject smallActorPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40003E0")]
	public GameObject mediumActorPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40003E1")]
	public GameObject largeActorPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40003E2")]
	[HideInInspector]
	public bool showDebugView;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40003E3")]
	private GlobalManager globalManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40003E4")]
	private Vector3 prefabSpawnOffset;

	[Cpp2IlInjected.Token(Token = "0x6000528")]
	[Cpp2IlInjected.Address(RVA = "0x549E20", Offset = "0x548E20", VA = "0x180549E20")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000529")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600052A")]
	[Cpp2IlInjected.Address(RVA = "0x549E70", Offset = "0x548E70", VA = "0x180549E70")]
	private Vector3 GetCursorWorldPosition(Vector3 offset)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x600052B")]
	[Cpp2IlInjected.Address(RVA = "0x54A0F0", Offset = "0x5490F0", VA = "0x18054A0F0")]
	private void AdjustTimeScale(Adjustment adjustment)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600052C")]
	[Cpp2IlInjected.Address(RVA = "0x54A230", Offset = "0x549230", VA = "0x18054A230")]
	private void DebugView()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600052D")]
	[Cpp2IlInjected.Address(RVA = "0x54A7A0", Offset = "0x5497A0", VA = "0x18054A7A0")]
	private void SpawnActor(int playerID, Scale scale, bool human)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600052E")]
	[Cpp2IlInjected.Address(RVA = "0x54AA80", Offset = "0x549A80", VA = "0x18054AA80")]
	private void SpawnObject(int objectID, Vector3 offset, bool rotate)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600052F")]
	[Cpp2IlInjected.Address(RVA = "0x54AD40", Offset = "0x549D40", VA = "0x18054AD40")]
	public DebugManager()
	{
	}
}
