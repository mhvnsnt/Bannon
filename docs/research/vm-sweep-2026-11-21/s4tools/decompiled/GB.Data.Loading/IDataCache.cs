using Cpp2IlInjected;
using UnityEngine.AddressableAssets;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006B5")]
public interface IDataCache
{
	[Cpp2IlInjected.Token(Token = "0x1700040B")]
	AssetReference this[string key]
	{
		[Cpp2IlInjected.Token(Token = "0x6002849")]
		[Cpp2IlInjected.Address(Slot = "0")]
		get;
	}

	[Cpp2IlInjected.Token(Token = "0x1700040C")]
	AssetReference this[int index]
	{
		[Cpp2IlInjected.Token(Token = "0x600284B")]
		[Cpp2IlInjected.Address(Slot = "2")]
		get;
	}

	[Cpp2IlInjected.Token(Token = "0x1700040D")]
	int Count
	{
		[Cpp2IlInjected.Token(Token = "0x600284D")]
		[Cpp2IlInjected.Address(Slot = "4")]
		get;
	}

	[Cpp2IlInjected.Token(Token = "0x600284A")]
	[Cpp2IlInjected.Address(Slot = "1")]
	T GetData<T>(string key) where T : class;

	[Cpp2IlInjected.Token(Token = "0x600284C")]
	[Cpp2IlInjected.Address(Slot = "3")]
	T GetData<T>(int index) where T : class;
}
