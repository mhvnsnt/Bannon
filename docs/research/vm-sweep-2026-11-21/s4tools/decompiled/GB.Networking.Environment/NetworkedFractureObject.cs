using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Environment;

[Cpp2IlInjected.Token(Token = "0x2000864")]
public class NetworkedFractureObject : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000865")]
	public struct FracturePieceInfo
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002A09")]
		public GameObject FracturePiece;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4002A0A")]
		[HideInInspector]
		public Vector3 WorldSpaceOffset;
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002A04")]
	[SerializeField]
	private float ForceThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A05")]
	[SerializeField]
	public FracturePieceInfo[] FracturePieces;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002A06")]
	[SerializeField]
	public List<short> AssignedSyncIDs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002A07")]
	private bool hasInitialised;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x4002A08")]
	private bool hasFractured;

	[Cpp2IlInjected.Token(Token = "0x600331A")]
	[Cpp2IlInjected.Address(RVA = "0x701530", Offset = "0x700530", VA = "0x180701530")]
	public void PrepareAllocation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600331B")]
	[Cpp2IlInjected.Address(RVA = "0x7015A0", Offset = "0x7005A0", VA = "0x1807015A0")]
	public void AssignNetworkSyncID(int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600331C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void InitialiseFractureSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600331D")]
	[Cpp2IlInjected.Address(RVA = "0x7015F0", Offset = "0x7005F0", VA = "0x1807015F0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600331E")]
	[Cpp2IlInjected.Address(RVA = "0x701620", Offset = "0x700620", VA = "0x180701620")]
	public void OnFracture(Vector3 CollisionPoint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600331F")]
	[Cpp2IlInjected.Address(RVA = "0x701CB0", Offset = "0x700CB0", VA = "0x180701CB0")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003320")]
	[Cpp2IlInjected.Address(RVA = "0x702000", Offset = "0x701000", VA = "0x180702000")]
	public NetworkedFractureObject()
	{
	}
}
