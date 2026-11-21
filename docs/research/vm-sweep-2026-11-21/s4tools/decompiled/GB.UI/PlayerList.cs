using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CS.CorePlatform;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006E6")]
public class PlayerList : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20006E7")]
	[CompilerGenerated]
	private sealed class _003CReorder_003Ed__17 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002305")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002306")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002307")]
		public PlayerList _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002308")]
		public bool foundSelection;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4002309")]
		public GameObject select;

		[Cpp2IlInjected.Token(Token = "0x1700043F")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600297E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000440")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002980")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600297B")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CReorder_003Ed__17(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600297C")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600297D")]
		[Cpp2IlInjected.Address(RVA = "0x629F20", Offset = "0x628F20", VA = "0x180629F20", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600297F")]
		[Cpp2IlInjected.Address(RVA = "0x62A0D0", Offset = "0x6290D0", VA = "0x18062A0D0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40022FA")]
	[SerializeField]
	private Transform _teamParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40022FB")]
	[SerializeField]
	private GameObject _buttonBase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40022FC")]
	[SerializeField]
	private GameObject _teamBase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40022FD")]
	[SerializeField]
	private Color _defaultColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40022FE")]
	[SerializeField]
	private RectTransform _rebuildTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40022FF")]
	[SerializeField]
	private LocalisedText _voipSetting;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002300")]
	[SerializeField]
	private string _onCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002301")]
	[SerializeField]
	private string _offCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002302")]
	private List<PlayerListButton> _activeButtons;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002303")]
	private Dictionary<int, Transform> _activeTeams;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002304")]
	private List<PlayerListButton> _activeButtonsAI;

	[Cpp2IlInjected.Token(Token = "0x6002970")]
	[Cpp2IlInjected.Address(RVA = "0x6277A0", Offset = "0x6267A0", VA = "0x1806277A0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002971")]
	[Cpp2IlInjected.Address(RVA = "0x627C90", Offset = "0x626C90", VA = "0x180627C90")]
	private void OnPlatformChanged(NetPlatform item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002972")]
	[Cpp2IlInjected.Address(RVA = "0x627C90", Offset = "0x626C90", VA = "0x180627C90")]
	private void OnGangChanged(NetGang item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002973")]
	[Cpp2IlInjected.Address(RVA = "0x627CA0", Offset = "0x626CA0", VA = "0x180627CA0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002974")]
	[Cpp2IlInjected.Address(RVA = "0x628010", Offset = "0x627010", VA = "0x180628010")]
	private void OnChatChanged(NetChat item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002975")]
	[Cpp2IlInjected.Address(RVA = "0x628140", Offset = "0x627140", VA = "0x180628140")]
	private void RefreshUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002976")]
	[Cpp2IlInjected.Address(RVA = "0x6291F0", Offset = "0x6281F0", VA = "0x1806291F0")]
	[IteratorStateMachine(typeof(_003CReorder_003Ed__17))]
	private IEnumerator Reorder(bool foundSelection, GameObject select)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002977")]
	[Cpp2IlInjected.Address(RVA = "0x629260", Offset = "0x628260", VA = "0x180629260")]
	private Transform GetGangObject(int gangID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002978")]
	[Cpp2IlInjected.Address(RVA = "0x629510", Offset = "0x628510", VA = "0x180629510")]
	private PlayerListButton GetPlayer(BaseUserInfo user, int controller)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002979")]
	[Cpp2IlInjected.Address(RVA = "0x6298E0", Offset = "0x6288E0", VA = "0x1806298E0")]
	private PlayerListButton GetAI(int counter)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600297A")]
	[Cpp2IlInjected.Address(RVA = "0x629DC0", Offset = "0x628DC0", VA = "0x180629DC0")]
	public PlayerList()
	{
	}
}
