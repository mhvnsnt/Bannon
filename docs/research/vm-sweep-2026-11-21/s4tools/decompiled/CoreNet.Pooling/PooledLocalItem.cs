using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Pooling;

[Cpp2IlInjected.Token(Token = "0x2000393")]
public class PooledLocalItem : MonoBehaviour, IPooledItem
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001496")]
	protected bool _Active;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001497")]
	private string _Name;

	[Cpp2IlInjected.Token(Token = "0x1700018E")]
	public bool Pooled
	{
		[Cpp2IlInjected.Token(Token = "0x6001314")]
		[Cpp2IlInjected.Address(RVA = "0x485360", Offset = "0x484360", VA = "0x180485360", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000030")]
	public event RepoolHandler OnRepool
	{
		[Cpp2IlInjected.Token(Token = "0x6001315")]
		[Cpp2IlInjected.Address(RVA = "0x485370", Offset = "0x484370", VA = "0x180485370", Slot = "5")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001316")]
		[Cpp2IlInjected.Address(RVA = "0x485400", Offset = "0x484400", VA = "0x180485400", Slot = "6")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001317")]
	[Cpp2IlInjected.Address(RVA = "0x485490", Offset = "0x484490", VA = "0x180485490")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001318")]
	[Cpp2IlInjected.Address(RVA = "0x4854B0", Offset = "0x4844B0", VA = "0x1804854B0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001319")]
	[Cpp2IlInjected.Address(RVA = "0x3F90D0", Offset = "0x3F80D0", VA = "0x1803F90D0", Slot = "12")]
	public virtual void OnSpawn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600131A")]
	[Cpp2IlInjected.Address(RVA = "0x4854B0", Offset = "0x4844B0", VA = "0x1804854B0", Slot = "9")]
	public void Repool()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600131B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "13")]
	public virtual void PostSpawn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600131C")]
	[Cpp2IlInjected.Address(RVA = "0x4854D0", Offset = "0x4844D0", VA = "0x1804854D0", Slot = "10")]
	public void SetNamePrefix(string prefix)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600131D")]
	[Cpp2IlInjected.Address(RVA = "0x485530", Offset = "0x484530", VA = "0x180485530", Slot = "7")]
	public GameObject GetGameObject()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600131E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PooledLocalItem()
	{
	}
}
