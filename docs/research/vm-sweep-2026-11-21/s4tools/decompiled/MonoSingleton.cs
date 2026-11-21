using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000BD")]
public class MonoSingleton<T> : MonoBehaviour where T : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4000278")]
	protected static T _Instance;

	[Cpp2IlInjected.Token(Token = "0x17000057")]
	public static T Instance
	{
		[Cpp2IlInjected.Token(Token = "0x60003D2")]
		[Cpp2IlInjected.Address(RVA = "0x12FA2E0", Offset = "0x12F92E0", VA = "0x1812FA2E0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60003D1")]
	[Cpp2IlInjected.Address(RVA = "0x12FA0A0", Offset = "0x12F90A0", VA = "0x1812FA0A0")]
	public static T GetInstance(bool logError)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60003D3")]
	[Cpp2IlInjected.Address(RVA = "0x12FA350", Offset = "0x12F9350", VA = "0x1812FA350")]
	public static bool HasInstance()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60003D4")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public MonoSingleton()
	{
	}
}
