using CoreNet.StateSync.States;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.Syncs;

[Cpp2IlInjected.Token(Token = "0x2000419")]
public class TransformSync : BaseSync
{
	[Cpp2IlInjected.Token(Token = "0x400162A")]
	public const float SNAP_THRESHOLD = 10f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400162B")]
	public int StateCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x400162C")]
	private float _LastLerp;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400162D")]
	private TransformState _PrevState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400162E")]
	protected TransformState[] _StateBuffer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400162F")]
	protected TransformState refState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001630")]
	private Vector3 initalPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4001631")]
	private Quaternion initalRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4001632")]
	private bool _hasRecievedState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001633")]
	[HideInInspector]
	public Transform parent;

	[Cpp2IlInjected.Token(Token = "0x170001BA")]
	public virtual Vector3 CurrentPosition
	{
		[Cpp2IlInjected.Token(Token = "0x6001649")]
		[Cpp2IlInjected.Address(RVA = "0x4A9050", Offset = "0x4A8050", VA = "0x1804A9050", Slot = "9")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001BB")]
	public virtual Quaternion CurrentRotation
	{
		[Cpp2IlInjected.Token(Token = "0x600164A")]
		[Cpp2IlInjected.Address(RVA = "0x4A92A0", Offset = "0x4A82A0", VA = "0x1804A92A0", Slot = "10")]
		get
		{
			return default(Quaternion);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001BC")]
	public virtual Vector3 CurrentScale
	{
		[Cpp2IlInjected.Token(Token = "0x600164B")]
		[Cpp2IlInjected.Address(RVA = "0x4A95A0", Offset = "0x4A85A0", VA = "0x1804A95A0", Slot = "11")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600164C")]
	[Cpp2IlInjected.Address(RVA = "0x4A9670", Offset = "0x4A8670", VA = "0x1804A9670", Slot = "6")]
	public override BaseState GetRefState()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600164D")]
	[Cpp2IlInjected.Address(RVA = "0x4A9720", Offset = "0x4A8720", VA = "0x1804A9720", Slot = "5")]
	public override void AddState(BaseState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600164E")]
	[Cpp2IlInjected.Address(RVA = "0x4A97A0", Offset = "0x4A87A0", VA = "0x1804A97A0")]
	public void AddState(TransformState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600164F")]
	[Cpp2IlInjected.Address(RVA = "0x4A9A90", Offset = "0x4A8A90", VA = "0x1804A9A90", Slot = "7")]
	public override void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001650")]
	[Cpp2IlInjected.Address(RVA = "0x4A9E10", Offset = "0x4A8E10", VA = "0x1804A9E10", Slot = "8")]
	protected override void UpdatePosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001651")]
	[Cpp2IlInjected.Address(RVA = "0x4A9EF0", Offset = "0x4A8EF0", VA = "0x1804A9EF0")]
	private void Lerp()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001652")]
	[Cpp2IlInjected.Address(RVA = "0x4A9FA0", Offset = "0x4A8FA0", VA = "0x1804A9FA0")]
	private TransformState GetState(int preIndex, int postIndex)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001653")]
	[Cpp2IlInjected.Address(RVA = "0x4A6BF0", Offset = "0x4A5BF0", VA = "0x1804A6BF0")]
	private TransformState GetState(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001654")]
	[Cpp2IlInjected.Address(RVA = "0x4AA020", Offset = "0x4A9020", VA = "0x1804AA020")]
	private void SetTransformAbsolute(TransformState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001655")]
	[Cpp2IlInjected.Address(RVA = "0x4AA160", Offset = "0x4A9160", VA = "0x1804AA160")]
	protected void SetTransform(TransformState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001656")]
	[Cpp2IlInjected.Address(RVA = "0x4AA350", Offset = "0x4A9350", VA = "0x1804AA350")]
	private float GetTweenToLatest(float prevTimestep, float nextTimestep)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6001657")]
	[Cpp2IlInjected.Address(RVA = "0x4AA3F0", Offset = "0x4A93F0", VA = "0x1804AA3F0")]
	private TransformState InterpStates(TransformState a, TransformState b)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001658")]
	[Cpp2IlInjected.Address(RVA = "0x4AA450", Offset = "0x4A9450", VA = "0x1804AA450")]
	private TransformState InterpStates(TransformState a, TransformState b, float alpha)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001659")]
	[Cpp2IlInjected.Address(RVA = "0x4A7350", Offset = "0x4A6350", VA = "0x1804A7350")]
	private bool StateMeaningfullyDifferent(TransformState state)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600165A")]
	[Cpp2IlInjected.Address(RVA = "0x4AA7A0", Offset = "0x4A97A0", VA = "0x1804AA7A0")]
	private void PrintAllBuffers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600165B")]
	[Cpp2IlInjected.Address(RVA = "0x4AA970", Offset = "0x4A9970", VA = "0x1804AA970")]
	protected void ShuffleBuffer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600165C")]
	[Cpp2IlInjected.Address(RVA = "0x4AAA20", Offset = "0x4A9A20", VA = "0x1804AAA20", Slot = "12")]
	protected virtual void SetPosition(Vector3 position, bool teleport = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600165D")]
	[Cpp2IlInjected.Address(RVA = "0x4AAC70", Offset = "0x4A9C70", VA = "0x1804AAC70", Slot = "13")]
	protected virtual void SetRotation(Quaternion rotation, bool teleport = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600165E")]
	[Cpp2IlInjected.Address(RVA = "0x4AAF00", Offset = "0x4A9F00", VA = "0x1804AAF00", Slot = "14")]
	protected virtual void SetScale(Vector3 scale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600165F")]
	[Cpp2IlInjected.Address(RVA = "0x4AAFC0", Offset = "0x4A9FC0", VA = "0x1804AAFC0", Slot = "15")]
	public virtual void BlitzBuffer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001660")]
	[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
	public TransformState[] GetStateBuffer()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001661")]
	[Cpp2IlInjected.Address(RVA = "0x4AAFD0", Offset = "0x4A9FD0", VA = "0x1804AAFD0")]
	public TransformSync()
	{
	}
}
