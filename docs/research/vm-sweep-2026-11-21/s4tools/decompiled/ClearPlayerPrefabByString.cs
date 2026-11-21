using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000070")]
public class ClearPlayerPrefabByString : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400017D")]
	public string PlayerPref;

	[Cpp2IlInjected.Token(Token = "0x6000225")]
	[Cpp2IlInjected.Address(RVA = "0x3DA180", Offset = "0x3D9180", VA = "0x1803DA180")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000226")]
	[Cpp2IlInjected.Address(RVA = "0x3DA320", Offset = "0x3D9320", VA = "0x1803DA320")]
	public ClearPlayerPrefabByString()
	{
	}
}
