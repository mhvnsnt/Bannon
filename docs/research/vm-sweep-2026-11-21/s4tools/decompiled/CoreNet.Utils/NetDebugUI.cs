using System.Collections.Generic;
using CoreNet.Model;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003A2")]
public class NetDebugUI : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40014DF")]
	protected NetModel _Model;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40014E0")]
	protected List<NetMember> _Members;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40014E1")]
	protected GUIStyle _MemberStyle;

	[Cpp2IlInjected.Token(Token = "0x6001369")]
	[Cpp2IlInjected.Address(RVA = "0x489E50", Offset = "0x488E50", VA = "0x180489E50")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600136A")]
	[Cpp2IlInjected.Address(RVA = "0x48A100", Offset = "0x489100", VA = "0x18048A100")]
	private void OnMemberAdded(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600136B")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnMemberUpdated(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600136C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnMemberRemoved(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600136D")]
	[Cpp2IlInjected.Address(RVA = "0x48A280", Offset = "0x489280", VA = "0x18048A280")]
	private void OnGUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600136E")]
	[Cpp2IlInjected.Address(RVA = "0x48A290", Offset = "0x489290", VA = "0x18048A290")]
	private void Draw()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600136F")]
	[Cpp2IlInjected.Address(RVA = "0x48A880", Offset = "0x489880", VA = "0x18048A880")]
	private void ListMember(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001370")]
	[Cpp2IlInjected.Address(RVA = "0x48AB20", Offset = "0x489B20", VA = "0x18048AB20", Slot = "4")]
	protected virtual void ListPlayers(NetMember member)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001371")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetDebugUI()
	{
	}
}
