using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x2000274")]
public class DisablePhysicsObjects : NetworkBehaviour, ISerializationCallbackReceiver
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000CC4")]
	private Dictionary<GameObject, short> _idsByGameobject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000CC5")]
	private Dictionary<short, GameObject> _gameobjectsById;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000CC6")]
	[SerializeField]
	private List<short> _serialisedIds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000CC7")]
	[SerializeField]
	private List<GameObject> _serialisedGameobjects;

	[Cpp2IlInjected.Token(Token = "0x4000CC8")]
	private static int kRpcRpcKillPhysicsObject;

	[Cpp2IlInjected.Token(Token = "0x6000CC7")]
	[Cpp2IlInjected.Address(RVA = "0x7AAD30", Offset = "0x7A9D30", VA = "0x1807AAD30", Slot = "22")]
	public void OnBeforeSerialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CC8")]
	[Cpp2IlInjected.Address(RVA = "0x7AAFA0", Offset = "0x7A9FA0", VA = "0x1807AAFA0", Slot = "23")]
	public void OnAfterDeserialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CC9")]
	[Cpp2IlInjected.Address(RVA = "0x7AB300", Offset = "0x7AA300", VA = "0x1807AB300")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CCA")]
	[Cpp2IlInjected.Address(RVA = "0x7AB6B0", Offset = "0x7AA6B0", VA = "0x1807AB6B0")]
	[ClientRpc]
	private void RpcKillPhysicsObject(short id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CCB")]
	[Cpp2IlInjected.Address(RVA = "0x7AB790", Offset = "0x7AA790", VA = "0x1807AB790")]
	[ContextMenu("Gather Ids")]
	private void GatherIds()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CCC")]
	[Cpp2IlInjected.Address(RVA = "0x7ABA40", Offset = "0x7AAA40", VA = "0x1807ABA40")]
	public DisablePhysicsObjects()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CCD")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CCE")]
	[Cpp2IlInjected.Address(RVA = "0x7ABBF0", Offset = "0x7AABF0", VA = "0x1807ABBF0")]
	protected static void InvokeRpcRpcKillPhysicsObject(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CCF")]
	[Cpp2IlInjected.Address(RVA = "0x7ABE00", Offset = "0x7AAE00", VA = "0x1807ABE00")]
	public void CallRpcKillPhysicsObject(short id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CD0")]
	[Cpp2IlInjected.Address(RVA = "0x7AC030", Offset = "0x7AB030", VA = "0x1807AC030")]
	static DisablePhysicsObjects()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CD1")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000CD2")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CD3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
