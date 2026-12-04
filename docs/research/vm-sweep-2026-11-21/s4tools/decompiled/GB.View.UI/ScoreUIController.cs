using CoreNet.Model;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.UI;

namespace GB.View.UI;

[Cpp2IlInjected.Token(Token = "0x2000762")]
public class ScoreUIController : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40025EB")]
	public Text[] ScoreTexts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40025EC")]
	private NetModel _Model;

	[Cpp2IlInjected.Token(Token = "0x6002D24")]
	[Cpp2IlInjected.Address(RVA = "0x6785A0", Offset = "0x6775A0", VA = "0x1806785A0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D25")]
	[Cpp2IlInjected.Address(RVA = "0x678730", Offset = "0x677730", VA = "0x180678730")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D26")]
	[Cpp2IlInjected.Address(RVA = "0x678880", Offset = "0x677880", VA = "0x180678880")]
	private void OnNetBeastAdded(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D27")]
	[Cpp2IlInjected.Address(RVA = "0x678880", Offset = "0x677880", VA = "0x180678880")]
	private void OnNetBeastUpdated(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D28")]
	[Cpp2IlInjected.Address(RVA = "0x678880", Offset = "0x677880", VA = "0x180678880")]
	private void OnNetBeastRemoved(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D29")]
	[Cpp2IlInjected.Address(RVA = "0x678890", Offset = "0x677890", VA = "0x180678890")]
	private void UpdateUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D2A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ScoreUIController()
	{
	}
}
