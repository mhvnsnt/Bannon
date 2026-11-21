using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.Effects;

[Cpp2IlInjected.Token(Token = "0x200076D")]
public static class EffectsRegistry
{
	[Cpp2IlInjected.Token(Token = "0x4002608")]
	public static Dictionary<string, Action<Action, object[]>> _Effects;

	[Cpp2IlInjected.Token(Token = "0x6002D51")]
	[Cpp2IlInjected.Address(RVA = "0x67B4B0", Offset = "0x67A4B0", VA = "0x18067B4B0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D52")]
	[Cpp2IlInjected.Address(RVA = "0x67B560", Offset = "0x67A560", VA = "0x18067B560")]
	public static void Register(string key, Effect effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D53")]
	[Cpp2IlInjected.Address(RVA = "0x67B900", Offset = "0x67A900", VA = "0x18067B900")]
	public static void Deregister(string key, Effect effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D54")]
	[Cpp2IlInjected.Address(RVA = "0x67BC90", Offset = "0x67AC90", VA = "0x18067BC90")]
	public static void Play(string key, [Optional] Action callback, params object[] args)
	{
	}
}
