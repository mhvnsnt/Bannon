using Cpp2IlInjected;
using UnityEngine;

namespace Stages._Prototype.Scripts;

[Cpp2IlInjected.Token(Token = "0x200030F")]
public class SimpleBuoyancyCollider : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40010D9")]
	public SimpleBuoyancy Buoyancy;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40010DA")]
	protected Liquid _currentLiquid;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40010DB")]
	protected Collider m_PhysicsCollider;

	[Cpp2IlInjected.Token(Token = "0x17000144")]
	public Liquid Liquid
	{
		[Cpp2IlInjected.Token(Token = "0x6000FB6")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000FB7")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DD0", Offset = "0x3D4DD0", VA = "0x1803D5DD0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000145")]
	public Collider RegisteredCollider
	{
		[Cpp2IlInjected.Token(Token = "0x6000FB8")]
		[Cpp2IlInjected.Address(RVA = "0x4155C0", Offset = "0x4145C0", VA = "0x1804155C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000FB9")]
	[Cpp2IlInjected.Address(RVA = "0x4156D0", Offset = "0x4146D0", VA = "0x1804156D0", Slot = "4")]
	protected virtual void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FBA")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	protected virtual void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FBB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	protected virtual void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FBC")]
	[Cpp2IlInjected.Address(RVA = "0x415D50", Offset = "0x414D50", VA = "0x180415D50")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FBD")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SimpleBuoyancyCollider()
	{
	}
}
