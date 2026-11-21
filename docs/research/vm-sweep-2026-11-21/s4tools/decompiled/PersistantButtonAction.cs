using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

[Cpp2IlInjected.Token(Token = "0x20000A5")]
public class PersistantButtonAction : MonoBehaviour, IPointerClickHandler, IEventSystemHandler
{
	[Cpp2IlInjected.Token(Token = "0x14000009")]
	public event Action action
	{
		[Cpp2IlInjected.Token(Token = "0x60002FD")]
		[Cpp2IlInjected.Address(RVA = "0x3E4E80", Offset = "0x3E3E80", VA = "0x1803E4E80")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60002FE")]
		[Cpp2IlInjected.Address(RVA = "0x3E4F10", Offset = "0x3E3F10", VA = "0x1803E4F10")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60002FF")]
	[Cpp2IlInjected.Address(RVA = "0x3E4FA0", Offset = "0x3E3FA0", VA = "0x1803E4FA0", Slot = "4")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000300")]
	[Cpp2IlInjected.Address(RVA = "0x3E4FF0", Offset = "0x3E3FF0", VA = "0x1803E4FF0")]
	public void ClearAction()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000301")]
	[Cpp2IlInjected.Address(RVA = "0x3D85B0", Offset = "0x3D75B0", VA = "0x1803D85B0")]
	public bool HasAction()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000302")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PersistantButtonAction()
	{
	}
}
