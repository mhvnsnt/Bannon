using System;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Femur;
using GB.Game.Health.Events;
using UnityEngine;

namespace GB.Game.Health;

[Cpp2IlInjected.Token(Token = "0x200068E")]
public class HealthTracker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021AC")]
	[SerializeField]
	private bool _serverOnly;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021AD")]
	private ChangeEvent _changed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021AE")]
	private ChangeEffectEvent _multiply;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40021AF")]
	private DeathEvent _death;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40021B4")]
	[SerializeField]
	private float _healthMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x40021B5")]
	private float _health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40021B6")]
	private bool _dead;

	[Cpp2IlInjected.FieldOffset(Offset = "0x61")]
	[Cpp2IlInjected.Token(Token = "0x40021B7")]
	[SerializeField]
	public bool _resurrectable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40021B8")]
	private Actor _lastHitActor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40021B9")]
	[SerializeField]
	private bool _overrideListeners;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40021BA")]
	[SerializeField]
	private GameObject[] _overrideChangeListeners;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40021BB")]
	[SerializeField]
	private GameObject[] _overrideChangeEffectListeners;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40021BC")]
	[SerializeField]
	private GameObject[] _overrideDeathListeners;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x40021BD")]
	[SerializeField]
	private GameObject[] _overrideResurrectedListeners;

	[Cpp2IlInjected.Token(Token = "0x170003E5")]
	public float Health
	{
		[Cpp2IlInjected.Token(Token = "0x6002775")]
		[Cpp2IlInjected.Address(RVA = "0x60BC10", Offset = "0x60AC10", VA = "0x18060BC10")]
		get
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003E6")]
	public float HealthMax
	{
		[Cpp2IlInjected.Token(Token = "0x6002776")]
		[Cpp2IlInjected.Address(RVA = "0x60BC20", Offset = "0x60AC20", VA = "0x18060BC20")]
		get
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003E7")]
	public bool Dead
	{
		[Cpp2IlInjected.Token(Token = "0x6002777")]
		[Cpp2IlInjected.Address(RVA = "0x4EF7D0", Offset = "0x4EE7D0", VA = "0x1804EF7D0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003E8")]
	public bool Resurrectable
	{
		[Cpp2IlInjected.Token(Token = "0x6002778")]
		[Cpp2IlInjected.Address(RVA = "0x60BC30", Offset = "0x60AC30", VA = "0x18060BC30")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000073")]
	public event Action<ChangeEvent> OnChanged
	{
		[Cpp2IlInjected.Token(Token = "0x600276D")]
		[Cpp2IlInjected.Address(RVA = "0x60B390", Offset = "0x60A390", VA = "0x18060B390")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600276E")]
		[Cpp2IlInjected.Address(RVA = "0x60B4A0", Offset = "0x60A4A0", VA = "0x18060B4A0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000074")]
	public event Action<ChangeEffectEvent> OnChangedEffect
	{
		[Cpp2IlInjected.Token(Token = "0x600276F")]
		[Cpp2IlInjected.Address(RVA = "0x60B5B0", Offset = "0x60A5B0", VA = "0x18060B5B0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002770")]
		[Cpp2IlInjected.Address(RVA = "0x60B6C0", Offset = "0x60A6C0", VA = "0x18060B6C0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000075")]
	public event Action<DeathEvent> OnDeath
	{
		[Cpp2IlInjected.Token(Token = "0x6002771")]
		[Cpp2IlInjected.Address(RVA = "0x60B7D0", Offset = "0x60A7D0", VA = "0x18060B7D0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002772")]
		[Cpp2IlInjected.Address(RVA = "0x60B8E0", Offset = "0x60A8E0", VA = "0x18060B8E0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000076")]
	public event Action<ChangeEvent> OnResurrected
	{
		[Cpp2IlInjected.Token(Token = "0x6002773")]
		[Cpp2IlInjected.Address(RVA = "0x60B9F0", Offset = "0x60A9F0", VA = "0x18060B9F0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002774")]
		[Cpp2IlInjected.Address(RVA = "0x60BB00", Offset = "0x60AB00", VA = "0x18060BB00")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002779")]
	[Cpp2IlInjected.Address(RVA = "0x60BC40", Offset = "0x60AC40", VA = "0x18060BC40")]
	public HealthTracker()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600277A")]
	[Cpp2IlInjected.Address(RVA = "0x60BDD0", Offset = "0x60ADD0", VA = "0x18060BDD0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600277B")]
	[Cpp2IlInjected.Address(RVA = "0x60BDE0", Offset = "0x60ADE0", VA = "0x18060BDE0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600277C")]
	[Cpp2IlInjected.Address(RVA = "0x60BE80", Offset = "0x60AE80", VA = "0x18060BE80")]
	protected void RefindListeners()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600277D")]
	[Cpp2IlInjected.Address(RVA = "0x60CF30", Offset = "0x60BF30", VA = "0x18060CF30")]
	public void Kill([Optional] InteractableObject interactable, [Optional] Actor actor, [Optional] Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600277E")]
	[Cpp2IlInjected.Address(RVA = "0x60CF60", Offset = "0x60BF60", VA = "0x18060CF60")]
	public void ChangeHealth(float value, [Optional] InteractableObject interactable, [Optional] Actor actor, [Optional] Collision collision, bool pure = false)
	{
	}
}
