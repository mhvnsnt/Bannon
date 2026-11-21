using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006CD")]
public class PlaylistMenuConfig : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400228F")]
	[SerializeField]
	public List<PlaylistsByMode> playlistsByMode;

	[Cpp2IlInjected.Token(Token = "0x60028D8")]
	[Cpp2IlInjected.Address(RVA = "0x61EF70", Offset = "0x61DF70", VA = "0x18061EF70")]
	public PlaylistMenuConfig()
	{
	}
}
