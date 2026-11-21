using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Unity.Burst;

namespace SuperGenius.Lib.Burst.Easing;

[StructLayout(0, Size = 1)]
[Cpp2IlInjected.Token(Token = "0x200030D")]
[BurstCompile]
public struct EaseFuctions
{
	[Cpp2IlInjected.Token(Token = "0x200030E")]
	public enum EaseType
	{
		[Cpp2IlInjected.Token(Token = "0x40010CC")]
		None,
		[Cpp2IlInjected.Token(Token = "0x40010CD")]
		EaseInSine,
		[Cpp2IlInjected.Token(Token = "0x40010CE")]
		EaseOutSine,
		[Cpp2IlInjected.Token(Token = "0x40010CF")]
		EaseInOutSine,
		[Cpp2IlInjected.Token(Token = "0x40010D0")]
		EaseInQuad,
		[Cpp2IlInjected.Token(Token = "0x40010D1")]
		EaseOutQuad,
		[Cpp2IlInjected.Token(Token = "0x40010D2")]
		EaseInOutQuad,
		[Cpp2IlInjected.Token(Token = "0x40010D3")]
		EaseInCubic,
		[Cpp2IlInjected.Token(Token = "0x40010D4")]
		EaseOutCubic,
		[Cpp2IlInjected.Token(Token = "0x40010D5")]
		EaseInOutCubic,
		[Cpp2IlInjected.Token(Token = "0x40010D6")]
		EaseInQuint,
		[Cpp2IlInjected.Token(Token = "0x40010D7")]
		EaseOutQuint,
		[Cpp2IlInjected.Token(Token = "0x40010D8")]
		EaseInOutQuint
	}

	[Cpp2IlInjected.Token(Token = "0x6000FA9")]
	[Cpp2IlInjected.Address(RVA = "0x414F50", Offset = "0x413F50", VA = "0x180414F50")]
	public static float Ease(EaseType type, float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FAA")]
	[Cpp2IlInjected.Address(RVA = "0x4151D0", Offset = "0x4141D0", VA = "0x1804151D0")]
	public static float EaseInSine(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FAB")]
	[Cpp2IlInjected.Address(RVA = "0x415220", Offset = "0x414220", VA = "0x180415220")]
	public static float EaseOutSine(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FAC")]
	[Cpp2IlInjected.Address(RVA = "0x415260", Offset = "0x414260", VA = "0x180415260")]
	public static float EaseInOutSine(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FAD")]
	[Cpp2IlInjected.Address(RVA = "0x4152C0", Offset = "0x4142C0", VA = "0x1804152C0")]
	public static float EaseInQuad(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FAE")]
	[Cpp2IlInjected.Address(RVA = "0x4152E0", Offset = "0x4142E0", VA = "0x1804152E0")]
	public static float EaseOutQuad(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FAF")]
	[Cpp2IlInjected.Address(RVA = "0x415310", Offset = "0x414310", VA = "0x180415310")]
	public static float EaseInOutQuad(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FB0")]
	[Cpp2IlInjected.Address(RVA = "0x415380", Offset = "0x414380", VA = "0x180415380")]
	public static float EaseInCubic(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FB1")]
	[Cpp2IlInjected.Address(RVA = "0x4153C0", Offset = "0x4143C0", VA = "0x1804153C0")]
	public static float EaseOutCubic(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FB2")]
	[Cpp2IlInjected.Address(RVA = "0x415420", Offset = "0x414420", VA = "0x180415420")]
	public static float EaseInOutCubic(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FB3")]
	[Cpp2IlInjected.Address(RVA = "0x4154A0", Offset = "0x4144A0", VA = "0x1804154A0")]
	public static float EaseInQuint(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FB4")]
	[Cpp2IlInjected.Address(RVA = "0x4154E0", Offset = "0x4144E0", VA = "0x1804154E0")]
	public static float EaseOutQuint(float min, float max, float alpha)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FB5")]
	[Cpp2IlInjected.Address(RVA = "0x415540", Offset = "0x414540", VA = "0x180415540")]
	public static float EaseInOutQuint(float min, float max, float alpha)
	{
		return default(float);
	}
}
