using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x200073D")]
public class UIFader : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40024FE")]
	private AnimFloat alphaAnim;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40024FF")]
	[SerializeField]
	private bool fadeOnEnable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002500")]
	[SerializeField]
	private float fadeTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002501")]
	[SerializeField]
	private bool disableButtonsImmediately;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002502")]
	private CanvasGroup cg;

	[Cpp2IlInjected.Token(Token = "0x6002C3F")]
	[Cpp2IlInjected.Address(RVA = "0x664060", Offset = "0x663060", VA = "0x180664060")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C40")]
	[Cpp2IlInjected.Address(RVA = "0x6641A0", Offset = "0x6631A0", VA = "0x1806641A0")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C41")]
	[Cpp2IlInjected.Address(RVA = "0x6641B0", Offset = "0x6631B0", VA = "0x1806641B0")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C42")]
	[Cpp2IlInjected.Address(RVA = "0x664360", Offset = "0x663360", VA = "0x180664360")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C43")]
	[Cpp2IlInjected.Address(RVA = "0x664480", Offset = "0x663480", VA = "0x180664480")]
	public void FadeIn([Optional] Selectable toSelect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C44")]
	[Cpp2IlInjected.Address(RVA = "0x6649D0", Offset = "0x6639D0", VA = "0x1806649D0")]
	public void FadeInAndEnableInput([Optional] Selectable toSelect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C45")]
	[Cpp2IlInjected.Address(RVA = "0x664CC0", Offset = "0x663CC0", VA = "0x180664CC0")]
	public void FadeIn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C46")]
	[Cpp2IlInjected.Address(RVA = "0x664F40", Offset = "0x663F40", VA = "0x180664F40")]
	public void FadeOut()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C47")]
	[Cpp2IlInjected.Address(RVA = "0x665190", Offset = "0x664190", VA = "0x180665190")]
	private void OnFadeIn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C48")]
	[Cpp2IlInjected.Address(RVA = "0x665320", Offset = "0x664320", VA = "0x180665320")]
	private void OnFadeOut()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C49")]
	[Cpp2IlInjected.Address(RVA = "0x6654B0", Offset = "0x6644B0", VA = "0x1806654B0")]
	public UIFader()
	{
	}
}
