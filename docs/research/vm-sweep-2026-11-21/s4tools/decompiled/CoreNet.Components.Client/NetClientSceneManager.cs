using CoreNet.Objects;
using Cpp2IlInjected;

namespace CoreNet.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000406")]
public class NetClientSceneManager : NetComponent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40015EC")]
	private bool hasLoadedScene;

	[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
	[Cpp2IlInjected.Token(Token = "0x40015ED")]
	private bool isReadyComplete;

	[Cpp2IlInjected.Token(Token = "0x60015BE")]
	[Cpp2IlInjected.Address(RVA = "0x4A0A30", Offset = "0x49FA30", VA = "0x1804A0A30")]
	protected new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015BF")]
	[Cpp2IlInjected.Address(RVA = "0x4A0BC0", Offset = "0x49FBC0", VA = "0x1804A0BC0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015C0")]
	[Cpp2IlInjected.Address(RVA = "0x4A0D70", Offset = "0x49FD70", VA = "0x1804A0D70")]
	private void OnServerSceneLoadBegan()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015C1")]
	[Cpp2IlInjected.Address(RVA = "0x4A0D80", Offset = "0x49FD80", VA = "0x1804A0D80")]
	protected void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015C2")]
	[Cpp2IlInjected.Address(RVA = "0x4A10F0", Offset = "0x4A00F0", VA = "0x1804A10F0")]
	private void OnServerReady(NetInt ready)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015C3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnClientsReady()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015C4")]
	[Cpp2IlInjected.Address(RVA = "0x4A1100", Offset = "0x4A0100", VA = "0x1804A1100")]
	private void OnSceneLoaded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015C5")]
	[Cpp2IlInjected.Address(RVA = "0x4A13F0", Offset = "0x4A03F0", VA = "0x1804A13F0")]
	private void TrySendLevelLoaded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015C6")]
	[Cpp2IlInjected.Address(RVA = "0x4A17E0", Offset = "0x4A07E0", VA = "0x1804A17E0")]
	private void CheckReady()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015C7")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	protected virtual void ForceReconnect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60015C8")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetClientSceneManager()
	{
	}
}
