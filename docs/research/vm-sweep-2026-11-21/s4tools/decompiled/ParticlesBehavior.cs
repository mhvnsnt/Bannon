using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002A2")]
public class ParticlesBehavior : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DDA")]
	private BeatObserver beatObserver;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DDB")]
	private ParticleSystem particleBurst;

	[Cpp2IlInjected.Token(Token = "0x6000DCA")]
	[Cpp2IlInjected.Address(RVA = "0x7B9940", Offset = "0x7B8940", VA = "0x1807B9940")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DCB")]
	[Cpp2IlInjected.Address(RVA = "0x7B99A0", Offset = "0x7B89A0", VA = "0x1807B99A0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DCC")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ParticlesBehavior()
	{
	}
}
