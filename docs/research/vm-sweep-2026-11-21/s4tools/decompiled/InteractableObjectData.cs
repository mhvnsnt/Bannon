using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Femur;
using GB.Game.Critters;
using UnityEngine;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20000E2")]
public class InteractableObjectData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4000363")]
	public GameObject gameObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000364")]
	public Collider mainCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000365")]
	public InteractableObject.Priority priorityModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000366")]
	public InteractableObject.Grab grabModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000367")]
	public InteractableObject.Damage damageModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000368")]
	public bool partOfRagdoll;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2D")]
	[Cpp2IlInjected.Token(Token = "0x4000369")]
	public bool IgnoreValidate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2E")]
	[Cpp2IlInjected.Token(Token = "0x400036A")]
	public bool IgnoreStageHazards;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400036B")]
	public Transform cachedTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400036C")]
	public Rigidbody cachedRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400036D")]
	public Collider[] cachedColliders;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400036E")]
	public bool checkVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x49")]
	[Cpp2IlInjected.Token(Token = "0x400036F")]
	public bool alwaysDrain;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4A")]
	[Cpp2IlInjected.Token(Token = "0x4000370")]
	public bool movingPlatform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4B")]
	[Cpp2IlInjected.Token(Token = "0x4000371")]
	public bool triggerBudBud;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000372")]
	public bool isCritterTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4D")]
	[Cpp2IlInjected.Token(Token = "0x4000373")]
	public bool isTentacle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000374")]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000375")]
	public BirdActor birdActor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000376")]
	public RatActor ratActor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000377")]
	public SharkActor sharkActor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000378")]
	public FishActor fishActor;

	[Cpp2IlInjected.Token(Token = "0x6000499")]
	[Cpp2IlInjected.Address(RVA = "0x53F960", Offset = "0x53E960", VA = "0x18053F960")]
	public static InteractableObjectData CreateInstance(GameObject _gameObject, Collider _mainCollider, InteractableObject.Priority _priorityModifier, InteractableObject.Grab _grabModifier, InteractableObject.Damage _damageModifier, bool _partOfRagdoll, Transform _cachedTransform, Rigidbody _cachedRigidbody, Collider[] _cachedColliders, bool _checkVelocity, bool _alwaysDrain, bool _movingPlatform, bool _triggerBudBud, [Optional] Actor _actor, bool _isCritterTarget = false, bool _isTentacle = false, [Optional] BirdActor _birdActor, [Optional] RatActor _ratActor, [Optional] SharkActor _sharkActor, [Optional] FishActor _fishActor)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600049A")]
	[Cpp2IlInjected.Address(RVA = "0x53FA90", Offset = "0x53EA90", VA = "0x18053FA90")]
	public static InteractableObjectData GetFromTransform(Transform transform)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600049B")]
	[Cpp2IlInjected.Address(RVA = "0x53FBD0", Offset = "0x53EBD0", VA = "0x18053FBD0")]
	public InteractableObjectData()
	{
	}
}
