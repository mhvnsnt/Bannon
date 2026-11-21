using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;
using UnityEngine.UI;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x2000356")]
public class StatusHandeler : NetworkBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000357")]
	private struct Damage
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001361")]
		public InteractableObject.Damage _type;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4001362")]
		public float _amount;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001363")]
		public GameObject _causer;

		[Cpp2IlInjected.Token(Token = "0x60011DC")]
		[Cpp2IlInjected.Address(RVA = "0x46B390", Offset = "0x46A390", VA = "0x18046B390")]
		public Damage(InteractableObject.Damage type, float amount, GameObject causer)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001333")]
	[HideInInspector]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001334")]
	public bool initialized;

	[Cpp2IlInjected.FieldOffset(Offset = "0x39")]
	[Cpp2IlInjected.Token(Token = "0x4001335")]
	public bool canDie;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3A")]
	[Cpp2IlInjected.Token(Token = "0x4001336")]
	public bool forceDie;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001337")]
	[HideInInspector]
	public float healthDamage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001338")]
	[HideInInspector]
	public float staminaDamage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001339")]
	public List<string> damageCausers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400133A")]
	[SyncVar]
	private float m_health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x400133B")]
	[SyncVar]
	private float m_stamina;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400133C")]
	public float maxHealth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x400133D")]
	public float maxStamina;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400133E")]
	public float healthRegeneration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x400133F")]
	public float staminaRegeneration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001340")]
	public float lastHealth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4001341")]
	public float lastStamina;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001342")]
	public float painThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001343")]
	public float knockoutThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001344")]
	public bool invulnerable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x79")]
	[Cpp2IlInjected.Token(Token = "0x4001345")]
	public bool immortal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4001346")]
	[HideInInspector]
	public float dmgModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001347")]
	[HideInInspector]
	public float unconsciousTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4001348")]
	private float maxUnconsciousTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001349")]
	private float minUnconsciousTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x400134A")]
	private float invincibleTimer;

	[Cpp2IlInjected.Token(Token = "0x400134B")]
	private const float kInvincibleTime = 2f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400134C")]
	public GameObject statusBarPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x400134D")]
	[HideInInspector]
	public Transform statusBarTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x400134E")]
	private Image healthBarFill;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x400134F")]
	private Image healthBarBack;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4001350")]
	private Image staminaBarFill;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001351")]
	private Image staminaBarBack;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001352")]
	private Image unconsciousBarFill;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4001353")]
	private Image unconsciousBarBack;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4001354")]
	private float displayTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4001355")]
	public float displayTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4001356")]
	public bool showStatusBar;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD9")]
	[Cpp2IlInjected.Token(Token = "0x4001357")]
	private bool dying;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDA")]
	[Cpp2IlInjected.Token(Token = "0x4001358")]
	public bool blockAudioEvents;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4001359")]
	private GlobalManager globalManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x400135A")]
	public GameObject nameBarPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x400135B")]
	public float _damageModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x400135C")]
	private Damage[] damageTypes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x400135D")]
	private int numOfDamageTypes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x104")]
	[Cpp2IlInjected.Token(Token = "0x400135E")]
	private bool hasDamageTypes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x400135F")]
	private float staminaVibrateTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10C")]
	[Cpp2IlInjected.Token(Token = "0x4001360")]
	private bool alwaysDrain;

	[Cpp2IlInjected.Token(Token = "0x1700016F")]
	public float health
	{
		[Cpp2IlInjected.Token(Token = "0x60011BF")]
		[Cpp2IlInjected.Address(RVA = "0x4678B0", Offset = "0x4668B0", VA = "0x1804678B0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x60011C0")]
		[Cpp2IlInjected.Address(RVA = "0x4678C0", Offset = "0x4668C0", VA = "0x1804678C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000170")]
	public float stamina
	{
		[Cpp2IlInjected.Token(Token = "0x60011C1")]
		[Cpp2IlInjected.Address(RVA = "0x467930", Offset = "0x466930", VA = "0x180467930")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x60011C2")]
		[Cpp2IlInjected.Address(RVA = "0x467940", Offset = "0x466940", VA = "0x180467940")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000171")]
	public float Networkm_health
	{
		[Cpp2IlInjected.Token(Token = "0x60011D5")]
		[Cpp2IlInjected.Address(RVA = "0x4678B0", Offset = "0x4668B0", VA = "0x1804678B0")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x60011D6")]
		[Cpp2IlInjected.Address(RVA = "0x46B120", Offset = "0x46A120", VA = "0x18046B120")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000172")]
	public float Networkm_stamina
	{
		[Cpp2IlInjected.Token(Token = "0x60011D7")]
		[Cpp2IlInjected.Address(RVA = "0x467930", Offset = "0x466930", VA = "0x180467930")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x60011D8")]
		[Cpp2IlInjected.Address(RVA = "0x46B180", Offset = "0x46A180", VA = "0x18046B180")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60011C3")]
	[Cpp2IlInjected.Address(RVA = "0x4679B0", Offset = "0x4669B0", VA = "0x1804679B0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011C4")]
	[Cpp2IlInjected.Address(RVA = "0x468390", Offset = "0x467390", VA = "0x180468390")]
	public void AddDamage(InteractableObject.Damage type, float damage, GameObject causer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011C5")]
	[Cpp2IlInjected.Address(RVA = "0x4684E0", Offset = "0x4674E0", VA = "0x1804684E0")]
	public void ClearDamageTypes()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011C6")]
	[Cpp2IlInjected.Address(RVA = "0x468500", Offset = "0x467500", VA = "0x180468500")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011C7")]
	[Cpp2IlInjected.Address(RVA = "0x468A40", Offset = "0x467A40", VA = "0x180468A40")]
	public void UpdateHealth()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011C8")]
	[Cpp2IlInjected.Address(RVA = "0x469280", Offset = "0x468280", VA = "0x180469280")]
	private void KillBeast()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011C9")]
	[Cpp2IlInjected.Address(RVA = "0x469440", Offset = "0x468440", VA = "0x180469440")]
	public void SetMaxUnconsciousTime(float time)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011CA")]
	[Cpp2IlInjected.Address(RVA = "0x469460", Offset = "0x468460", VA = "0x180469460")]
	private void CheckForDamageAchievements()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011CB")]
	[Cpp2IlInjected.Address(RVA = "0x469740", Offset = "0x468740", VA = "0x180469740")]
	public void UpdateStamina()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011CC")]
	[Cpp2IlInjected.Address(RVA = "0x469A10", Offset = "0x468A10", VA = "0x180469A10")]
	public void UpdateGrab()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011CD")]
	[Cpp2IlInjected.Address(RVA = "0x46A620", Offset = "0x469620", VA = "0x18046A620")]
	public void CheckConscious()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011CE")]
	[Cpp2IlInjected.Address(RVA = "0x46A7A0", Offset = "0x4697A0", VA = "0x18046A7A0")]
	public void UpdateBars()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011CF")]
	[Cpp2IlInjected.Address(RVA = "0x46AC70", Offset = "0x469C70", VA = "0x18046AC70")]
	public void Kill()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011D0")]
	[Cpp2IlInjected.Address(RVA = "0x46AD00", Offset = "0x469D00", VA = "0x18046AD00")]
	public bool TryKill(bool forceKillImmortal, [Optional] Action killCallback)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60011D1")]
	[Cpp2IlInjected.Address(RVA = "0x46ADC0", Offset = "0x469DC0", VA = "0x18046ADC0")]
	public void Resurrect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011D2")]
	[Cpp2IlInjected.Address(RVA = "0x46AE20", Offset = "0x469E20", VA = "0x18046AE20")]
	private Quaternion GetForwardRotation()
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x60011D3")]
	[Cpp2IlInjected.Address(RVA = "0x46B070", Offset = "0x46A070", VA = "0x18046B070")]
	public StatusHandeler()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011D4")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011D9")]
	[Cpp2IlInjected.Address(RVA = "0x46B1E0", Offset = "0x46A1E0", VA = "0x18046B1E0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60011DA")]
	[Cpp2IlInjected.Address(RVA = "0x46B2F0", Offset = "0x46A2F0", VA = "0x18046B2F0", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011DB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
