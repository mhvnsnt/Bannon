using Cpp2IlInjected;
using UnityEngine;

namespace GB.FSM;

[Cpp2IlInjected.Token(Token = "0x2000519")]
public class StateMachine : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001A4C")]
	public string StateName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001A4D")]
	protected BaseState currentState;

	[Cpp2IlInjected.Token(Token = "0x6001D1C")]
	[Cpp2IlInjected.Address(RVA = "0x527080", Offset = "0x526080", VA = "0x180527080")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D1D")]
	[Cpp2IlInjected.Address(RVA = "0x5271A0", Offset = "0x5261A0", VA = "0x1805271A0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D1E")]
	[Cpp2IlInjected.Address(RVA = "0x5272A0", Offset = "0x5262A0", VA = "0x1805272A0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D1F")]
	[Cpp2IlInjected.Address(RVA = "0x5273A0", Offset = "0x5263A0", VA = "0x1805273A0")]
	private void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D20")]
	[Cpp2IlInjected.Address(RVA = "0x5274A0", Offset = "0x5264A0", VA = "0x1805274A0")]
	private void ExitState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D21")]
	[Cpp2IlInjected.Address(RVA = "0x5275A0", Offset = "0x5265A0", VA = "0x1805275A0")]
	private void EnterState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D22")]
	[Cpp2IlInjected.Address(RVA = "0x5276B0", Offset = "0x5266B0", VA = "0x1805276B0", Slot = "4")]
	public virtual void ChangeState(BaseState newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D23")]
	[Cpp2IlInjected.Address(RVA = "0x5278B0", Offset = "0x5268B0", VA = "0x1805278B0", Slot = "5")]
	protected virtual BaseState GetInitialState()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001D24")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public StateMachine()
	{
	}
}
