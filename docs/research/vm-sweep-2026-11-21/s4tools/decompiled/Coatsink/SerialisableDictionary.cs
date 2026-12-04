using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200042F")]
public class SerialisableDictionary<TK, TV> : ISerializationCallbackReceiver
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x400168F")]
	[SerializeField]
	private TK[] keys;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001690")]
	[SerializeField]
	private TV[] vals;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001691")]
	public bool autoReconstruct;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001692")]
	private Dictionary<TK, TV> dict_;

	[Cpp2IlInjected.Token(Token = "0x170001EC")]
	public Dictionary<TK, TV> dict
	{
		[Cpp2IlInjected.Token(Token = "0x600175A")]
		[Cpp2IlInjected.Address(RVA = "0xD1C4C0", Offset = "0xD1B4C0", VA = "0x180D1C4C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001ED")]
	private bool unconstructed
	{
		[Cpp2IlInjected.Token(Token = "0x600175D")]
		[Cpp2IlInjected.Address(RVA = "0xD1C760", Offset = "0xD1B760", VA = "0x180D1C760")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600175B")]
	[Cpp2IlInjected.Address(RVA = "0xD1C510", Offset = "0xD1B510", VA = "0x180D1C510")]
	public void Reconstruct()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600175C")]
	[Cpp2IlInjected.Address(RVA = "0xD1C560", Offset = "0xD1B560", VA = "0x180D1C560", Slot = "4")]
	public void OnBeforeSerialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600175E")]
	[Cpp2IlInjected.Address(RVA = "0xD1C780", Offset = "0xD1B780", VA = "0x180D1C780")]
	private void InternalReconstruct()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600175F")]
	[Cpp2IlInjected.Address(RVA = "0xD1C8C0", Offset = "0xD1B8C0", VA = "0x180D1C8C0", Slot = "5")]
	public void OnAfterDeserialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001760")]
	[Cpp2IlInjected.Address(RVA = "0x62C270", Offset = "0x62B270", VA = "0x18062C270")]
	public SerialisableDictionary()
	{
	}
}
