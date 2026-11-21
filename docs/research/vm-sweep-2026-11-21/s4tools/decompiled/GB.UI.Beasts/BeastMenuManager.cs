using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CS.CorePlatform;
using Cpp2IlInjected;
using Femur;
using GB.Platform.Lobby;
using UnityEngine;

namespace GB.UI.Beasts;

[Cpp2IlInjected.Token(Token = "0x2000700")]
public class BeastMenuManager : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000701")]
	private struct PointInformation
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002398")]
		private int _playerAssigned;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4002399")]
		private int _pointIndex;

		[Cpp2IlInjected.Token(Token = "0x17000454")]
		public int PlayerAssigned
		{
			[Cpp2IlInjected.Token(Token = "0x6002A8B")]
			[Cpp2IlInjected.Address(RVA = "0x640D90", Offset = "0x63FD90", VA = "0x180640D90")]
			get
			{
				return default(int);
			}
			[Cpp2IlInjected.Token(Token = "0x6002A8C")]
			[Cpp2IlInjected.Address(RVA = "0x640DA0", Offset = "0x63FDA0", VA = "0x180640DA0")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000455")]
		public int PointIndex
		{
			[Cpp2IlInjected.Token(Token = "0x6002A8D")]
			[Cpp2IlInjected.Address(RVA = "0x640EF0", Offset = "0x63FEF0", VA = "0x180640EF0")]
			get
			{
				return default(int);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x14000083")]
		private event Action<int, int> _onAssignedChanged
		{
			[Cpp2IlInjected.Token(Token = "0x6002A89")]
			[Cpp2IlInjected.Address(RVA = "0x640B70", Offset = "0x63FB70", VA = "0x180640B70")]
			[CompilerGenerated]
			add
			{
			}
			[Cpp2IlInjected.Token(Token = "0x6002A8A")]
			[Cpp2IlInjected.Address(RVA = "0x640C80", Offset = "0x63FC80", VA = "0x180640C80")]
			[CompilerGenerated]
			remove
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002A8E")]
		[Cpp2IlInjected.Address(RVA = "0x640F00", Offset = "0x63FF00", VA = "0x180640F00")]
		public PointInformation(int pointIndex, Action<int, int> onAssignedChanged)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002A8F")]
		[Cpp2IlInjected.Address(RVA = "0x640F10", Offset = "0x63FF10", VA = "0x180640F10")]
		public void RefreshPoint()
		{
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000702")]
	private struct SpawnOrder
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400239B")]
		public int[] Order;

		[Cpp2IlInjected.Token(Token = "0x6002A90")]
		[Cpp2IlInjected.Address(RVA = "0x5B55D0", Offset = "0x5B45D0", VA = "0x1805B55D0")]
		public SpawnOrder(int[] _order)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000703")]
	[CompilerGenerated]
	private sealed class _003CPinBeastsRoutine_003Ed__37 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400239C")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400239D")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400239E")]
		public BeastMenuManager _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000456")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002A94")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000457")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002A96")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002A91")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CPinBeastsRoutine_003Ed__37(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002A92")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002A93")]
		[Cpp2IlInjected.Address(RVA = "0x640F30", Offset = "0x63FF30", VA = "0x180640F30", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002A95")]
		[Cpp2IlInjected.Address(RVA = "0x6415C0", Offset = "0x6405C0", VA = "0x1806415C0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002392")]
	[SerializeField]
	private BeastMenuSpawner _beastSpawnPoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002393")]
	private List<int> lobbyBeastsInTeams;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002394")]
	private PointInformation[] _pointInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002395")]
	[SerializeField]
	private SpawnOrder[] _spawnOrder;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002396")]
	private List<Actor> actorsToPin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002397")]
	private Coroutine pinRoutine;

	[Cpp2IlInjected.Token(Token = "0x1400007F")]
	public event Action OnPositionClear
	{
		[Cpp2IlInjected.Token(Token = "0x6002A6E")]
		[Cpp2IlInjected.Address(RVA = "0x63ECC0", Offset = "0x63DCC0", VA = "0x18063ECC0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002A6F")]
		[Cpp2IlInjected.Address(RVA = "0x63ED50", Offset = "0x63DD50", VA = "0x18063ED50")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000080")]
	public event Action<int, int> OnPositionPlayerChanged
	{
		[Cpp2IlInjected.Token(Token = "0x6002A70")]
		[Cpp2IlInjected.Address(RVA = "0x63EDE0", Offset = "0x63DDE0", VA = "0x18063EDE0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002A71")]
		[Cpp2IlInjected.Address(RVA = "0x63EEF0", Offset = "0x63DEF0", VA = "0x18063EEF0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000081")]
	public event Action<int, int> OnPositionSet
	{
		[Cpp2IlInjected.Token(Token = "0x6002A72")]
		[Cpp2IlInjected.Address(RVA = "0x63F000", Offset = "0x63E000", VA = "0x18063F000")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002A73")]
		[Cpp2IlInjected.Address(RVA = "0x63F110", Offset = "0x63E110", VA = "0x18063F110")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000082")]
	public event Action<int, int> OnPositionCleared
	{
		[Cpp2IlInjected.Token(Token = "0x6002A74")]
		[Cpp2IlInjected.Address(RVA = "0x63F220", Offset = "0x63E220", VA = "0x18063F220")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002A75")]
		[Cpp2IlInjected.Address(RVA = "0x63F330", Offset = "0x63E330", VA = "0x18063F330")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002A76")]
	[Cpp2IlInjected.Address(RVA = "0x63F440", Offset = "0x63E440", VA = "0x18063F440")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A77")]
	[Cpp2IlInjected.Address(RVA = "0x63F560", Offset = "0x63E560", VA = "0x18063F560")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A78")]
	[Cpp2IlInjected.Address(RVA = "0x63F5E0", Offset = "0x63E5E0", VA = "0x18063F5E0")]
	private void LobbyPlayerManager_OnPlayerLeft(BaseUserInfo obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A79")]
	[Cpp2IlInjected.Address(RVA = "0x63F5F0", Offset = "0x63E5F0", VA = "0x18063F5F0")]
	private bool Setup()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A7A")]
	[Cpp2IlInjected.Address(RVA = "0x63F7A0", Offset = "0x63E7A0", VA = "0x18063F7A0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A7B")]
	[Cpp2IlInjected.Address(RVA = "0x63F920", Offset = "0x63E920", VA = "0x18063F920")]
	public int GetLobbyBeastTeamCount()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A7C")]
	[Cpp2IlInjected.Address(RVA = "0x63FC70", Offset = "0x63EC70", VA = "0x18063FC70")]
	private void BeastTeamChange(LocalPlayerInfomationCache player, int oldTeam)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A7D")]
	[Cpp2IlInjected.Address(RVA = "0x63FCA0", Offset = "0x63ECA0", VA = "0x18063FCA0")]
	private void OnlineBeastTeamChange(OnlinePlayerInfomationCache player, int oldTeam)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A7E")]
	[Cpp2IlInjected.Address(RVA = "0x63FCD0", Offset = "0x63ECD0", VA = "0x18063FCD0")]
	public void DespawnBeast(int playerID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A7F")]
	[Cpp2IlInjected.Address(RVA = "0x63FDD0", Offset = "0x63EDD0", VA = "0x18063FDD0")]
	public void SpawnBeast(int playerID, int teamIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A80")]
	[Cpp2IlInjected.Address(RVA = "0x640030", Offset = "0x63F030", VA = "0x180640030")]
	public int GetSpawn(int playerID, int teamIndex)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A81")]
	[Cpp2IlInjected.Address(RVA = "0x6403B0", Offset = "0x63F3B0", VA = "0x1806403B0")]
	public void ResetPositions()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A82")]
	[Cpp2IlInjected.Address(RVA = "0x640890", Offset = "0x63F890", VA = "0x180640890")]
	public void ClearPositions()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A83")]
	[Cpp2IlInjected.Address(RVA = "0x640930", Offset = "0x63F930", VA = "0x180640930")]
	private void PositionAssignedChanged(int point, int player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A84")]
	[Cpp2IlInjected.Address(RVA = "0x640950", Offset = "0x63F950", VA = "0x180640950")]
	public int GetPointPlayerID(int point)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A85")]
	[Cpp2IlInjected.Address(RVA = "0x640990", Offset = "0x63F990", VA = "0x180640990")]
	public void StartPinRoutine()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A86")]
	[Cpp2IlInjected.Address(RVA = "0x640A00", Offset = "0x63FA00", VA = "0x180640A00")]
	public void EndPinRoutine()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A87")]
	[Cpp2IlInjected.Address(RVA = "0x640A40", Offset = "0x63FA40", VA = "0x180640A40")]
	[IteratorStateMachine(typeof(_003CPinBeastsRoutine_003Ed__37))]
	public IEnumerator PinBeastsRoutine()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002A88")]
	[Cpp2IlInjected.Address(RVA = "0x640A90", Offset = "0x63FA90", VA = "0x180640A90")]
	public BeastMenuManager()
	{
	}
}
