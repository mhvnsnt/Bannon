using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Data.Audio;

[Cpp2IlInjected.Token(Token = "0x20006C2")]
public class AudioDatabase : ScriptableObject, ISerializationCallbackReceiver
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20006C3")]
	public struct Element
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002275")]
		[SerializeField]
		public string key;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4002276")]
		[SerializeField]
		public AudioDatabaseItem audio;

		[Cpp2IlInjected.Token(Token = "0x60028AC")]
		[Cpp2IlInjected.Address(RVA = "0x61B260", Offset = "0x61A260", VA = "0x18061B260")]
		public Element(string keyValue, AudioDatabaseItem audioValue)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002272")]
	public Dictionary<string, AudioDatabaseItem> Default;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002273")]
	[SerializeField]
	private List<Element> _serializer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002274")]
	[SerializeField]
	private int _markers;

	[Cpp2IlInjected.Token(Token = "0x60028A9")]
	[Cpp2IlInjected.Address(RVA = "0x61AE20", Offset = "0x619E20", VA = "0x18061AE20", Slot = "4")]
	public void OnBeforeSerialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028AA")]
	[Cpp2IlInjected.Address(RVA = "0x61B0D0", Offset = "0x61A0D0", VA = "0x18061B0D0", Slot = "5")]
	public void OnAfterDeserialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028AB")]
	[Cpp2IlInjected.Address(RVA = "0x61B1D0", Offset = "0x61A1D0", VA = "0x18061B1D0")]
	public AudioDatabase()
	{
	}
}
