using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x20007AC")]
public class CostumeModalSpawner : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x6002F13")]
	[Cpp2IlInjected.Address(RVA = "0x69DFB0", Offset = "0x69CFB0", VA = "0x18069DFB0")]
	public void SpawnMultiplayerCostumeModal(bool forceLocal = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F14")]
	[Cpp2IlInjected.Address(RVA = "0x69E770", Offset = "0x69D770", VA = "0x18069E770")]
	public void SpawnSingleCostumeModalHack(bool forceLocal = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F15")]
	[Cpp2IlInjected.Address(RVA = "0x69E780", Offset = "0x69D780", VA = "0x18069E780")]
	public void SpawnSingleCostumeModal(bool forceLocal = false, [Optional] Action completeActionOverride)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F16")]
	[Cpp2IlInjected.Address(RVA = "0x69EC20", Offset = "0x69DC20", VA = "0x18069EC20")]
	public void FlushLocalContext()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F17")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CostumeModalSpawner()
	{
	}
}
