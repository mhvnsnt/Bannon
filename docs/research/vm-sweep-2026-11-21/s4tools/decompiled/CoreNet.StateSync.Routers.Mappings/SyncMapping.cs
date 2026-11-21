using Cpp2IlInjected;

namespace CoreNet.StateSync.Routers.Mappings;

[Cpp2IlInjected.Token(Token = "0x200042B")]
public class SyncMapping
{
	[Cpp2IlInjected.Token(Token = "0x200042C")]
	public delegate short FloatDowncaster(float value, float range);

	[Cpp2IlInjected.Token(Token = "0x200042D")]
	public delegate float FloatUpcaster(short value, float range);

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400168C")]
	public float SyncRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400168D")]
	public FloatDowncaster Downcaster;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400168E")]
	public FloatUpcaster Upcaster;

	[Cpp2IlInjected.Token(Token = "0x600174D")]
	[Cpp2IlInjected.Address(RVA = "0x4B4FE0", Offset = "0x4B3FE0", VA = "0x1804B4FE0")]
	public SyncMapping(float range, FloatDowncaster down, FloatUpcaster up)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600174E")]
	[Cpp2IlInjected.Address(RVA = "0x4B4FF0", Offset = "0x4B3FF0", VA = "0x1804B4FF0")]
	public short Downcast(float value)
	{
		return default(short);
	}

	[Cpp2IlInjected.Token(Token = "0x600174F")]
	[Cpp2IlInjected.Address(RVA = "0x4B5020", Offset = "0x4B4020", VA = "0x1804B5020")]
	public float Upcast(short value)
	{
		return default(float);
	}
}
