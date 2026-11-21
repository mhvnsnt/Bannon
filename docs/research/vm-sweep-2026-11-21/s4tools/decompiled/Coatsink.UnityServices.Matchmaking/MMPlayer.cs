using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Unity.Services.Matchmaker.Models;

namespace Coatsink.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x2000447")]
public class MMPlayer
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400170F")]
	public string Id;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001710")]
	public object CustomData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001711")]
	public List<QosResult> QosResults;

	[Cpp2IlInjected.Token(Token = "0x60017DD")]
	[Cpp2IlInjected.Address(RVA = "0x4BF8F0", Offset = "0x4BE8F0", VA = "0x1804BF8F0")]
	public MMPlayer(string id, [Optional] object customData, [Optional] List<QosResult> qosResults)
	{
	}
}
