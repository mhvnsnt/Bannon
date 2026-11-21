using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Utils;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20007D6")]
internal class ActorPartPresence
{
	[Cpp2IlInjected.Token(Token = "0x40027ED")]
	private const int kActorPartsPresentReserveSize = 30;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40027EE")]
	public Actor ParentRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40027EF")]
	[SerializeField]
	private List<GameObject> ActorPartsPresent;

	[Cpp2IlInjected.Token(Token = "0x6003033")]
	[Cpp2IlInjected.Address(RVA = "0x6D5620", Offset = "0x6D4620", VA = "0x1806D5620")]
	public ActorPartPresence(Actor act, GameObject firstPart)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003034")]
	[Cpp2IlInjected.Address(RVA = "0x6D57B0", Offset = "0x6D47B0", VA = "0x1806D57B0")]
	public void AddPart(GameObject part)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003035")]
	[Cpp2IlInjected.Address(RVA = "0x6D5840", Offset = "0x6D4840", VA = "0x1806D5840")]
	public bool RemovePart(GameObject part)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003036")]
	[Cpp2IlInjected.Address(RVA = "0x6D5900", Offset = "0x6D4900", VA = "0x1806D5900")]
	public void Reset()
	{
	}
}
