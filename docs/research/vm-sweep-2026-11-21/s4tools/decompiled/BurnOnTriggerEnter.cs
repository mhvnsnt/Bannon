using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002B6")]
public class BurnOnTriggerEnter : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000E8C")]
	public ParticleSystem fireParticle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000E8D")]
	public ParticleSystem smokeParticle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000E8E")]
	public GeneralAudioData igniteAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000E8F")]
	public GeneralAudioData burningAudioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000E90")]
	public List<Actor> burningActors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000E91")]
	public List<float> triggerDelays;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000E92")]
	[Range(0f, 100f)]
	public float chanceToSpread;

	[Cpp2IlInjected.Token(Token = "0x6000E18")]
	[Cpp2IlInjected.Address(RVA = "0x7C6980", Offset = "0x7C5980", VA = "0x1807C6980")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E19")]
	[Cpp2IlInjected.Address(RVA = "0x7C6A80", Offset = "0x7C5A80", VA = "0x1807C6A80")]
	private void OnTriggerEnter(Collider collider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E1A")]
	[Cpp2IlInjected.Address(RVA = "0x7C6C40", Offset = "0x7C5C40", VA = "0x1807C6C40")]
	private void Ignite(Actor hitActor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E1B")]
	[Cpp2IlInjected.Address(RVA = "0x7C7430", Offset = "0x7C6430", VA = "0x1807C7430")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E1C")]
	[Cpp2IlInjected.Address(RVA = "0x7C8A80", Offset = "0x7C7A80", VA = "0x1807C8A80")]
	public BurnOnTriggerEnter()
	{
	}
}
