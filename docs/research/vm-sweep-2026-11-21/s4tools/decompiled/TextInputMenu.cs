using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20001F3")]
public class TextInputMenu : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20001F4")]
	public class StringEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6000A20")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000868")]
	public StringEvent CompeleteEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000869")]
	public InputField targetFeild;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400086A")]
	[SerializeField]
	private Text _titleFeild;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400086B")]
	[SerializeField]
	private InputField _inputFeild;

	[Cpp2IlInjected.Token(Token = "0x6000A19")]
	[Cpp2IlInjected.Address(RVA = "0x759660", Offset = "0x758660", VA = "0x180759660")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A1A")]
	[Cpp2IlInjected.Address(RVA = "0x759790", Offset = "0x758790", VA = "0x180759790")]
	public void ChangeTarget(InputField newTarget)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A1B")]
	[Cpp2IlInjected.Address(RVA = "0x7597D0", Offset = "0x7587D0", VA = "0x1807597D0")]
	public void Complete()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A1C")]
	[Cpp2IlInjected.Address(RVA = "0x759A20", Offset = "0x758A20", VA = "0x180759A20")]
	public void SetTitle(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A1D")]
	[Cpp2IlInjected.Address(RVA = "0x759B70", Offset = "0x758B70", VA = "0x180759B70")]
	public void AddToString(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A1E")]
	[Cpp2IlInjected.Address(RVA = "0x759DC0", Offset = "0x758DC0", VA = "0x180759DC0")]
	public void RemoveEnd()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A1F")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public TextInputMenu()
	{
	}
}
