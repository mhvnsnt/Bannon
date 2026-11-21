using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.AddressableAssets;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004C8")]
public class CostumeObject : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40018F5")]
	public ushort _uid;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40018F6")]
	public string PartName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40018F7")]
	public AssetReferenceGameObject[] CostumeItems;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40018F8")]
	public bool Enabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x40018F9")]
	public bool Unlocked;

	[Cpp2IlInjected.FieldOffset(Offset = "0x32")]
	[Cpp2IlInjected.Token(Token = "0x40018FA")]
	public bool Unlockable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40018FB")]
	public DLC_NAME[] DlcUnlocks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40018FC")]
	public string[] achievementUnlocks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40018FD")]
	public string PrefabPath;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40018FE")]
	public CostumeParts PrimaryPart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40018FF")]
	public CostumeParts[] DisableParts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001900")]
	public List<string> Tags;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001901")]
	[HideInInspector]
	public int SortOrder;

	[Cpp2IlInjected.Token(Token = "0x6001AD9")]
	[Cpp2IlInjected.Address(RVA = "0x4EE570", Offset = "0x4ED570", VA = "0x1804EE570")]
	public void Init(ushort uid = 0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001ADA")]
	[Cpp2IlInjected.Address(RVA = "0x3E2700", Offset = "0x3E1700", VA = "0x1803E2700")]
	public CostumeObject()
	{
	}
}
