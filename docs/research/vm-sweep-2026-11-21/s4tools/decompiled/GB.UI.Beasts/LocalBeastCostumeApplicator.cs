using System;
using Cpp2IlInjected;
using GB.Platform.Lobby;
using UnityEngine;
using UnityEngine.Events;

namespace GB.UI.Beasts;

[Cpp2IlInjected.Token(Token = "0x200070C")]
public class LocalBeastCostumeApplicator : BeastCostumeApplicatorBase
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200070D")]
	public class StringEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6002AFF")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x40023D2")]
	[SerializeField]
	protected InputMap _joinButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x40023D3")]
	[SerializeField]
	protected InputMap _leaveButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x40023D4")]
	public Action<float> OnCountdownChanged;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x40023D5")]
	public StringEvent Exit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x40023D6")]
	[SerializeField]
	private StartGameCountdown _countdown;

	[Cpp2IlInjected.Token(Token = "0x17000462")]
	private int ActivePlayerCount
	{
		[Cpp2IlInjected.Token(Token = "0x6002AEA")]
		[Cpp2IlInjected.Address(RVA = "0x647DA0", Offset = "0x646DA0", VA = "0x180647DA0")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002AEB")]
	[Cpp2IlInjected.Address(RVA = "0x647E30", Offset = "0x646E30", VA = "0x180647E30")]
	protected new void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AEC")]
	[Cpp2IlInjected.Address(RVA = "0x648260", Offset = "0x647260", VA = "0x180648260", Slot = "4")]
	protected override void applySubmit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AED")]
	[Cpp2IlInjected.Address(RVA = "0x6482E0", Offset = "0x6472E0", VA = "0x1806482E0", Slot = "5")]
	protected override void applyCancel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AEE")]
	[Cpp2IlInjected.Address(RVA = "0x648360", Offset = "0x647360", VA = "0x180648360")]
	private void LocalBeastStateChange(LocalPlayerInfomationCache arg1, BeastUtils.PlayerState arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AEF")]
	[Cpp2IlInjected.Address(RVA = "0x6483C0", Offset = "0x6473C0", VA = "0x1806483C0")]
	protected new void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AF0")]
	[Cpp2IlInjected.Address(RVA = "0x648450", Offset = "0x647450", VA = "0x180648450", Slot = "6")]
	protected override bool OnInactive(LocalPlayerInfomationCache player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AF1")]
	[Cpp2IlInjected.Address(RVA = "0x6485D0", Offset = "0x6475D0", VA = "0x1806485D0")]
	private void InactiveJoin(LocalPlayerInfomationCache player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AF2")]
	[Cpp2IlInjected.Address(RVA = "0x6486D0", Offset = "0x6476D0", VA = "0x1806486D0")]
	private void InactiveLeave(LocalPlayerInfomationCache player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AF3")]
	[Cpp2IlInjected.Address(RVA = "0x648750", Offset = "0x647750", VA = "0x180648750", Slot = "7")]
	protected override bool OnDesigning(LocalPlayerInfomationCache player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AF4")]
	[Cpp2IlInjected.Address(RVA = "0x6488D0", Offset = "0x6478D0", VA = "0x1806488D0")]
	private void DesigningJoin(LocalPlayerInfomationCache player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AF5")]
	[Cpp2IlInjected.Address(RVA = "0x648920", Offset = "0x647920", VA = "0x180648920")]
	private void DesigningLeave(LocalPlayerInfomationCache player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AF6")]
	[Cpp2IlInjected.Address(RVA = "0x6489F0", Offset = "0x6479F0", VA = "0x1806489F0", Slot = "8")]
	protected override bool OnReady(LocalPlayerInfomationCache player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AF7")]
	[Cpp2IlInjected.Address(RVA = "0x648A60", Offset = "0x647A60", VA = "0x180648A60")]
	private void ReadyLeave(LocalPlayerInfomationCache player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AF8")]
	[Cpp2IlInjected.Address(RVA = "0x648C70", Offset = "0x647C70", VA = "0x180648C70")]
	protected void ClearBeastData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AF9")]
	[Cpp2IlInjected.Address(RVA = "0x648DB0", Offset = "0x647DB0", VA = "0x180648DB0", Slot = "11")]
	protected override void OnExit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AFA")]
	[Cpp2IlInjected.Address(RVA = "0x648F10", Offset = "0x647F10", VA = "0x180648F10")]
	private bool LastActivePlayer()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AFB")]
	[Cpp2IlInjected.Address(RVA = "0x648F30", Offset = "0x647F30", VA = "0x180648F30", Slot = "14")]
	public override void ColourChange(LocalPlayerInfomationCache player, int change, bool freeOld = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AFC")]
	[Cpp2IlInjected.Address(RVA = "0x649070", Offset = "0x648070", VA = "0x180649070", Slot = "10")]
	protected override void onLobbyStateChange(LocalPlayerInfomationCache player, LobbyState.State newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AFD")]
	[Cpp2IlInjected.Address(RVA = "0x6491D0", Offset = "0x6481D0", VA = "0x1806491D0", Slot = "9")]
	protected override bool IsCostumeChangeAllowed()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AFE")]
	[Cpp2IlInjected.Address(RVA = "0x6492F0", Offset = "0x6482F0", VA = "0x1806492F0")]
	public LocalBeastCostumeApplicator()
	{
	}
}
