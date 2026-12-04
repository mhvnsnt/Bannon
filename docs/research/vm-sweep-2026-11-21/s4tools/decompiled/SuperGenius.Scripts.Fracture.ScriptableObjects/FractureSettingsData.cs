using System;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Easing;
using SuperGenius.Scripts.Audio.ScriptableObjects;
using SuperGenius.Scripts.Fracture.Utilities;
using UnityEngine;

namespace SuperGenius.Scripts.Fracture.ScriptableObjects;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20002EF")]
public class FractureSettingsData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001053")]
	public float Health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x4001054")]
	public float MinShardSize;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001055")]
	public float MaxShardSize;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001056")]
	[Tooltip("Useful if you want the shard sizes to be less uniform in size.")]
	public EaseFuctions.EaseType ShardSizeDistributionEase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001057")]
	public int MaxShards;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001058")]
	public bool TransferRigidbodyVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x25")]
	[Cpp2IlInjected.Token(Token = "0x4001059")]
	public bool UseBreakEffect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400105A")]
	public SoundEffectScriptable SoundEffectScriptable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400105B")]
	public GameObject FractureShardPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400105C")]
	public ShardCollider ShardCollider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400105D")]
	public bool AddJoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400105E")]
	public ShardJoint ShardJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400105F")]
	public bool ConnectToNearbyEdges;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4001060")]
	public NearbyEdgeConnectionType NearbyEdgeConnectionType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001061")]
	public bool UseShardJointForConnectedEdges;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001062")]
	public ShardJoint EdgeShardJoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001063")]
	[Tooltip("The material index for the newly created cut faces.")]
	public int CutMaterialIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4001064")]
	public bool OverrideCutMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001065")]
	public Material CutMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001066")]
	public bool OverrideShardMaterials;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001067")]
	public Material[] OverrideMaterials;

	[Cpp2IlInjected.Token(Token = "0x6000F2D")]
	[Cpp2IlInjected.Address(RVA = "0x406120", Offset = "0x405120", VA = "0x180406120")]
	public FractureSettingsData()
	{
	}
}
