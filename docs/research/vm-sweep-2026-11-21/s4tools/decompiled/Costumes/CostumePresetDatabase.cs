using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20004C9")]
public class CostumePresetDatabase : ScriptableObject
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20004CA")]
	public class CostumePreset
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001903")]
		public bool Unlocked;

		[Cpp2IlInjected.FieldOffset(Offset = "0x11")]
		[Cpp2IlInjected.Token(Token = "0x4001904")]
		public bool Unlockable;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001905")]
		public DLC_NAME[] DlcUnlocks;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001906")]
		public string[] achievementUnlocks;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001907")]
		public CostumeSaveEntry CostumeSaveEntry;

		[Cpp2IlInjected.Token(Token = "0x6001AE2")]
		[Cpp2IlInjected.Address(RVA = "0x4EEC80", Offset = "0x4EDC80", VA = "0x1804EEC80")]
		public CostumePreset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001902")]
	[SerializeField]
	public List<CostumePreset> CostumePresets;

	[Cpp2IlInjected.Token(Token = "0x6001ADB")]
	[Cpp2IlInjected.Address(RVA = "0x4EE680", Offset = "0x4ED680", VA = "0x1804EE680")]
	public void AddNewCostumePreset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001ADC")]
	[Cpp2IlInjected.Address(RVA = "0x4EE6F0", Offset = "0x4ED6F0", VA = "0x1804EE6F0")]
	public void AddCostumePreset(CostumeSaveEntry costumeSaveEntry)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001ADD")]
	[Cpp2IlInjected.Address(RVA = "0x4EE770", Offset = "0x4ED770", VA = "0x1804EE770")]
	public void RemovePresetAtIndex(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001ADE")]
	[Cpp2IlInjected.Address(RVA = "0x4EE7E0", Offset = "0x4ED7E0", VA = "0x1804EE7E0")]
	public List<CostumeSaveEntry> GetUnlockedPresetCostumeSaveObjects()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001ADF")]
	[Cpp2IlInjected.Address(RVA = "0x4EEA30", Offset = "0x4EDA30", VA = "0x1804EEA30")]
	public CostumeSaveEntry GetCostumeByPresetName(string name)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AE0")]
	[Cpp2IlInjected.Address(RVA = "0x4EEB10", Offset = "0x4EDB10", VA = "0x1804EEB10")]
	public int MoveObject(int index, int newIndex)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AE1")]
	[Cpp2IlInjected.Address(RVA = "0x4EEC00", Offset = "0x4EDC00", VA = "0x1804EEC00")]
	public CostumePresetDatabase()
	{
	}
}
