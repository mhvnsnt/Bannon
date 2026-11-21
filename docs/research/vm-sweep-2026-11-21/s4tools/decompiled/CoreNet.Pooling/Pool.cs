using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Pooling;

[Cpp2IlInjected.Token(Token = "0x2000392")]
public class Pool : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4001491")]
	public const float BIG_NUMBER = -200f;

	[Cpp2IlInjected.Token(Token = "0x4001492")]
	public static readonly Vector3 DEAD_ZONE;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001493")]
	public GameObject Prefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001494")]
	private Queue<IPooledItem> _InactiveItems;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001495")]
	[SerializeField]
	private List<GameObject> _Pool;

	[Cpp2IlInjected.Token(Token = "0x1700018C")]
	public int PoolCount
	{
		[Cpp2IlInjected.Token(Token = "0x6001309")]
		[Cpp2IlInjected.Address(RVA = "0x483FB0", Offset = "0x482FB0", VA = "0x180483FB0")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700018D")]
	public int FreeItems
	{
		[Cpp2IlInjected.Token(Token = "0x600130A")]
		[Cpp2IlInjected.Address(RVA = "0x483FF0", Offset = "0x482FF0", VA = "0x180483FF0")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600130B")]
	[Cpp2IlInjected.Address(RVA = "0x484030", Offset = "0x483030", VA = "0x180484030")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600130C")]
	[Cpp2IlInjected.Address(RVA = "0x4843B0", Offset = "0x4833B0", VA = "0x1804843B0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600130D")]
	[Cpp2IlInjected.Address(RVA = "0x484650", Offset = "0x483650", VA = "0x180484650")]
	public void Add()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600130E")]
	[Cpp2IlInjected.Address(RVA = "0x484950", Offset = "0x483950", VA = "0x180484950")]
	public void Remove()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600130F")]
	[Cpp2IlInjected.Address(RVA = "0x484A20", Offset = "0x483A20", VA = "0x180484A20")]
	public IPooledItem GetNext()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001310")]
	[Cpp2IlInjected.Address(RVA = "0x484C90", Offset = "0x483C90", VA = "0x180484C90")]
	public void EnsurePoolParity()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001311")]
	[Cpp2IlInjected.Address(RVA = "0x4850C0", Offset = "0x4840C0", VA = "0x1804850C0")]
	private void OnItemRepool(IPooledItem item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001312")]
	[Cpp2IlInjected.Address(RVA = "0x485260", Offset = "0x484260", VA = "0x180485260")]
	public Pool()
	{
	}
}
