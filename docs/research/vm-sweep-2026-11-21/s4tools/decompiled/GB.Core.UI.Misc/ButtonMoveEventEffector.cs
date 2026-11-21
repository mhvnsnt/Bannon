using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Events;

namespace GB.Core.UI.Misc;

[Cpp2IlInjected.Token(Token = "0x20007B1")]
public class ButtonMoveEventEffector : MonoBehaviour, IMoveHandler, IEventSystemHandler
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20007B2")]
	public class StringEvent : UnityEvent<bool>
	{
		[Cpp2IlInjected.Token(Token = "0x6002F23")]
		[Cpp2IlInjected.Address(RVA = "0x6BD570", Offset = "0x6BC570", VA = "0x1806BD570")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002721")]
	[SerializeField]
	public MoveDirection directionEffected;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002722")]
	public StringEvent MoveEventsCalled;

	[Cpp2IlInjected.Token(Token = "0x6002F21")]
	[Cpp2IlInjected.Address(RVA = "0x6BD500", Offset = "0x6BC500", VA = "0x1806BD500", Slot = "4")]
	public void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F22")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ButtonMoveEventEffector()
	{
	}
}
