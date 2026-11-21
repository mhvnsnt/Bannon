using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Environment;

[Cpp2IlInjected.Token(Token = "0x2000862")]
public class NetRandomPicker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029FE")]
	public NetRandomPickerTarget[] TargetObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40029FF")]
	public bool UseRandomKeepNum;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002A00")]
	public int NumObjectsToKeep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002A01")]
	public int NumObjectsToKeepRandomMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4002A02")]
	public int NumObjectsToKeepRandomMax;

	[Cpp2IlInjected.Token(Token = "0x6003315")]
	[Cpp2IlInjected.Address(RVA = "0x700D60", Offset = "0x6FFD60", VA = "0x180700D60")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003316")]
	[Cpp2IlInjected.Address(RVA = "0x701140", Offset = "0x700140", VA = "0x180701140")]
	public NetRandomPicker()
	{
	}
}
