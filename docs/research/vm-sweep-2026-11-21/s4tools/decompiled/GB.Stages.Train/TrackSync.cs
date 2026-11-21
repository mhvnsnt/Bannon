using CoreNet.StateSync.States;
using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Train;

[Cpp2IlInjected.Token(Token = "0x2000539")]
public class TrackSync : TransformSync
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001B17")]
	[SerializeField]
	private TrackPool _trackPool;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001B18")]
	private TrackMover _lastTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001B19")]
	private TrackSyncState refTrackState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001B1A")]
	protected Rigidbody _rigidbody;

	[Cpp2IlInjected.Token(Token = "0x6001DDC")]
	[Cpp2IlInjected.Address(RVA = "0x55A1F0", Offset = "0x5591F0", VA = "0x18055A1F0", Slot = "7")]
	public override void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DDD")]
	[Cpp2IlInjected.Address(RVA = "0x55A3D0", Offset = "0x5593D0", VA = "0x18055A3D0", Slot = "5")]
	public override void AddState(BaseState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DDE")]
	[Cpp2IlInjected.Address(RVA = "0x55A6F0", Offset = "0x5596F0", VA = "0x18055A6F0")]
	private bool StateMeaningfullyDifferent(TrackSyncState state)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DDF")]
	[Cpp2IlInjected.Address(RVA = "0x55A8F0", Offset = "0x5598F0", VA = "0x18055A8F0")]
	protected TransformState GetState(int preIndex, int postIndex)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001DE0")]
	[Cpp2IlInjected.Address(RVA = "0x55AF50", Offset = "0x559F50", VA = "0x18055AF50")]
	protected TrackSyncState GetState(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001DE1")]
	[Cpp2IlInjected.Address(RVA = "0x55B000", Offset = "0x55A000", VA = "0x18055B000", Slot = "6")]
	public override BaseState GetRefState()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001DE2")]
	[Cpp2IlInjected.Address(RVA = "0x55B100", Offset = "0x55A100", VA = "0x18055B100", Slot = "8")]
	protected override void UpdatePosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DE3")]
	[Cpp2IlInjected.Address(RVA = "0x55B430", Offset = "0x55A430", VA = "0x18055B430")]
	private void UpdateChain()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DE4")]
	[Cpp2IlInjected.Address(RVA = "0x55B9A0", Offset = "0x55A9A0", VA = "0x18055B9A0")]
	public byte PickTarget()
	{
		return default(byte);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DE5")]
	[Cpp2IlInjected.Address(RVA = "0x55BB40", Offset = "0x55AB40", VA = "0x18055BB40")]
	public Vector3 TargetPosition()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DE6")]
	[Cpp2IlInjected.Address(RVA = "0x55BD00", Offset = "0x55AD00", VA = "0x18055BD00")]
	public Quaternion TargetRotation()
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DE7")]
	[Cpp2IlInjected.Address(RVA = "0x55BEB0", Offset = "0x55AEB0", VA = "0x18055BEB0")]
	public Vector3 TargetScale()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DE8")]
	[Cpp2IlInjected.Address(RVA = "0x55C0C0", Offset = "0x55B0C0", VA = "0x18055C0C0", Slot = "12")]
	protected override void SetPosition(Vector3 position, bool teleport = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DE9")]
	[Cpp2IlInjected.Address(RVA = "0x55C230", Offset = "0x55B230", VA = "0x18055C230", Slot = "13")]
	protected override void SetRotation(Quaternion rotation, bool teleport = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DEA")]
	[Cpp2IlInjected.Address(RVA = "0x55C390", Offset = "0x55B390", VA = "0x18055C390")]
	public TrackSync()
	{
	}
}
