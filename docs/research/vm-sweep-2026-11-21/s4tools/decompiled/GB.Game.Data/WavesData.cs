using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Data.Loading;
using GB.Networking.Utils.Spawn;
using UnityEngine;

namespace GB.Game.Data;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200068A")]
[CreateAssetMenu(fileName = "WavesData", menuName = "Gang Beasts/Data/Game/Waves Data", order = 1)]
public class WavesData : ScriptableObject, IDataRegister
{
	[Cpp2IlInjected.Token(Token = "0x4002198")]
	public const int DEFAULT_AI = 10;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002199")]
	[SerializeField]
	public List<GameObject> beastTypePref;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400219A")]
	[SerializeField]
	public List<int> fallbackColourIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400219B")]
	[SerializeField]
	public List<GBSpawnPoint.SpawnPointTypes> fallbackSpawnLocations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400219C")]
	[SerializeField]
	public List<string> fallbackCostumes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400219D")]
	[SerializeField]
	public List<Wave> levelWaves;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400219E")]
	[SerializeField]
	public string overCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400219F")]
	[SerializeField]
	public Color overColour;

	[Cpp2IlInjected.Token(Token = "0x600275D")]
	[Cpp2IlInjected.Address(RVA = "0x609CE0", Offset = "0x608CE0", VA = "0x180609CE0")]
	public int GetRandomColour()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600275E")]
	[Cpp2IlInjected.Address(RVA = "0x609DC0", Offset = "0x608DC0", VA = "0x180609DC0")]
	public int GetRandomSpawn()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600275F")]
	[Cpp2IlInjected.Address(RVA = "0x609EA0", Offset = "0x608EA0", VA = "0x180609EA0")]
	public string GetRandomCostume()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002760")]
	[Cpp2IlInjected.Address(RVA = "0x609F80", Offset = "0x608F80", VA = "0x180609F80")]
	public GameObject GetSpawnObject(int type)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002761")]
	[Cpp2IlInjected.Address(RVA = "0x60A190", Offset = "0x609190", VA = "0x18060A190", Slot = "4")]
	public void Register()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002762")]
	[Cpp2IlInjected.Address(RVA = "0x60A360", Offset = "0x609360", VA = "0x18060A360", Slot = "5")]
	public void Unregister()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002763")]
	[Cpp2IlInjected.Address(RVA = "0x60A530", Offset = "0x609530", VA = "0x18060A530")]
	public WavesData()
	{
	}
}
