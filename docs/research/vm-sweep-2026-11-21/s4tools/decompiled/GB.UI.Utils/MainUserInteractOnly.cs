using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x200073A")]
public class MainUserInteractOnly : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40024F9")]
	[SerializeField]
	private bool _mainWanted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40024FA")]
	[SerializeField]
	private Selectable _selectable;

	[Cpp2IlInjected.Token(Token = "0x6002C32")]
	[Cpp2IlInjected.Address(RVA = "0x663100", Offset = "0x662100", VA = "0x180663100")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C33")]
	[Cpp2IlInjected.Address(RVA = "0x6634E0", Offset = "0x6624E0", VA = "0x1806634E0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C34")]
	[Cpp2IlInjected.Address(RVA = "0x663810", Offset = "0x662810", VA = "0x180663810")]
	private void GBUIInputHandler_OnLastInputChanged(int obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C35")]
	[Cpp2IlInjected.Address(RVA = "0x3D2F10", Offset = "0x3D1F10", VA = "0x1803D2F10")]
	public MainUserInteractOnly()
	{
	}
}
