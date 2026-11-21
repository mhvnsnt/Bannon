using Cpp2IlInjected;
using Unity.Profiling;

namespace GB.DebugTools;

[Cpp2IlInjected.Token(Token = "0x2000807")]
public class PhysicsTimeProperty
{
	[Cpp2IlInjected.Token(Token = "0x40028DA")]
	public const int PhysicsTimeBufferSize = 120;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40028DB")]
	private long[] m_TimeBuffer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028DC")]
	private ProfilerRecorder m_PhysicsStatRecorder;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40028DD")]
	private DebugVariable<string> m_DebugVariable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40028DE")]
	public float LowWarningLimitMs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40028DF")]
	public float HighWarningLimitMs;

	[Cpp2IlInjected.Token(Token = "0x6003154")]
	[Cpp2IlInjected.Address(RVA = "0x6E7C30", Offset = "0x6E6C30", VA = "0x1806E7C30")]
	public PhysicsTimeProperty(string debugVariableName, string profilerStatName, float lowWarningLimitMs = -1f, float highWarningLimitMs = -1f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003155")]
	[Cpp2IlInjected.Address(RVA = "0x6E7D60", Offset = "0x6E6D60", VA = "0x1806E7D60")]
	public void Update(int currentBufferIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003156")]
	[Cpp2IlInjected.Address(RVA = "0x6E7DC0", Offset = "0x6E6DC0", VA = "0x1806E7DC0")]
	public void CreateDebugVariable(string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003157")]
	[Cpp2IlInjected.Address(RVA = "0x6E7E60", Offset = "0x6E6E60", VA = "0x1806E7E60")]
	public void InitProfilerRecorderer(string statName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003158")]
	[Cpp2IlInjected.Address(RVA = "0x6E7EB0", Offset = "0x6E6EB0", VA = "0x1806E7EB0")]
	public void UpdateStat(int currentBufferIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003159")]
	[Cpp2IlInjected.Address(RVA = "0x6E7F00", Offset = "0x6E6F00", VA = "0x1806E7F00")]
	private long GetAverageTime()
	{
		return default(long);
	}

	[Cpp2IlInjected.Token(Token = "0x600315A")]
	[Cpp2IlInjected.Address(RVA = "0x6E7F70", Offset = "0x6E6F70", VA = "0x1806E7F70")]
	public void UpdateDebugVariable(int currentBufferIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600315B")]
	[Cpp2IlInjected.Address(RVA = "0x6E81D0", Offset = "0x6E71D0", VA = "0x1806E81D0")]
	private void SetDebugVariableColor(float averageTimeMs)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600315C")]
	[Cpp2IlInjected.Address(RVA = "0x6E82A0", Offset = "0x6E72A0", VA = "0x1806E82A0")]
	public static long GetRecorderFrameAverage(ProfilerRecorder recorder)
	{
		return default(long);
	}
}
