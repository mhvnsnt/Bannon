using System;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x2000672")]
public class ObjectivePart : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002157")]
	[SerializeField]
	protected bool _needsHost;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x4002158")]
	[SerializeField]
	protected bool _retractable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002159")]
	public Func<NetBeast, ObjectivePart, bool> OnAchieved;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400215A")]
	public Func<NetBeast, ObjectivePart, bool> OnRetracted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400215B")]
	public Func<NetBeast, ObjectivePart, bool> UptoCheck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400215C")]
	[SerializeField]
	protected UnityEvent _onComplete;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400215D")]
	[SerializeField]
	protected UnityEvent _onRetract;

	[Cpp2IlInjected.Token(Token = "0x170003DA")]
	public virtual bool Active
	{
		[Cpp2IlInjected.Token(Token = "0x60026EB")]
		[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60026EC")]
	[Cpp2IlInjected.Address(RVA = "0x604CB0", Offset = "0x603CB0", VA = "0x180604CB0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026ED")]
	[Cpp2IlInjected.Address(RVA = "0x604D50", Offset = "0x603D50", VA = "0x180604D50", Slot = "5")]
	public virtual void OnComplete(NetBeast other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026EE")]
	[Cpp2IlInjected.Address(RVA = "0x604DA0", Offset = "0x603DA0", VA = "0x180604DA0", Slot = "6")]
	public virtual void OnRetract(NetBeast other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026EF")]
	[Cpp2IlInjected.Address(RVA = "0x6046B0", Offset = "0x6036B0", VA = "0x1806046B0")]
	public ObjectivePart()
	{
	}
}
