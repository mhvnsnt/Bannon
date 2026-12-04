using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Router;

[Cpp2IlInjected.Token(Token = "0x200089B")]
public class PhysicsAudioRouter : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002A75")]
	[SerializeField]
	public List<PhysicsAudioData> registeredAudioData;

	[Cpp2IlInjected.Token(Token = "0x4002A76")]
	private static int kRpcRpc_TriggerAudio;

	[Cpp2IlInjected.Token(Token = "0x60034A9")]
	[Cpp2IlInjected.Address(RVA = "0x71C260", Offset = "0x71B260", VA = "0x18071C260")]
	public void RegisterEmitterData(PhysicsAudioData adding)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034AA")]
	[Cpp2IlInjected.Address(RVA = "0x71C350", Offset = "0x71B350", VA = "0x18071C350")]
	public void UnregisterEmitterData(PhysicsAudioData adding)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034AB")]
	[Cpp2IlInjected.Address(RVA = "0x71C3B0", Offset = "0x71B3B0", VA = "0x18071C3B0")]
	[Server]
	public void SendEmittionEvent(PhysicsAudioData data, int clip, bool hardImpact, Vector2 contactPos, float volume, float pitch)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034AC")]
	[Cpp2IlInjected.Address(RVA = "0x71C650", Offset = "0x71B650", VA = "0x18071C650")]
	[ClientRpc]
	public void Rpc_TriggerAudio(int index, int clip, bool hardImpact, Vector2 contactPos, float volume, float pitch)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034AD")]
	[Cpp2IlInjected.Address(RVA = "0x71C930", Offset = "0x71B930", VA = "0x18071C930")]
	public PhysicsAudioRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034AE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034AF")]
	[Cpp2IlInjected.Address(RVA = "0x71C9A0", Offset = "0x71B9A0", VA = "0x18071C9A0")]
	protected static void InvokeRpcRpc_TriggerAudio(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034B0")]
	[Cpp2IlInjected.Address(RVA = "0x71CBC0", Offset = "0x71BBC0", VA = "0x18071CBC0")]
	public void CallRpc_TriggerAudio(int index, int clip, bool hardImpact, Vector2 contactPos, float volume, float pitch)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034B1")]
	[Cpp2IlInjected.Address(RVA = "0x71CE70", Offset = "0x71BE70", VA = "0x18071CE70")]
	static PhysicsAudioRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034B2")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60034B3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034B4")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
