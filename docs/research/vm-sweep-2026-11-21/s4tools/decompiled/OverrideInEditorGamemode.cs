using Cpp2IlInjected;
using GB.Gamemodes;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200013E")]
public class OverrideInEditorGamemode : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40004F9")]
	[SerializeField]
	public GameModeEnum DesiredGamemode;

	[Cpp2IlInjected.Token(Token = "0x600068C")]
	[Cpp2IlInjected.Address(RVA = "0x3D48A0", Offset = "0x3D38A0", VA = "0x1803D48A0")]
	public OverrideInEditorGamemode()
	{
	}
}
