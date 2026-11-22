using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006E3")]
[CreateAssetMenu(fileName = "GameModeData", menuName = "ScriptableObjects/GameModeMenuData", order = 1)]
public class GameModeMenuData : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40022E0")]
	public GameModeData[] GameModes;

	[Cpp2IlInjected.Token(Token = "0x6002944")]
	[Cpp2IlInjected.Address(RVA = "0x3E2700", Offset = "0x3E1700", VA = "0x1803E2700")]
	public GameModeMenuData()
	{
	}
}
