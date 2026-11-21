using Cpp2IlInjected;

namespace CoreNet.StateSync.Parameters;

[Cpp2IlInjected.Token(Token = "0x200041C")]
public static class SyncParams
{
	[Cpp2IlInjected.Token(Token = "0x4001638")]
	public static float SyncClockLag;

	[Cpp2IlInjected.Token(Token = "0x4001639")]
	public static float SyncTweenLag;

	[Cpp2IlInjected.Token(Token = "0x400163A")]
	public static float SyncUpdateRate;

	[Cpp2IlInjected.Token(Token = "0x400163B")]
	public static float SyncDeltaThreshold;
}
