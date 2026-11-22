using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x2000499")]
public class CloudCodeButtonSelectLast : MonoBehaviour, IMoveHandler, IEventSystemHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400180F")]
	public EnterCloudCodeUI EnterCloudCodeUI;

	[Cpp2IlInjected.Token(Token = "0x60019A1")]
	[Cpp2IlInjected.Address(RVA = "0x4DCB40", Offset = "0x4DBB40", VA = "0x1804DCB40", Slot = "4")]
	public void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019A2")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CloudCodeButtonSelectLast()
	{
	}
}
