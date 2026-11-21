using CoreNet.StateSync.Routers;
using CoreNet.StateSync.States;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.Syncs;

[Cpp2IlInjected.Token(Token = "0x2000415")]
public abstract class BaseSync : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4001617")]
	public const int BUFFER_SIZE = 30;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001618")]
	public bool Lazy;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001619")]
	public float _SyncClockTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400161A")]
	public bool _UpdateOnFixed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x400161B")]
	public float FPS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400161C")]
	public BaseSyncRouter _routerFootprint;

	[Cpp2IlInjected.Token(Token = "0x6001619")]
	[Cpp2IlInjected.Address(RVA = "0x4A5FD0", Offset = "0x4A4FD0", VA = "0x1804A5FD0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600161A")]
	[Cpp2IlInjected.Address(RVA = "0x4A5FF0", Offset = "0x4A4FF0", VA = "0x1804A5FF0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600161B")]
	[Cpp2IlInjected.Address(RVA = "0x4A6180", Offset = "0x4A5180", VA = "0x1804A6180")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600161C")]
	[Cpp2IlInjected.Address(RVA = "0x4A6320", Offset = "0x4A5320", VA = "0x1804A6320")]
	public void FixedUpdateImpl()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600161D")]
	[Cpp2IlInjected.Address(RVA = "0x4A6330", Offset = "0x4A5330", VA = "0x1804A6330")]
	public void UpdateImpl()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600161E")]
	[Cpp2IlInjected.Address(RVA = "0x4A6340", Offset = "0x4A5340", VA = "0x1804A6340")]
	private bool FPSLow()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600161F")]
	[Cpp2IlInjected.Address(RVA = "0x4A63B0", Offset = "0x4A53B0", VA = "0x1804A63B0")]
	public void TryUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001620")]
	[Cpp2IlInjected.Address(RVA = "0x4A6510", Offset = "0x4A5510", VA = "0x1804A6510")]
	private void UpdateRemoteClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001621")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public virtual void SetSyncing(bool syncing, bool isServer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001622")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract void AddState(BaseState state);

	[Cpp2IlInjected.Token(Token = "0x6001623")]
	[Cpp2IlInjected.Address(Slot = "6")]
	public abstract BaseState GetRefState();

	[Cpp2IlInjected.Token(Token = "0x6001624")]
	[Cpp2IlInjected.Address(Slot = "7")]
	public abstract void Init();

	[Cpp2IlInjected.Token(Token = "0x6001625")]
	[Cpp2IlInjected.Address(Slot = "8")]
	protected abstract void UpdatePosition();

	[Cpp2IlInjected.Token(Token = "0x6001626")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected BaseSync()
	{
	}
}
