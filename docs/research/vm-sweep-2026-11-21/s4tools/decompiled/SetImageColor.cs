using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x2000034")]
public class SetImageColor : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40000C1")]
	public Image Image;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40000C2")]
	public Color DefaultColor;

	[Cpp2IlInjected.Token(Token = "0x6000113")]
	[Cpp2IlInjected.Address(RVA = "0x3CE430", Offset = "0x3CD430", VA = "0x1803CE430")]
	public void SetColor(Color color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000114")]
	[Cpp2IlInjected.Address(RVA = "0x3CE470", Offset = "0x3CD470", VA = "0x1803CE470")]
	public void SetDefault()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000115")]
	[Cpp2IlInjected.Address(RVA = "0x3CE4B0", Offset = "0x3CD4B0", VA = "0x1803CE4B0")]
	public SetImageColor()
	{
	}
}
