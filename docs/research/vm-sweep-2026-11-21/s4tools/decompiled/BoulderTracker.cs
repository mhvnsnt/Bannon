using CoreNet.Pooling;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x2000247")]
public class BoulderTracker : PooledSyncItem
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000B5A")]
	public float despawnHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000B5B")]
	public float despawnDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000B5C")]
	public float scale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000B5D")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000B5E")]
	private ConstantForce thisConstantForce;

	[Cpp2IlInjected.Token(Token = "0x4000B5F")]
	private static int kRpcRpc_SetBoulderSize;

	[Cpp2IlInjected.Token(Token = "0x6000BCE")]
	[Cpp2IlInjected.Address(RVA = "0x78F470", Offset = "0x78E470", VA = "0x18078F470")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BCF")]
	[Cpp2IlInjected.Address(RVA = "0x78F610", Offset = "0x78E610", VA = "0x18078F610")]
	[ServerCallback]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BD0")]
	[Cpp2IlInjected.Address(RVA = "0x78F810", Offset = "0x78E810", VA = "0x18078F810")]
	[Server]
	public void SetBoulderSize(float scale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BD1")]
	[Cpp2IlInjected.Address(RVA = "0x78FEA0", Offset = "0x78EEA0", VA = "0x18078FEA0")]
	[ClientRpc]
	private void Rpc_SetBoulderSize(float scale, Vector3 localScale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BD2")]
	[Cpp2IlInjected.Address(RVA = "0x78FFE0", Offset = "0x78EFE0", VA = "0x18078FFE0", Slot = "30")]
	public override void OnSpawn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BD3")]
	[Cpp2IlInjected.Address(RVA = "0x790170", Offset = "0x78F170", VA = "0x180790170")]
	public void RepoolNow()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BD4")]
	[Cpp2IlInjected.Address(RVA = "0x790260", Offset = "0x78F260", VA = "0x180790260")]
	public BoulderTracker()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BD5")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BD6")]
	[Cpp2IlInjected.Address(RVA = "0x790270", Offset = "0x78F270", VA = "0x180790270")]
	protected static void InvokeRpcRpc_SetBoulderSize(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BD7")]
	[Cpp2IlInjected.Address(RVA = "0x790530", Offset = "0x78F530", VA = "0x180790530")]
	public void CallRpc_SetBoulderSize(float scale, Vector3 localScale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BD8")]
	[Cpp2IlInjected.Address(RVA = "0x7907B0", Offset = "0x78F7B0", VA = "0x1807907B0")]
	static BoulderTracker()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BD9")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000BDA")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BDB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
