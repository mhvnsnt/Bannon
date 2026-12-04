using CoreNet.StateSync.States;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200024B")]
public class TrackSyncState : TransformState
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000B6D")]
	public byte SyncTarget;

	[Cpp2IlInjected.Token(Token = "0x6000BED")]
	[Cpp2IlInjected.Address(RVA = "0x7924C0", Offset = "0x7914C0", VA = "0x1807924C0")]
	public TrackSyncState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BEE")]
	[Cpp2IlInjected.Address(RVA = "0x792550", Offset = "0x791550", VA = "0x180792550")]
	public TrackSyncState(float timestamp, Vector3 position, Quaternion rotation, Vector3 scale, byte syncTarget)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BEF")]
	[Cpp2IlInjected.Address(RVA = "0x7925D0", Offset = "0x7915D0", VA = "0x1807925D0")]
	public void Set(TrackSyncState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BF0")]
	[Cpp2IlInjected.Address(RVA = "0x792630", Offset = "0x791630", VA = "0x180792630")]
	public void Set(float timestamp, Vector3 position, Quaternion rotation, Vector3 scale, byte syncTarget)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BF1")]
	[Cpp2IlInjected.Address(RVA = "0x792670", Offset = "0x791670", VA = "0x180792670", Slot = "3")]
	public override string ToString()
	{
		return null;
	}
}
