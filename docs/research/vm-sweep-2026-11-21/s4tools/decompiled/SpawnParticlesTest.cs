using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002E2")]
public class SpawnParticlesTest : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001007")]
	[SerializeField]
	private GameObject dynamicParticles;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001008")]
	[SerializeField]
	private GameObject instancedParticles;

	[Cpp2IlInjected.Token(Token = "0x6000F0F")]
	[Cpp2IlInjected.Address(RVA = "0x4039E0", Offset = "0x4029E0", VA = "0x1804039E0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000F10")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SpawnParticlesTest()
	{
	}
}
