using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB;

[Cpp2IlInjected.Token(Token = "0x2000503")]
public static class MasterBreakCache
{
	[Cpp2IlInjected.Token(Token = "0x40019D6")]
	private static List<ActorComponentCache> ActorCacheList;

	[Cpp2IlInjected.Token(Token = "0x6001C8E")]
	[Cpp2IlInjected.Address(RVA = "0x51C440", Offset = "0x51B440", VA = "0x18051C440")]
	public static void CacheActor(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C8F")]
	[Cpp2IlInjected.Address(RVA = "0x51C760", Offset = "0x51B760", VA = "0x18051C760")]
	public static void UncacheActor(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C90")]
	[Cpp2IlInjected.Address(RVA = "0x51CA20", Offset = "0x51BA20", VA = "0x18051CA20")]
	public static Actor LookupBeast(this Rigidbody rb)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001C91")]
	[Cpp2IlInjected.Address(RVA = "0x51CCD0", Offset = "0x51BCD0", VA = "0x18051CCD0")]
	public static Actor LookupBeast(this Collider coll)
	{
		return null;
	}
}
