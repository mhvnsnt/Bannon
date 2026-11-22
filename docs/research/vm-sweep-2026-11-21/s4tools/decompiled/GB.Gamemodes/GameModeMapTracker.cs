using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Gamemodes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20005C9")]
public class GameModeMapTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001E0B")]
	[SerializeField]
	public List<ModeMapStatus> AvailableMaps;

	[Cpp2IlInjected.Token(Token = "0x6002262")]
	[Cpp2IlInjected.Address(RVA = "0x5B0420", Offset = "0x5AF420", VA = "0x1805B0420")]
	public List<ModeMapStatus> GetMapsFor(GameModeEnum mode, bool forLocal = true)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002263")]
	[Cpp2IlInjected.Address(RVA = "0x5B0520", Offset = "0x5AF520", VA = "0x1805B0520")]
	public GameModeMapTracker()
	{
	}
}
