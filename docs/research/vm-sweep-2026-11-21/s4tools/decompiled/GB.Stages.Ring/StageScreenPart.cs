using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Ring;

[Cpp2IlInjected.Token(Token = "0x2000545")]
public abstract class StageScreenPart : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001B75")]
	[SerializeField]
	protected StageScreenPartManager _manager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001B76")]
	[SerializeField]
	private bool _show;

	[Cpp2IlInjected.Token(Token = "0x17000296")]
	public bool Show
	{
		[Cpp2IlInjected.Token(Token = "0x6001E53")]
		[Cpp2IlInjected.Address(RVA = "0x497900", Offset = "0x496900", VA = "0x180497900")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001E54")]
	[Cpp2IlInjected.Address(RVA = "0x4ECD40", Offset = "0x4EBD40", VA = "0x1804ECD40")]
	public void SetShow(bool show)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E55")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public virtual void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E56")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract void OnFocusGained();

	[Cpp2IlInjected.Token(Token = "0x6001E57")]
	[Cpp2IlInjected.Address(Slot = "6")]
	public abstract void OnFocusLossed();

	[Cpp2IlInjected.Token(Token = "0x6001E58")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "7")]
	public virtual void UpdateActive()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E59")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public virtual void Cleanup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E5A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected StageScreenPart()
	{
	}
}
