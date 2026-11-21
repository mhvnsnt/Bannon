using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Femur;
using GB;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001CF")]
public class PushVolume : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40007BD")]
	public bool ActorVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x40007BE")]
	public bool PushDeadBeasts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A")]
	[Cpp2IlInjected.Token(Token = "0x40007BF")]
	public bool PushKOBeasts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B")]
	[Cpp2IlInjected.Token(Token = "0x40007C0")]
	public bool ApplyAtBounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40007C1")]
	public bool AnimatedElsewhere;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40007C2")]
	protected Vector3 targetPushForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40007C3")]
	public Vector3 pushDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40007C4")]
	public bool useRelativeDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x39")]
	[Cpp2IlInjected.Token(Token = "0x40007C5")]
	[SerializeField]
	protected bool isActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40007C6")]
	private Transform _thisTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40007C7")]
	private float lerpFactor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40007C8")]
	public List<PushVolumeClient> props;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40007C9")]
	protected List<ActorComponentCache> actorRBs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40007CA")]
	protected Collider col;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40007CB")]
	protected BodyEnum[] actorEnumValues;

	[Cpp2IlInjected.Token(Token = "0x170000DE")]
	protected Transform ThisTransform
	{
		[Cpp2IlInjected.Token(Token = "0x600095F")]
		[Cpp2IlInjected.Address(RVA = "0x74B4E0", Offset = "0x74A4E0", VA = "0x18074B4E0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000960")]
		[Cpp2IlInjected.Address(RVA = "0x3CB880", Offset = "0x3CA880", VA = "0x1803CB880")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000961")]
	[Cpp2IlInjected.Address(RVA = "0x74B610", Offset = "0x74A610", VA = "0x18074B610", Slot = "4")]
	protected virtual void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000962")]
	[Cpp2IlInjected.Address(RVA = "0x74B870", Offset = "0x74A870", VA = "0x18074B870")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000963")]
	[Cpp2IlInjected.Address(RVA = "0x74B990", Offset = "0x74A990", VA = "0x18074B990")]
	public void RegisterActorRBs(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000964")]
	[Cpp2IlInjected.Address(RVA = "0x74BA50", Offset = "0x74AA50", VA = "0x18074BA50")]
	public void UnregisterActorRBs(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000965")]
	[Cpp2IlInjected.Address(RVA = "0x74BC90", Offset = "0x74AC90", VA = "0x18074BC90")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000966")]
	[Cpp2IlInjected.Address(RVA = "0x74BE80", Offset = "0x74AE80", VA = "0x18074BE80", Slot = "5")]
	protected virtual void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000967")]
	[Cpp2IlInjected.Address(RVA = "0x74BE90", Offset = "0x74AE90", VA = "0x18074BE90", Slot = "6")]
	protected virtual void ApplyForce(Rigidbody rb, Transform t, PushVolumeClient client)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000968")]
	[Cpp2IlInjected.Address(RVA = "0x74C160", Offset = "0x74B160", VA = "0x18074C160")]
	private void ApplyForces()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000969")]
	[Cpp2IlInjected.Address(RVA = "0x74C430", Offset = "0x74B430", VA = "0x18074C430")]
	private List<Rigidbody> GetActorRBs(Actor actor)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600096A")]
	[Cpp2IlInjected.Address(RVA = "0x74C780", Offset = "0x74B780", VA = "0x18074C780")]
	public void Activate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600096B")]
	[Cpp2IlInjected.Address(RVA = "0x74C790", Offset = "0x74B790", VA = "0x18074C790")]
	public void Activate(Vector3 newForce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600096C")]
	[Cpp2IlInjected.Address(RVA = "0x74C7B0", Offset = "0x74B7B0", VA = "0x18074C7B0")]
	public void Deactivate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600096D")]
	[Cpp2IlInjected.Address(RVA = "0x74C7C0", Offset = "0x74B7C0", VA = "0x18074C7C0")]
	protected void CollectBounds([Out] Vector3[] boundStorage, Rigidbody rb)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600096E")]
	[Cpp2IlInjected.Address(RVA = "0x74CF00", Offset = "0x74BF00", VA = "0x18074CF00")]
	public PushVolume()
	{
	}
}
