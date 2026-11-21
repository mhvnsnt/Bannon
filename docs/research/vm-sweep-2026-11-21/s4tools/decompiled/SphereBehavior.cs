using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002A3")]
public class SphereBehavior : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DDC")]
	public Vector3[] beatPositions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DDD")]
	private BeatObserver beatObserver;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000DDE")]
	private int beatCounter;

	[Cpp2IlInjected.Token(Token = "0x6000DCD")]
	[Cpp2IlInjected.Address(RVA = "0x7B9A20", Offset = "0x7B8A20", VA = "0x1807B9A20")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DCE")]
	[Cpp2IlInjected.Address(RVA = "0x7B9A70", Offset = "0x7B8A70", VA = "0x1807B9A70")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DCF")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SphereBehavior()
	{
	}
}
