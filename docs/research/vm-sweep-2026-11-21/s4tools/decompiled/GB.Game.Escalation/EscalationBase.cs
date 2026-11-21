using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x200065C")]
public abstract class EscalationBase : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002110")]
	[HideInInspector]
	public EscalationType escalationType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002111")]
	[HideInInspector]
	public EscalationEvent OnActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002112")]
	protected EscalationManager _manager;

	[Cpp2IlInjected.Token(Token = "0x6002692")]
	[Cpp2IlInjected.Address(RVA = "0x600B10", Offset = "0x5FFB10", VA = "0x180600B10")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002693")]
	[Cpp2IlInjected.Address(RVA = "0x600CF0", Offset = "0x5FFCF0", VA = "0x180600CF0")]
	private void EscalationManager_OnSetupComplete()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002694")]
	[Cpp2IlInjected.Address(RVA = "0x600CF0", Offset = "0x5FFCF0", VA = "0x180600CF0")]
	private void Register()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002695")]
	[Cpp2IlInjected.Address(RVA = "0x600DE0", Offset = "0x5FFDE0", VA = "0x180600DE0")]
	public bool TryActivate()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002696")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	protected virtual void OnInitialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002697")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "5")]
	protected virtual bool CanRegister()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002698")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "6")]
	protected virtual bool CanActivate()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002699")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "7")]
	public virtual void OnUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600269A")]
	[Cpp2IlInjected.Address(RVA = "0x600E20", Offset = "0x5FFE20", VA = "0x180600E20")]
	protected EscalationBase()
	{
	}
}
