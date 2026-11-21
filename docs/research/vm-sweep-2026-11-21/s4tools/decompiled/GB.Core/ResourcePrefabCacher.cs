using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core;

[Cpp2IlInjected.Token(Token = "0x2000787")]
public class ResourcePrefabCacher : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x400268D")]
	private static Dictionary<string, GameObject> PrefabCacheList;

	[Cpp2IlInjected.Token(Token = "0x6002E25")]
	[Cpp2IlInjected.Address(RVA = "0x68AD20", Offset = "0x689D20", VA = "0x18068AD20")]
	public static GameObject GetPrefab(string resourcePath)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002E26")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ResourcePrefabCacher()
	{
	}
}
