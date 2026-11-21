using CoreNet.Model;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.TDD;

[Cpp2IlInjected.Token(Token = "0x20003BC")]
[RequireComponent(typeof(NetModel))]
public class NetModelTest : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4001523")]
	public const string INT_KEY_1 = "INT_KEY_1";

	[Cpp2IlInjected.Token(Token = "0x4001524")]
	public const string INT_KEY_2 = "INT_KEY_2";

	[Cpp2IlInjected.Token(Token = "0x4001525")]
	public const string NET_COLLECTION_INT = "NET_COLLECTION_INT";

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001526")]
	private NetModel _Model;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001527")]
	private bool _Server;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001528")]
	private float _LastUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001529")]
	private bool _Flip;

	[Cpp2IlInjected.Token(Token = "0x6001408")]
	[Cpp2IlInjected.Address(RVA = "0x4907B0", Offset = "0x48F7B0", VA = "0x1804907B0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001409")]
	[Cpp2IlInjected.Address(RVA = "0x4907F0", Offset = "0x48F7F0", VA = "0x1804907F0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600140A")]
	[Cpp2IlInjected.Address(RVA = "0x490800", Offset = "0x48F800", VA = "0x180490800")]
	public void StartClientTest()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600140B")]
	[Cpp2IlInjected.Address(RVA = "0x490AA0", Offset = "0x48FAA0", VA = "0x180490AA0")]
	public void StartServerTest()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600140C")]
	[Cpp2IlInjected.Address(RVA = "0x490BE0", Offset = "0x48FBE0", VA = "0x180490BE0")]
	private void OnInt1Changed(NetInt netInt)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600140D")]
	[Cpp2IlInjected.Address(RVA = "0x490CE0", Offset = "0x48FCE0", VA = "0x180490CE0")]
	private void OnInt2Changed(NetInt netInt)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600140E")]
	[Cpp2IlInjected.Address(RVA = "0x490DE0", Offset = "0x48FDE0", VA = "0x180490DE0")]
	private void OnIntCollectionAdd(NetInt netInt)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600140F")]
	[Cpp2IlInjected.Address(RVA = "0x490EE0", Offset = "0x48FEE0", VA = "0x180490EE0")]
	private void OnIntCollectionUpdate(NetInt netInt)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001410")]
	[Cpp2IlInjected.Address(RVA = "0x490FE0", Offset = "0x48FFE0", VA = "0x180490FE0")]
	private void OnIntCollectionRemove(NetInt netInt)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001411")]
	[Cpp2IlInjected.Address(RVA = "0x4910E0", Offset = "0x4900E0", VA = "0x1804910E0")]
	private void InitServerTest()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001412")]
	[Cpp2IlInjected.Address(RVA = "0x4911C0", Offset = "0x4901C0", VA = "0x1804911C0")]
	private void RunServerCollectionTest()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001413")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void RunServerUpdates()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001414")]
	[Cpp2IlInjected.Address(RVA = "0x4915D0", Offset = "0x4905D0", VA = "0x1804915D0")]
	private void RunServerItemTest()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001415")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetModelTest()
	{
	}
}
