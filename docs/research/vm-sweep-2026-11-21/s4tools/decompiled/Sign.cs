using CoreNet.Pooling;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x20001C5")]
public class Sign : PooledSyncItem
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400078E")]
	public Vector3 StartPos;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x400078F")]
	public Vector3 EndPos;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000790")]
	public float Speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000791")]
	public GameObject[] Boards;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000792")]
	private Rigidbody _CachedRigidbody;

	[Cpp2IlInjected.Token(Token = "0x4000793")]
	private static int kRpcRpc_SetActiveBoards;

	[Cpp2IlInjected.Token(Token = "0x6000926")]
	[Cpp2IlInjected.Address(RVA = "0x746FA0", Offset = "0x745FA0", VA = "0x180746FA0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000927")]
	[Cpp2IlInjected.Address(RVA = "0x746FE0", Offset = "0x745FE0", VA = "0x180746FE0")]
	private void OnLevelReset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000928")]
	[Cpp2IlInjected.Address(RVA = "0x746FF0", Offset = "0x745FF0", VA = "0x180746FF0", Slot = "30")]
	public override void OnSpawn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000929")]
	[Cpp2IlInjected.Address(RVA = "0x747080", Offset = "0x746080", VA = "0x180747080")]
	[ServerCallback]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600092A")]
	[Cpp2IlInjected.Address(RVA = "0x747480", Offset = "0x746480", VA = "0x180747480")]
	[ServerCallback]
	private void RandomizeBoards()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600092B")]
	[Cpp2IlInjected.Address(RVA = "0x7476E0", Offset = "0x7466E0", VA = "0x1807476E0")]
	[Server]
	private void SetActiveBoards(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600092C")]
	[Cpp2IlInjected.Address(RVA = "0x747860", Offset = "0x746860", VA = "0x180747860")]
	[ClientRpc]
	private void Rpc_SetActiveBoards(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600092D")]
	[Cpp2IlInjected.Address(RVA = "0x54CA00", Offset = "0x54BA00", VA = "0x18054CA00")]
	public Sign()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600092E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600092F")]
	[Cpp2IlInjected.Address(RVA = "0x747900", Offset = "0x746900", VA = "0x180747900")]
	protected static void InvokeRpcRpc_SetActiveBoards(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000930")]
	[Cpp2IlInjected.Address(RVA = "0x747AD0", Offset = "0x746AD0", VA = "0x180747AD0")]
	public void CallRpc_SetActiveBoards(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000931")]
	[Cpp2IlInjected.Address(RVA = "0x747D00", Offset = "0x746D00", VA = "0x180747D00")]
	static Sign()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000932")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000933")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000934")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
