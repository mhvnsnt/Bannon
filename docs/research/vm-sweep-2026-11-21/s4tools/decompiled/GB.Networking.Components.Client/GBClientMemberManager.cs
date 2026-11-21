using System.Collections.Generic;
using CoreNet.Components.Client;
using CoreNet.Messaging.Messages;
using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000871")]
public class GBClientMemberManager : NetClientMemberManager
{
	[Cpp2IlInjected.Token(Token = "0x4002A1E")]
	private const string NAMEBAR_PATH = "NameBar";

	[Cpp2IlInjected.Token(Token = "0x4002A1F")]
	private static readonly Vector3 TOP_LEFT_DUMMY_POS;

	[Cpp2IlInjected.Token(Token = "0x4002A20")]
	private static readonly Vector3 TOP_RIGHT_DUMMY_POS;

	[Cpp2IlInjected.Token(Token = "0x4002A21")]
	private static readonly Vector3 BOTTOM_DUMMY_POS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A22")]
	private List<NameBarHandler> spawnedSpectatorBars;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002A23")]
	private float specMessageIgnoreTimer;

	[Cpp2IlInjected.Token(Token = "0x600335D")]
	[Cpp2IlInjected.Address(RVA = "0x704300", Offset = "0x703300", VA = "0x180704300")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600335E")]
	[Cpp2IlInjected.Address(RVA = "0x7044E0", Offset = "0x7034E0", VA = "0x1807044E0", Slot = "4")]
	protected override NetAuthMessage CreateAuthMessage(bool clientAuthPassed, string password)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600335F")]
	[Cpp2IlInjected.Address(RVA = "0x704680", Offset = "0x703680", VA = "0x180704680", Slot = "5")]
	protected override void OnRequestPlayers(NetNullMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003360")]
	[Cpp2IlInjected.Address(RVA = "0x704760", Offset = "0x703760", VA = "0x180704760")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003361")]
	[Cpp2IlInjected.Address(RVA = "0x7047D0", Offset = "0x7037D0", VA = "0x1807047D0")]
	protected new void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003362")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	protected override void OnMemberAdded(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003363")]
	[Cpp2IlInjected.Address(RVA = "0x704B60", Offset = "0x703B60", VA = "0x180704B60", Slot = "7")]
	protected override void OnMemberUpdated(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003364")]
	[Cpp2IlInjected.Address(RVA = "0x704C40", Offset = "0x703C40", VA = "0x180704C40", Slot = "8")]
	protected override void OnMemberRemoved(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003365")]
	[Cpp2IlInjected.Address(RVA = "0x704E70", Offset = "0x703E70", VA = "0x180704E70")]
	private void CatchupSpectatorBars()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003366")]
	[Cpp2IlInjected.Address(RVA = "0x704F30", Offset = "0x703F30", VA = "0x180704F30")]
	private void ClearSpawnedBars()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003367")]
	[Cpp2IlInjected.Address(RVA = "0x705110", Offset = "0x704110", VA = "0x180705110")]
	private void SpawnSpecBar(NetPlatform platform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003368")]
	[Cpp2IlInjected.Address(RVA = "0x7054B0", Offset = "0x7044B0", VA = "0x1807054B0")]
	private void SpawnSpecBar(GameObject baseObject, NetPlatform platform, Vector3 screenSpacePos, int controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003369")]
	[Cpp2IlInjected.Address(RVA = "0x7058E0", Offset = "0x7048E0", VA = "0x1807058E0")]
	public GBClientMemberManager()
	{
	}
}
