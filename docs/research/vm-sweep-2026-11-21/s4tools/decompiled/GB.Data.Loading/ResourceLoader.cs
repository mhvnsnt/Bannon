using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.AddressableAssets;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006BB")]
public class ResourceLoader : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002254")]
	[SerializeField]
	private ResourceCache _resource;

	[Cpp2IlInjected.Token(Token = "0x17000420")]
	public IDataCache Cache
	{
		[Cpp2IlInjected.Token(Token = "0x6002880")]
		[Cpp2IlInjected.Address(RVA = "0x6197E0", Offset = "0x6187E0", VA = "0x1806197E0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000421")]
	public AssetReference this[int index]
	{
		[Cpp2IlInjected.Token(Token = "0x6002881")]
		[Cpp2IlInjected.Address(RVA = "0x619800", Offset = "0x618800", VA = "0x180619800")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000422")]
	public AssetReference this[string key]
	{
		[Cpp2IlInjected.Token(Token = "0x6002882")]
		[Cpp2IlInjected.Address(RVA = "0x619860", Offset = "0x618860", VA = "0x180619860")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002883")]
	[Cpp2IlInjected.Address(RVA = "0x6198D0", Offset = "0x6188D0", VA = "0x1806198D0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002884")]
	[Cpp2IlInjected.Address(RVA = "0x6198F0", Offset = "0x6188F0", VA = "0x1806198F0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002885")]
	[Cpp2IlInjected.Address(RVA = "0xBAB260", Offset = "0xBAA260", VA = "0x180BAB260")]
	public T GetData<T>(string key) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002886")]
	[Cpp2IlInjected.Address(RVA = "0xBAB260", Offset = "0xBAA260", VA = "0x180BAB260")]
	public T GetData<T>(int index) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002887")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ResourceLoader()
	{
	}
}
