using System.Collections.Generic;
using CoreNet.StateSync.Routers;
using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync;

[Cpp2IlInjected.Token(Token = "0x200040A")]
public class LazySyncModel : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40015F7")]
	private bool _ModelLoaded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40015F8")]
	private List<BaseSyncRouter> _Routers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40015F9")]
	private List<BaseSync> _Syncs;

	[Cpp2IlInjected.Token(Token = "0x60015EA")]
	[Cpp2IlInjected.Address(RVA = "0xB7FA50", Offset = "0xB7EA50", VA = "0x180B7FA50")]
	public T GetNext<T>() where T : BaseSync
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60015EB")]
	[Cpp2IlInjected.Address(RVA = "0x4A3170", Offset = "0x4A2170", VA = "0x1804A3170")]
	public void Load()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015EC")]
	[Cpp2IlInjected.Address(RVA = "0x4A3440", Offset = "0x4A2440", VA = "0x1804A3440")]
	private void PrintDebugInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015ED")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LazySyncModel()
	{
	}
}
