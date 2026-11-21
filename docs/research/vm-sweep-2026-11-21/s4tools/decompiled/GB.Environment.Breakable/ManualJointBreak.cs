using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Environment.Breakable;

[Cpp2IlInjected.Token(Token = "0x2000821")]
public class ManualJointBreak : MonoBehaviour, IBreakable
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002931")]
	[SerializeField]
	private Joint _joint;

	[Cpp2IlInjected.Token(Token = "0x17000518")]
	public bool IsBroken
	{
		[Cpp2IlInjected.Token(Token = "0x60031E2")]
		[Cpp2IlInjected.Address(RVA = "0x6EF760", Offset = "0x6EE760", VA = "0x1806EF760", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400009F")]
	public event IBreakable.BreakableEvent OnBroken
	{
		[Cpp2IlInjected.Token(Token = "0x60031E0")]
		[Cpp2IlInjected.Address(RVA = "0x6EF640", Offset = "0x6EE640", VA = "0x1806EF640", Slot = "6")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60031E1")]
		[Cpp2IlInjected.Address(RVA = "0x6EF6D0", Offset = "0x6EE6D0", VA = "0x1806EF6D0", Slot = "7")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60031E3")]
	[Cpp2IlInjected.Address(RVA = "0x6EF8C0", Offset = "0x6EE8C0", VA = "0x1806EF8C0")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031E4")]
	[Cpp2IlInjected.Address(RVA = "0x6EF9D0", Offset = "0x6EE9D0", VA = "0x1806EF9D0", Slot = "5")]
	public void Break()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031E5")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ManualJointBreak()
	{
	}
}
