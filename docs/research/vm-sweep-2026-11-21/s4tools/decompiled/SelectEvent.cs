using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

[Cpp2IlInjected.Token(Token = "0x2000031")]
public class SelectEvent : MonoBehaviour, ISelectHandler, IEventSystemHandler
{
	[Cpp2IlInjected.Token(Token = "0x2000032")]
	public delegate void ItemSelected(GameObject go);

	[Cpp2IlInjected.Token(Token = "0x14000004")]
	public event ItemSelected Selected
	{
		[Cpp2IlInjected.Token(Token = "0x6000108")]
		[Cpp2IlInjected.Address(RVA = "0x3CDFD0", Offset = "0x3CCFD0", VA = "0x1803CDFD0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6000109")]
		[Cpp2IlInjected.Address(RVA = "0x3CE060", Offset = "0x3CD060", VA = "0x1803CE060")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600010A")]
	[Cpp2IlInjected.Address(RVA = "0x3CE0F0", Offset = "0x3CD0F0", VA = "0x1803CE0F0", Slot = "4")]
	public void OnSelect(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600010B")]
	[Cpp2IlInjected.Address(RVA = "0x3CE0F0", Offset = "0x3CD0F0", VA = "0x1803CE0F0")]
	private void SendEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600010C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SelectEvent()
	{
	}
}
