using System;
using System.Collections.Generic;
using Cpp2IlInjected;

namespace GB.DebugTools.Localisation;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200080B")]
public struct LocalisationStringContext
{
	[Cpp2IlInjected.Token(Token = "0x200080C")]
	public delegate object DisplayString(string message, LocalisationTesting t);

	[Cpp2IlInjected.Token(Token = "0x200080D")]
	public delegate void ClearMessage(object message);

	[Cpp2IlInjected.Token(Token = "0x200080E")]
	public struct DisplayMode
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40028EC")]
		public DisplayString _displayMessage;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40028ED")]
		public ClearMessage _clearMessage;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40028EE")]
		public string _description;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40028EF")]
		public string _name;

		[Cpp2IlInjected.Token(Token = "0x6003173")]
		[Cpp2IlInjected.Address(RVA = "0x6E9A60", Offset = "0x6E8A60", VA = "0x1806E9A60")]
		public DisplayMode(string name, string description, DisplayString displayMessage, ClearMessage clearMessage)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200080F")]
	public enum DisplayPlatform
	{
		[Cpp2IlInjected.Token(Token = "0x40028F1")]
		None = 0,
		[Cpp2IlInjected.Token(Token = "0x40028F2")]
		PS4 = 1,
		[Cpp2IlInjected.Token(Token = "0x40028F3")]
		Xbox = 2,
		[Cpp2IlInjected.Token(Token = "0x40028F4")]
		PC = 4,
		[Cpp2IlInjected.Token(Token = "0x40028F5")]
		Mac = 8,
		[Cpp2IlInjected.Token(Token = "0x40028F6")]
		Linux = 16,
		[Cpp2IlInjected.Token(Token = "0x40028F7")]
		Oculus = 32,
		[Cpp2IlInjected.Token(Token = "0x40028F8")]
		All = -1
	}

	[Cpp2IlInjected.Token(Token = "0x40028E5")]
	public static readonly List<DisplayMode> _displayModes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x40028E6")]
	public bool used;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
	[Cpp2IlInjected.Token(Token = "0x40028E7")]
	public string message;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40028E8")]
	public int displayModeIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x40028E9")]
	public DisplayPlatform displayPlatform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028EA")]
	public string description;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40028EB")]
	public string sort;
}
