using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Gamemodes;
using GB.Utils;
using UnityEngine;

namespace GB.Networking.Utils.Spawn;

[Cpp2IlInjected.Token(Token = "0x200083F")]
[CreateAssetMenu(fileName = "SpawnPattern", menuName = "Gang Beasts/Data/Game/Spawn Pattern", order = 1)]
public class SpawnPatternCarrier : ScriptableObject
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000840")]
	public class Pattern
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002980")]
		[SerializeField]
		[Tooltip("Needed gamemode")]
		[EnumUtils.EnumFlags]
		public GameModeEnum Mode;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x4002981")]
		[SerializeField]
		[Tooltip("Needed Min Gangs")]
		public int MinGangs;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002982")]
		[SerializeField]
		[Tooltip("Needed Max Gangs")]
		public int MaxGangs;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002983")]
		[SerializeField]
		public List<int> SpawnOptions;

		[Cpp2IlInjected.Token(Token = "0x600326F")]
		[Cpp2IlInjected.Address(RVA = "0x6F7A90", Offset = "0x6F6A90", VA = "0x1806F7A90")]
		public Pattern()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400297F")]
	[SerializeField]
	private List<Pattern> _options;

	[Cpp2IlInjected.Token(Token = "0x600326C")]
	[Cpp2IlInjected.Address(RVA = "0x6F7630", Offset = "0x6F6630", VA = "0x1806F7630")]
	public Pattern FindActivePattern()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600326D")]
	[Cpp2IlInjected.Address(RVA = "0x6F7910", Offset = "0x6F6910", VA = "0x1806F7910")]
	public Pattern[] FindPatterns(GameModeEnum mode, int gangs)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600326E")]
	[Cpp2IlInjected.Address(RVA = "0x6F7A10", Offset = "0x6F6A10", VA = "0x1806F7A10")]
	public SpawnPatternCarrier()
	{
	}
}
