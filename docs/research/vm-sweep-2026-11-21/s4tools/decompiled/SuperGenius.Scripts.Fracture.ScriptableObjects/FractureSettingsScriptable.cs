using Cpp2IlInjected;
using UnityEngine;

namespace SuperGenius.Scripts.Fracture.ScriptableObjects;

[Cpp2IlInjected.Token(Token = "0x20002F1")]
public class FractureSettingsScriptable : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400106B")]
	public FractureSettingsData FractureSettingsData;

	[Cpp2IlInjected.Token(Token = "0x6000F2E")]
	[Cpp2IlInjected.Address(RVA = "0x3E2700", Offset = "0x3E1700", VA = "0x1803E2700")]
	public FractureSettingsScriptable()
	{
	}
}
