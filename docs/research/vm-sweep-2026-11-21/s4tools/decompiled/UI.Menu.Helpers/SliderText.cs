using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

namespace UI.Menu.Helpers;

[Cpp2IlInjected.Token(Token = "0x200031D")]
public class SliderText : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400112D")]
	public Slider Slider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400112E")]
	private TextMeshProUGUI m_Text;

	[Cpp2IlInjected.Token(Token = "0x6000FE8")]
	[Cpp2IlInjected.Address(RVA = "0x41BD50", Offset = "0x41AD50", VA = "0x18041BD50")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FE9")]
	[Cpp2IlInjected.Address(RVA = "0x41BD90", Offset = "0x41AD90", VA = "0x18041BD90")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FEA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SliderText()
	{
	}
}
