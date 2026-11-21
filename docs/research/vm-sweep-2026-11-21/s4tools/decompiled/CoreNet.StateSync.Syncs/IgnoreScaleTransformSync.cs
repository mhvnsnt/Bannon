using CoreNet.StateSync.States;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.StateSync.Syncs;

[Cpp2IlInjected.Token(Token = "0x2000416")]
public class IgnoreScaleTransformSync : TransformSync
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400161D")]
	private TransformState _PrevState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400161E")]
	private Vector3 initalPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x400161F")]
	private Quaternion initalRotation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x4001620")]
	private bool _hasRecievedState;

	[Cpp2IlInjected.Token(Token = "0x6001627")]
	[Cpp2IlInjected.Address(RVA = "0x4A65D0", Offset = "0x4A55D0", VA = "0x1804A65D0", Slot = "6")]
	public override BaseState GetRefState()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001628")]
	[Cpp2IlInjected.Address(RVA = "0x4A6680", Offset = "0x4A5680", VA = "0x1804A6680", Slot = "5")]
	public override void AddState(BaseState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001629")]
	[Cpp2IlInjected.Address(RVA = "0x4A6700", Offset = "0x4A5700", VA = "0x1804A6700")]
	public new void AddState(TransformState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600162A")]
	[Cpp2IlInjected.Address(RVA = "0x4A69E0", Offset = "0x4A59E0", VA = "0x1804A69E0", Slot = "8")]
	protected override void UpdatePosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600162B")]
	[Cpp2IlInjected.Address(RVA = "0x4A6AC0", Offset = "0x4A5AC0", VA = "0x1804A6AC0")]
	private void Lerp()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600162C")]
	[Cpp2IlInjected.Address(RVA = "0x4A6B70", Offset = "0x4A5B70", VA = "0x1804A6B70")]
	private TransformState GetState(int preIndex, int postIndex)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600162D")]
	[Cpp2IlInjected.Address(RVA = "0x4A6BF0", Offset = "0x4A5BF0", VA = "0x1804A6BF0")]
	private TransformState GetState(int index)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600162E")]
	[Cpp2IlInjected.Address(RVA = "0x4A6C20", Offset = "0x4A5C20", VA = "0x1804A6C20")]
	private void SetTransformAbsolute(TransformState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600162F")]
	[Cpp2IlInjected.Address(RVA = "0x4A6D30", Offset = "0x4A5D30", VA = "0x1804A6D30")]
	protected new void SetTransform(TransformState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001630")]
	[Cpp2IlInjected.Address(RVA = "0x4A6F00", Offset = "0x4A5F00", VA = "0x1804A6F00")]
	private float GetTweenToLatest(float prevTimestep, float nextTimestep)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6001631")]
	[Cpp2IlInjected.Address(RVA = "0x4A6FA0", Offset = "0x4A5FA0", VA = "0x1804A6FA0")]
	private TransformState InterpStates(TransformState a, TransformState b)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001632")]
	[Cpp2IlInjected.Address(RVA = "0x4A7000", Offset = "0x4A6000", VA = "0x1804A7000")]
	private TransformState InterpStates(TransformState a, TransformState b, float alpha)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001633")]
	[Cpp2IlInjected.Address(RVA = "0x4A7350", Offset = "0x4A6350", VA = "0x1804A7350")]
	private bool StateMeaningfullyDifferent(TransformState state)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001634")]
	[Cpp2IlInjected.Address(RVA = "0x3E98E0", Offset = "0x3E88E0", VA = "0x1803E98E0")]
	public IgnoreScaleTransformSync()
	{
	}
}
