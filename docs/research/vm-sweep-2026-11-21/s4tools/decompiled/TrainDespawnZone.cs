using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000108")]
[RequireComponent(typeof(BoxCollider))]
public class TrainDespawnZone : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x6000559")]
	[Cpp2IlInjected.Address(RVA = "0x54D4D0", Offset = "0x54C4D0", VA = "0x18054D4D0")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600055A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public TrainDespawnZone()
	{
	}
}
