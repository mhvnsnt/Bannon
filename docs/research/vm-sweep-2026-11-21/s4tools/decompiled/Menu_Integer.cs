using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x200018E")]
public class Menu_Integer : Menu_Base
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000660")]
	public int Min;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4000661")]
	public int Max;

	[Cpp2IlInjected.Token(Token = "0x6000859")]
	[Cpp2IlInjected.Address(RVA = "0x731280", Offset = "0x730280", VA = "0x180731280", Slot = "12")]
	public override void RefreshValues()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600085A")]
	[Cpp2IlInjected.Address(RVA = "0x730F90", Offset = "0x72FF90", VA = "0x180730F90")]
	public Menu_Integer()
	{
	}
}
