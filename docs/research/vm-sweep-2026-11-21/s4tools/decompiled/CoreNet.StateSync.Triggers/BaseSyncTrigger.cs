using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.Triggers;

[Cpp2IlInjected.Token(Token = "0x200040B")]
public abstract class BaseSyncTrigger : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200040C")]
	public delegate void SyncHandler();

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40015FC")]
	protected bool _Syncing;

	[Cpp2IlInjected.Token(Token = "0x170001B2")]
	public bool Syncing
	{
		[Cpp2IlInjected.Token(Token = "0x60015F2")]
		[Cpp2IlInjected.Address(RVA = "0x3E68F0", Offset = "0x3E58F0", VA = "0x1803E68F0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400003D")]
	public event SyncHandler OnStartSync
	{
		[Cpp2IlInjected.Token(Token = "0x60015EE")]
		[Cpp2IlInjected.Address(RVA = "0x4A3840", Offset = "0x4A2840", VA = "0x1804A3840")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60015EF")]
		[Cpp2IlInjected.Address(RVA = "0x4A38D0", Offset = "0x4A28D0", VA = "0x1804A38D0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400003E")]
	public event SyncHandler OnStopSync
	{
		[Cpp2IlInjected.Token(Token = "0x60015F0")]
		[Cpp2IlInjected.Address(RVA = "0x4A3960", Offset = "0x4A2960", VA = "0x1804A3960")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60015F1")]
		[Cpp2IlInjected.Address(RVA = "0x4A39F0", Offset = "0x4A29F0", VA = "0x1804A39F0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60015F3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015F4")]
	[Cpp2IlInjected.Address(RVA = "0x4A3A80", Offset = "0x4A2A80", VA = "0x1804A3A80", Slot = "4")]
	public virtual void OverrideSync(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015F5")]
	[Cpp2IlInjected.Address(RVA = "0x4A3A90", Offset = "0x4A2A90", VA = "0x1804A3A90")]
	public void TriggerStartSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015F6")]
	[Cpp2IlInjected.Address(RVA = "0x4A3AB0", Offset = "0x4A2AB0", VA = "0x1804A3AB0")]
	public void TriggerStopSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015F7")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected BaseSyncTrigger()
	{
	}
}
