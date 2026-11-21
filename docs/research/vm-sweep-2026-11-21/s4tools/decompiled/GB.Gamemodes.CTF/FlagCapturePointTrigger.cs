using Cpp2IlInjected;
using UnityEngine;

namespace GB.Gamemodes.CTF;

[Cpp2IlInjected.Token(Token = "0x20005D7")]
public class FlagCapturePointTrigger : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001E3A")]
	[SerializeField]
	private FlagCapturePoint flagCP;

	[Cpp2IlInjected.Token(Token = "0x60022B0")]
	[Cpp2IlInjected.Address(RVA = "0x5B42B0", Offset = "0x5B32B0", VA = "0x1805B42B0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022B1")]
	[Cpp2IlInjected.Address(RVA = "0x5B4450", Offset = "0x5B3450", VA = "0x1805B4450")]
	public void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022B2")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public FlagCapturePointTrigger()
	{
	}
}
