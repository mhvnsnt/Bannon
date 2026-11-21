using System.Collections.Generic;
using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x2000166")]
public class KeyValueFileIO
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4000596")]
	private char seperatorVal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000597")]
	private Dictionary<string, string> data;

	[Cpp2IlInjected.Token(Token = "0x6000768")]
	[Cpp2IlInjected.Address(RVA = "0x71F3F0", Offset = "0x71E3F0", VA = "0x18071F3F0")]
	public bool InitialiseWithFile(string fileContent)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000769")]
	[Cpp2IlInjected.Address(RVA = "0x71F5A0", Offset = "0x71E5A0", VA = "0x18071F5A0")]
	public bool ContainsKey(string key)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600076A")]
	[Cpp2IlInjected.Address(RVA = "0x71F610", Offset = "0x71E610", VA = "0x18071F610")]
	public void AddElement(string key, string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600076B")]
	[Cpp2IlInjected.Address(RVA = "0x71F690", Offset = "0x71E690", VA = "0x18071F690")]
	public string GetAllDataAsString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600076C")]
	[Cpp2IlInjected.Address(RVA = "0x71FA00", Offset = "0x71EA00", VA = "0x18071FA00")]
	public string GetValueAsString(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600076D")]
	[Cpp2IlInjected.Address(RVA = "0x71FAA0", Offset = "0x71EAA0", VA = "0x18071FAA0")]
	public int GetValueAsInt(string key, int defaultVal = 0)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600076E")]
	[Cpp2IlInjected.Address(RVA = "0x71FB60", Offset = "0x71EB60", VA = "0x18071FB60")]
	public KeyValueFileIO()
	{
	}
}
