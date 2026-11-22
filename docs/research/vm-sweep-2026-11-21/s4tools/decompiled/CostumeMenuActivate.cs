using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200017F")]
public class CostumeMenuActivate : MonoBehaviour, IMenuActivate
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000622")]
	public GameObject SaveListContainer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000623")]
	public bool ActivateOnEnable;

	[Cpp2IlInjected.Token(Token = "0x6000806")]
	[Cpp2IlInjected.Address(RVA = "0x72C460", Offset = "0x72B460", VA = "0x18072C460", Slot = "4")]
	public void ActivateMenu(bool defaultSelection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000807")]
	[Cpp2IlInjected.Address(RVA = "0x72C560", Offset = "0x72B560", VA = "0x18072C560")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000808")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CostumeMenuActivate()
	{
	}
}
