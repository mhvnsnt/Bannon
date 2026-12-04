using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000106")]
[RequireComponent(typeof(BoxCollider))]
public class IncineratorDespawn : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x600054D")]
	[Cpp2IlInjected.Address(RVA = "0x54CA10", Offset = "0x54BA10", VA = "0x18054CA10")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600054E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public IncineratorDespawn()
	{
	}
}
