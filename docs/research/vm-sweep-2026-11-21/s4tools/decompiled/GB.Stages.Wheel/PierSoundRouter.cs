using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Stages.Wheel;

[Cpp2IlInjected.Token(Token = "0x200052B")]
public class PierSoundRouter : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A99")]
	[SerializeField]
	private List<RandomPierBreak> breaks;

	[Cpp2IlInjected.Token(Token = "0x4001A9A")]
	private static int kRpcRpc_TriggerAudio;

	[Cpp2IlInjected.Token(Token = "0x6001D76")]
	[Cpp2IlInjected.Address(RVA = "0x530970", Offset = "0x52F970", VA = "0x180530970")]
	public void PlaySound(RandomPierBreak point, int sound, float pitch, bool breakSound)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D77")]
	[Cpp2IlInjected.Address(RVA = "0x530A30", Offset = "0x52FA30", VA = "0x180530A30")]
	[ClientRpc]
	public void Rpc_TriggerAudio(int index, int clip, float pitch, bool breakSound)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D78")]
	[Cpp2IlInjected.Address(RVA = "0x530B50", Offset = "0x52FB50", VA = "0x180530B50")]
	public PierSoundRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D79")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D7A")]
	[Cpp2IlInjected.Address(RVA = "0x530C10", Offset = "0x52FC10", VA = "0x180530C10")]
	protected static void InvokeRpcRpc_TriggerAudio(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D7B")]
	[Cpp2IlInjected.Address(RVA = "0x530E80", Offset = "0x52FE80", VA = "0x180530E80")]
	public void CallRpc_TriggerAudio(int index, int clip, float pitch, bool breakSound)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D7C")]
	[Cpp2IlInjected.Address(RVA = "0x5310F0", Offset = "0x5300F0", VA = "0x1805310F0")]
	static PierSoundRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D7D")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001D7E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D7F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
