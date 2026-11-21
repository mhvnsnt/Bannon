using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x2000280")]
[SingularComponent]
public class BulbBreakManager : NetworkBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4000D12")]
	private static BulbBreakManager _instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000D13")]
	[SerializeField]
	private BulbBreakerStopOnJointBreak[] bulbs;

	[Cpp2IlInjected.Token(Token = "0x4000D14")]
	private static int kRpcRpcBreak;

	[Cpp2IlInjected.Token(Token = "0x6000D00")]
	[Cpp2IlInjected.Address(RVA = "0x7AEDA0", Offset = "0x7ADDA0", VA = "0x1807AEDA0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D01")]
	[Cpp2IlInjected.Address(RVA = "0x7AEE00", Offset = "0x7ADE00", VA = "0x1807AEE00")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D02")]
	[Cpp2IlInjected.Address(RVA = "0x7AEEC0", Offset = "0x7ADEC0", VA = "0x1807AEEC0")]
	public static void Break(int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D03")]
	[Cpp2IlInjected.Address(RVA = "0x7AEF30", Offset = "0x7ADF30", VA = "0x1807AEF30")]
	[ClientRpc]
	private void RpcBreak(int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D04")]
	[Cpp2IlInjected.Address(RVA = "0x7AF000", Offset = "0x7AE000", VA = "0x1807AF000")]
	[ContextMenu("Fetch All Bulb Breaks")]
	private void FetchAllBulbBreaks()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D05")]
	[Cpp2IlInjected.Address(RVA = "0x7AF0B0", Offset = "0x7AE0B0", VA = "0x1807AF0B0")]
	public BulbBreakManager()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D06")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D07")]
	[Cpp2IlInjected.Address(RVA = "0x7AF120", Offset = "0x7AE120", VA = "0x1807AF120")]
	protected static void InvokeRpcRpcBreak(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D08")]
	[Cpp2IlInjected.Address(RVA = "0x7AF310", Offset = "0x7AE310", VA = "0x1807AF310")]
	public void CallRpcBreak(int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D09")]
	[Cpp2IlInjected.Address(RVA = "0x7AF540", Offset = "0x7AE540", VA = "0x1807AF540")]
	static BulbBreakManager()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D0A")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000D0B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D0C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
