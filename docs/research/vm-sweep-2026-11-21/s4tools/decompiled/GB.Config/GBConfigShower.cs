using Cpp2IlInjected;
using TMPro;
using UnityEngine;

namespace GB.Config;

[Cpp2IlInjected.Token(Token = "0x20007D2")]
public class GBConfigShower : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40027E3")]
	[SerializeField]
	private TextMeshProUGUI _text;

	[Cpp2IlInjected.Token(Token = "0x600302B")]
	[Cpp2IlInjected.Address(RVA = "0x6D4B10", Offset = "0x6D3B10", VA = "0x1806D4B10")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600302C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBConfigShower()
	{
	}
}
