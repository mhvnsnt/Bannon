using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006CE")]
public class PlaylistsByMode
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002290")]
	[SerializeField]
	public PlayListType type;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x4002291")]
	[SerializeField]
	public bool availableOnline;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002292")]
	[SerializeField]
	public GangType gangType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002293")]
	[SerializeField]
	public List<string> playlistNames;

	[Cpp2IlInjected.Token(Token = "0x60028D9")]
	[Cpp2IlInjected.Address(RVA = "0x61EFF0", Offset = "0x61DFF0", VA = "0x18061EFF0")]
	public PlaylistsByMode()
	{
	}
}
