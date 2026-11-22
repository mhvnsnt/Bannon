using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x200063D")]
public class DemoEnabled : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002098")]
	[SerializeField]
	private GameObject[] _enabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002099")]
	[SerializeField]
	private GameObject[] _disabled;

	[Cpp2IlInjected.Token(Token = "0x600261D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600261E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public DemoEnabled()
	{
	}
}
