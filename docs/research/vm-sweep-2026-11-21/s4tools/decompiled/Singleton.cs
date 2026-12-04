using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x20000BC")]
public class Singleton<T> where T : class, new()
{
	[Cpp2IlInjected.Token(Token = "0x4000277")]
	public static readonly T Instance;

	[Cpp2IlInjected.Token(Token = "0x60003CF")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public Singleton()
	{
	}
}
