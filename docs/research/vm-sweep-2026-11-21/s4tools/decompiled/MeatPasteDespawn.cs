using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000104")]
[RequireComponent(typeof(BoxCollider))]
public class MeatPasteDespawn : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x6000543")]
	[Cpp2IlInjected.Address(RVA = "0x54C520", Offset = "0x54B520", VA = "0x18054C520")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000544")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public MeatPasteDespawn()
	{
	}
}
