using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x2000729")]
public class SubUICancelHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40024A2")]
	public Selectable cancelSelection;

	[Cpp2IlInjected.Token(Token = "0x6002BB7")]
	[Cpp2IlInjected.Address(RVA = "0x65B290", Offset = "0x65A290", VA = "0x18065B290")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BB8")]
	[Cpp2IlInjected.Address(RVA = "0x65B310", Offset = "0x65A310", VA = "0x18065B310")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BB9")]
	[Cpp2IlInjected.Address(RVA = "0x65B390", Offset = "0x65A390", VA = "0x18065B390")]
	private void OnCancel(GBUIInputHandler handler, BaseEventData obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BBA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SubUICancelHandler()
	{
	}
}
