using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;

[Cpp2IlInjected.Token(Token = "0x20001E7")]
public class InputTypeBasedEvent : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20001E8")]
	public class StringEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x60009E8")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400084D")]
	public StringEvent IfController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400084E")]
	public StringEvent IfOther;

	[Cpp2IlInjected.Token(Token = "0x60009E6")]
	[Cpp2IlInjected.Address(RVA = "0x756980", Offset = "0x755980", VA = "0x180756980")]
	public void Trigger()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009E7")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public InputTypeBasedEvent()
	{
	}
}
