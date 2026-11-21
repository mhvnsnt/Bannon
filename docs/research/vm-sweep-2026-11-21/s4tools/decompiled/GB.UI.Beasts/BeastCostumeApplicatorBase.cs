using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Platform.Lobby;
using GB.UI.Menu;
using UnityEngine;

namespace GB.UI.Beasts;

[Cpp2IlInjected.Token(Token = "0x2000708")]
public class BeastCostumeApplicatorBase : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000709")]
	protected struct InputMap
	{
		[Cpp2IlInjected.Token(Token = "0x200070A")]
		public enum ButtonStyle
		{
			[Cpp2IlInjected.Token(Token = "0x40023CB")]
			button,
			[Cpp2IlInjected.Token(Token = "0x40023CC")]
			axis_pos,
			[Cpp2IlInjected.Token(Token = "0x40023CD")]
			axis_neg,
			[Cpp2IlInjected.Token(Token = "0x40023CE")]
			none
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40023C8")]
		public string code;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40023C9")]
		public ButtonStyle style;

		[Cpp2IlInjected.Token(Token = "0x6002AE3")]
		[Cpp2IlInjected.Address(RVA = "0x647B50", Offset = "0x646B50", VA = "0x180647B50")]
		public InputMap(string ncode, ButtonStyle nstyle)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200070B")]
	[CompilerGenerated]
	private sealed class _003CApplyStay_003Ed__47 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40023CF")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40023D0")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40023D1")]
		public BeastCostumeApplicatorBase _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000460")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002AE7")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000461")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002AE9")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002AE4")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CApplyStay_003Ed__47(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AE5")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AE6")]
		[Cpp2IlInjected.Address(RVA = "0x647B60", Offset = "0x646B60", VA = "0x180647B60", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002AE8")]
		[Cpp2IlInjected.Address(RVA = "0x647D50", Offset = "0x646D50", VA = "0x180647D50", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40023B3")]
	protected LocalBeastSetupTracker _beastInfoTracker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40023B4")]
	[SerializeField]
	protected float _changeCooldownTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40023B5")]
	protected float[] _changeColourDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40023B6")]
	protected float[] _changeCostumeDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40023B7")]
	private LobbyState.State prevLobbyState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40023B8")]
	[SerializeField]
	protected InputMap _costumeNext;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40023B9")]
	[SerializeField]
	protected InputMap _costumePrev;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40023BA")]
	[SerializeField]
	protected InputMap _colourNext;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40023BB")]
	[SerializeField]
	protected InputMap _colourPrev;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40023BC")]
	[SerializeField]
	protected GameObject _blockingObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40023BD")]
	[SerializeField]
	protected BeastMenuManager _beastManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x40023BE")]
	[SerializeField]
	protected MenuController _MC;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x40023BF")]
	[SerializeField]
	protected BaseMenuScreen _ExitPrompt;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x40023C0")]
	[SerializeField]
	protected UIPlayerInputManager _MyUIPlayerInputManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x40023C1")]
	protected BaseMenuScreen _m_MenuScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x40023C2")]
	private Action readyAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x40023C3")]
	private Action cancelAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x40023C4")]
	[SerializeField]
	private bool _blockEditing;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC1")]
	[Cpp2IlInjected.Token(Token = "0x40023C5")]
	[SerializeField]
	private bool _listenForTeam;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC2")]
	[Cpp2IlInjected.Token(Token = "0x40023C6")]
	private bool _skipNextFrame;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC3")]
	[Cpp2IlInjected.Token(Token = "0x40023C7")]
	private bool _lastAllowStateUpdate;

	[Cpp2IlInjected.Token(Token = "0x1700045F")]
	public bool AllowStateUpdate
	{
		[Cpp2IlInjected.Token(Token = "0x6002AC4")]
		[Cpp2IlInjected.Address(RVA = "0x645000", Offset = "0x644000", VA = "0x180645000")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002AC5")]
	[Cpp2IlInjected.Address(RVA = "0x645170", Offset = "0x644170", VA = "0x180645170")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AC6")]
	[Cpp2IlInjected.Address(RVA = "0x6451C0", Offset = "0x6441C0", VA = "0x1806451C0")]
	protected void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AC7")]
	[Cpp2IlInjected.Address(RVA = "0x6452F0", Offset = "0x6442F0", VA = "0x1806452F0")]
	protected void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AC8")]
	[Cpp2IlInjected.Address(RVA = "0x645A20", Offset = "0x644A20", VA = "0x180645A20")]
	protected void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AC9")]
	[Cpp2IlInjected.Address(RVA = "0x645CA0", Offset = "0x644CA0", VA = "0x180645CA0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ACA")]
	[Cpp2IlInjected.Address(RVA = "0x646470", Offset = "0x645470", VA = "0x180646470")]
	protected bool PlayerCheck(int i, int inactiveOne)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002ACB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	protected virtual void applySubmit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ACC")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	protected virtual void applyCancel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ACD")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "6")]
	protected virtual bool OnInactive(LocalPlayerInfomationCache player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002ACE")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "7")]
	protected virtual bool OnDesigning(LocalPlayerInfomationCache player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002ACF")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	protected virtual bool OnReady(LocalPlayerInfomationCache player)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AD0")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "9")]
	protected virtual bool IsCostumeChangeAllowed()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AD1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	protected virtual void onLobbyStateChange(LocalPlayerInfomationCache player, LobbyState.State newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AD2")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "11")]
	protected virtual void OnExit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AD3")]
	[Cpp2IlInjected.Address(RVA = "0x646A30", Offset = "0x645A30", VA = "0x180646A30", Slot = "12")]
	protected virtual bool CanExitCheck(bool wantsTo)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AD4")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "13")]
	protected virtual bool ForceExit()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AD5")]
	[Cpp2IlInjected.Address(RVA = "0x646AC0", Offset = "0x645AC0", VA = "0x180646AC0")]
	protected bool ButtonPressCheck(int playerID, InputMap input, float cooler)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AD6")]
	[Cpp2IlInjected.Address(RVA = "0x646CF0", Offset = "0x645CF0", VA = "0x180646CF0", Slot = "14")]
	public virtual void ColourChange(LocalPlayerInfomationCache player, int change, bool freeOld = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AD7")]
	[Cpp2IlInjected.Address(RVA = "0x646E10", Offset = "0x645E10", VA = "0x180646E10")]
	public void CostumeChange(LocalPlayerInfomationCache player, int change)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AD8")]
	[Cpp2IlInjected.Address(RVA = "0x646FD0", Offset = "0x645FD0", VA = "0x180646FD0")]
	public void TeamChange(LocalPlayerInfomationCache player, int change)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AD9")]
	[Cpp2IlInjected.Address(RVA = "0x647210", Offset = "0x646210", VA = "0x180647210")]
	public void PromptExit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ADA")]
	[Cpp2IlInjected.Address(RVA = "0x647520", Offset = "0x646520", VA = "0x180647520")]
	public void ConfirmExit()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ADB")]
	[Cpp2IlInjected.Address(RVA = "0x647550", Offset = "0x646550", VA = "0x180647550")]
	public void ConfirmStay()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ADC")]
	[Cpp2IlInjected.Address(RVA = "0x6475B0", Offset = "0x6465B0", VA = "0x1806475B0")]
	[IteratorStateMachine(typeof(_003CApplyStay_003Ed__47))]
	public IEnumerator ApplyStay()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002ADD")]
	[Cpp2IlInjected.Address(RVA = "0x647600", Offset = "0x646600", VA = "0x180647600")]
	private void LocalBeastSetupTracker_OnStateChange(LocalPlayerInfomationCache arg1, BeastUtils.PlayerState arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ADE")]
	[Cpp2IlInjected.Address(RVA = "0x647610", Offset = "0x646610", VA = "0x180647610")]
	public void UpdateTeamColourUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ADF")]
	[Cpp2IlInjected.Address(RVA = "0x6478D0", Offset = "0x6468D0", VA = "0x1806478D0")]
	private void OnApplicationFocus(bool focus)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AE0")]
	[Cpp2IlInjected.Address(RVA = "0x647A30", Offset = "0x646A30", VA = "0x180647A30")]
	public BeastCostumeApplicatorBase()
	{
	}
}
