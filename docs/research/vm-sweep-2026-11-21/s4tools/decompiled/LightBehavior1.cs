using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002A1")]
public class LightBehavior1 : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DD7")]
	public Color[] colorSequence;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DD8")]
	private BeatObserver beatObserver;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000DD9")]
	private int beatCounter;

	[Cpp2IlInjected.Token(Token = "0x6000DC7")]
	[Cpp2IlInjected.Address(RVA = "0x7B97F0", Offset = "0x7B87F0", VA = "0x1807B97F0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DC8")]
	[Cpp2IlInjected.Address(RVA = "0x7B9840", Offset = "0x7B8840", VA = "0x1807B9840")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DC9")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LightBehavior1()
	{
	}
}
