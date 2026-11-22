using CS.CorePlatform;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Platform.Utils;

[Cpp2IlInjected.Token(Token = "0x2000551")]
public class PlatformTestBed : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001BA3")]
	private BasePlatformManager _platform;

	[Cpp2IlInjected.Token(Token = "0x6001EB1")]
	[Cpp2IlInjected.Address(RVA = "0x56A130", Offset = "0x569130", VA = "0x18056A130")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EB2")]
	[Cpp2IlInjected.Address(RVA = "0x56A1C0", Offset = "0x5691C0", VA = "0x18056A1C0")]
	public void SetSaveData(string data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EB3")]
	[Cpp2IlInjected.Address(RVA = "0x56A380", Offset = "0x569380", VA = "0x18056A380")]
	public void GetLoadData(string file)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EB4")]
	[Cpp2IlInjected.Address(RVA = "0x56A540", Offset = "0x569540", VA = "0x18056A540")]
	public void LoadFromPlatform()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EB5")]
	[Cpp2IlInjected.Address(RVA = "0x56A640", Offset = "0x569640", VA = "0x18056A640")]
	public void SaveToPlatform()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EB6")]
	[Cpp2IlInjected.Address(RVA = "0x56A740", Offset = "0x569740", VA = "0x18056A740")]
	public void DeleteSaveData(string data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EB7")]
	[Cpp2IlInjected.Address(RVA = "0x56A860", Offset = "0x569860", VA = "0x18056A860")]
	public void IncreaseStatData(string statName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EB8")]
	[Cpp2IlInjected.Address(RVA = "0x56AA50", Offset = "0x569A50", VA = "0x18056AA50")]
	public void GetStatData(string statName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EB9")]
	[Cpp2IlInjected.Address(RVA = "0x56AC20", Offset = "0x569C20", VA = "0x18056AC20")]
	public void UpdateOnline()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EBA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PlatformTestBed()
	{
	}
}
