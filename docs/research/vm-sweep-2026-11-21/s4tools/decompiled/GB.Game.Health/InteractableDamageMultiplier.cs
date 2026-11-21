using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Game.Health.Effects;
using GB.Game.Health.Events;
using UnityEngine;

namespace GB.Game.Health;

[Cpp2IlInjected.Token(Token = "0x200068F")]
public class InteractableDamageMultiplier : MonoBehaviour, MultiplyEffect, ISerializationCallbackReceiver
{
	[Cpp2IlInjected.Token(Token = "0x2000690")]
	public enum HealEffect
	{
		[Cpp2IlInjected.Token(Token = "0x40021C3")]
		HealOnly,
		[Cpp2IlInjected.Token(Token = "0x40021C4")]
		DamageOnly,
		[Cpp2IlInjected.Token(Token = "0x40021C5")]
		Any
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021BE")]
	[SerializeField]
	private HealEffect _typeBlock;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021BF")]
	public Dictionary<InteractableObject.Damage, float> Effects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021C0")]
	[SerializeField]
	public List<InteractableObject.Damage> _serializerType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40021C1")]
	[SerializeField]
	public List<float> _serializerAmount;

	[Cpp2IlInjected.Token(Token = "0x170003E9")]
	public HealEffect TypeBlock
	{
		[Cpp2IlInjected.Token(Token = "0x600277F")]
		[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
		get
		{
			return default(HealEffect);
		}
		[Cpp2IlInjected.Token(Token = "0x6002780")]
		[Cpp2IlInjected.Address(RVA = "0x492180", Offset = "0x491180", VA = "0x180492180")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002781")]
	[Cpp2IlInjected.Address(RVA = "0x60D2A0", Offset = "0x60C2A0", VA = "0x18060D2A0", Slot = "4")]
	public void OnChangedEffect(ChangeEffectEvent arg)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002782")]
	[Cpp2IlInjected.Address(RVA = "0x60D490", Offset = "0x60C490", VA = "0x18060D490", Slot = "5")]
	public void OnBeforeSerialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002783")]
	[Cpp2IlInjected.Address(RVA = "0x60D6F0", Offset = "0x60C6F0", VA = "0x18060D6F0", Slot = "6")]
	public void OnAfterDeserialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002784")]
	[Cpp2IlInjected.Address(RVA = "0x60DC20", Offset = "0x60CC20", VA = "0x18060DC20")]
	public InteractableDamageMultiplier()
	{
	}
}
