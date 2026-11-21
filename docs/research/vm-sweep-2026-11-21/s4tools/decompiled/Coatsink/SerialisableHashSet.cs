using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000430")]
public class SerialisableHashSet<T> : HashSet<T>, ISerializationCallbackReceiver
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001693")]
	[SerializeField]
	private T[] entries;

	[Cpp2IlInjected.Token(Token = "0x6001761")]
	[Cpp2IlInjected.Address(RVA = "0xD1C8E0", Offset = "0xD1B8E0", VA = "0x180D1C8E0")]
	public SerialisableHashSet()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001762")]
	[Cpp2IlInjected.Address(RVA = "0xD1C900", Offset = "0xD1B900", VA = "0x180D1C900")]
	public SerialisableHashSet(IEnumerable<T> pop)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001763")]
	[Cpp2IlInjected.Address(RVA = "0xD1C920", Offset = "0xD1B920", VA = "0x180D1C920", Slot = "22")]
	public void OnBeforeSerialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001764")]
	[Cpp2IlInjected.Address(RVA = "0xD1C950", Offset = "0xD1B950", VA = "0x180D1C950", Slot = "23")]
	public void OnAfterDeserialize()
	{
	}
}
