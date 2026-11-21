using Cpp2IlInjected;
using UnityEngine;

namespace GB.Gamemodes;

[Cpp2IlInjected.Token(Token = "0x20005CF")]
public class GameModeSetupConfiguration : ScriptableObject
{
	[Cpp2IlInjected.Token(Token = "0x4001E1E")]
	public const string DefaultGameSetupConfig = "GameModeSetupConfiguration";

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001E1F")]
	[SerializeField]
	private GameModeMapTracker _mapModes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001E20")]
	[SerializeField]
	private GameModePlayerSetupCollection _playerSetup;

	[Cpp2IlInjected.Token(Token = "0x17000332")]
	public GameModeMapTracker Maps
	{
		[Cpp2IlInjected.Token(Token = "0x600226D")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000333")]
	public GameModePlayerSetupCollection PlayerSetup
	{
		[Cpp2IlInjected.Token(Token = "0x600226E")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600226F")]
	[Cpp2IlInjected.Address(RVA = "0x5B0CF0", Offset = "0x5AFCF0", VA = "0x1805B0CF0")]
	public GameModeSetupConfiguration()
	{
	}
}
