using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Data.Loading;
using GB.Networking.Utils.Spawn;
using UnityEngine;

namespace GB.Game.Data;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000689")]
[CreateAssetMenu(fileName = "RumbleData", menuName = "Gang Beasts/Data/Game/Rumble Data", order = 1)]
public class RumbleData : ScriptableObject, IDataRegister
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002190")]
	[SerializeField]
	public List<GameObject> beastTypePref;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002191")]
	[SerializeField]
	public List<int> fallbackColourIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002192")]
	[SerializeField]
	public List<GBSpawnPoint.SpawnPointTypes> fallbackSpawnLocations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002193")]
	[SerializeField]
	public List<string> fallbackCostumes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002194")]
	[SerializeField]
	public float spawnTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002195")]
	[SerializeField]
	public List<BeastSetup> beasts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002196")]
	[SerializeField]
	public string overCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002197")]
	[SerializeField]
	public Color overColour;

	[Cpp2IlInjected.Token(Token = "0x6002756")]
	[Cpp2IlInjected.Address(RVA = "0x6092E0", Offset = "0x6082E0", VA = "0x1806092E0")]
	public int GetRandomColour()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002757")]
	[Cpp2IlInjected.Address(RVA = "0x6093C0", Offset = "0x6083C0", VA = "0x1806093C0")]
	public int GetRandomSpawn()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002758")]
	[Cpp2IlInjected.Address(RVA = "0x6094A0", Offset = "0x6084A0", VA = "0x1806094A0")]
	public string GetRandomCostume()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002759")]
	[Cpp2IlInjected.Address(RVA = "0x609580", Offset = "0x608580", VA = "0x180609580")]
	public GameObject GetSpawnObject(int type)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600275A")]
	[Cpp2IlInjected.Address(RVA = "0x609790", Offset = "0x608790", VA = "0x180609790", Slot = "4")]
	public void Register()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600275B")]
	[Cpp2IlInjected.Address(RVA = "0x609960", Offset = "0x608960", VA = "0x180609960", Slot = "5")]
	public void Unregister()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600275C")]
	[Cpp2IlInjected.Address(RVA = "0x609B30", Offset = "0x608B30", VA = "0x180609B30")]
	public RumbleData()
	{
	}
}
