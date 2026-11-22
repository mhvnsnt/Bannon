using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006C6")]
public class EventSystemPointDontDeselect : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400227C")]
	private EventSystem _eventCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400227D")]
	public GameObject lastSelected;

	[Cpp2IlInjected.Token(Token = "0x17000434")]
	public EventSystem EventSys
	{
		[Cpp2IlInjected.Token(Token = "0x60028B8")]
		[Cpp2IlInjected.Address(RVA = "0x61C080", Offset = "0x61B080", VA = "0x18061C080")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60028B9")]
	[Cpp2IlInjected.Address(RVA = "0x61C1A0", Offset = "0x61B1A0", VA = "0x18061C1A0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028BA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public EventSystemPointDontDeselect()
	{
	}
}
