using Costumes;
using Cpp2IlInjected;
using Femur;
using GB.Data;
using GB.Platform.Lobby;
using UnityEngine;

namespace GB.UI.Beasts;

[Cpp2IlInjected.Token(Token = "0x2000706")]
public class BeastMenuState : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000707")]
	private class PointState
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40023A9")]
		private BeastMenuState _parent;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40023AA")]
		private Actor _beast;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40023AB")]
		private bool _handsRaised;

		[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
		[Cpp2IlInjected.Token(Token = "0x40023AC")]
		private bool _teamOverride;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40023AD")]
		private ColorCache _colourCache;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40023AE")]
		private ColorCache _colourTeamCache;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x40023AF")]
		private CostumeSaveEntry _costumeCache;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x40023B0")]
		public int AvailableTeams;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x40023B1")]
		private LocalPlayerInfomationCache _linkedLocal;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x40023B2")]
		private OnlinePlayerInfomationCache _linkedOnline;

		[Cpp2IlInjected.Token(Token = "0x17000459")]
		public bool TeamOverride
		{
			[Cpp2IlInjected.Token(Token = "0x6002AAA")]
			[Cpp2IlInjected.Address(RVA = "0x643680", Offset = "0x642680", VA = "0x180643680")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700045A")]
		public Actor Beast
		{
			[Cpp2IlInjected.Token(Token = "0x6002AAB")]
			[Cpp2IlInjected.Address(RVA = "0x643690", Offset = "0x642690", VA = "0x180643690")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700045B")]
		public bool HandsRaised
		{
			[Cpp2IlInjected.Token(Token = "0x6002AAC")]
			[Cpp2IlInjected.Address(RVA = "0x643830", Offset = "0x642830", VA = "0x180643830")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700045C")]
		public ColorCache Colour
		{
			[Cpp2IlInjected.Token(Token = "0x6002AAD")]
			[Cpp2IlInjected.Address(RVA = "0x643840", Offset = "0x642840", VA = "0x180643840")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700045D")]
		public ColorCache TeamColour
		{
			[Cpp2IlInjected.Token(Token = "0x6002AAE")]
			[Cpp2IlInjected.Address(RVA = "0x643860", Offset = "0x642860", VA = "0x180643860")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700045E")]
		public CostumeSaveEntry Costume
		{
			[Cpp2IlInjected.Token(Token = "0x6002AAF")]
			[Cpp2IlInjected.Address(RVA = "0x643880", Offset = "0x642880", VA = "0x180643880")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002AA9")]
		[Cpp2IlInjected.Address(RVA = "0x6435A0", Offset = "0x6425A0", VA = "0x1806435A0")]
		public PointState(BeastMenuState parent)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AB0")]
		[Cpp2IlInjected.Address(RVA = "0x6438B0", Offset = "0x6428B0", VA = "0x1806438B0")]
		public void SetLink(LocalPlayerInfomationCache newLink)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AB1")]
		[Cpp2IlInjected.Address(RVA = "0x643B70", Offset = "0x642B70", VA = "0x180643B70")]
		public void SetLink(OnlinePlayerInfomationCache newLink)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AB2")]
		[Cpp2IlInjected.Address(RVA = "0x643F80", Offset = "0x642F80", VA = "0x180643F80")]
		private void OnlineStateChange(OnlinePlayerInfomationCache arg1, BeastUtils.PlayerState arg2)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AB3")]
		[Cpp2IlInjected.Address(RVA = "0x643FB0", Offset = "0x642FB0", VA = "0x180643FB0")]
		private void OnlineVoiceChange(OnlinePlayerInfomationCache arg1, Actor.Voice arg2)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AB4")]
		[Cpp2IlInjected.Address(RVA = "0x6440D0", Offset = "0x6430D0", VA = "0x1806440D0")]
		private void OnlineTeamChange(OnlinePlayerInfomationCache arg1, int arg2)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AB5")]
		[Cpp2IlInjected.Address(RVA = "0x6440E0", Offset = "0x6430E0", VA = "0x1806440E0")]
		private void OnlineCostumeChange(OnlinePlayerInfomationCache obj)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AB6")]
		[Cpp2IlInjected.Address(RVA = "0x644170", Offset = "0x643170", VA = "0x180644170")]
		private void OnlineColourChange(OnlinePlayerInfomationCache obj)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AB7")]
		[Cpp2IlInjected.Address(RVA = "0x6441F0", Offset = "0x6431F0", VA = "0x1806441F0")]
		public void ClearLinks(bool updateDraw)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AB8")]
		[Cpp2IlInjected.Address(RVA = "0x644600", Offset = "0x643600", VA = "0x180644600")]
		private void LocalChangeState(LocalPlayerInfomationCache playerID, BeastUtils.PlayerState oldValue, BeastUtils.PlayerState newValue)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AB9")]
		[Cpp2IlInjected.Address(RVA = "0x644620", Offset = "0x643620", VA = "0x180644620")]
		private void LocalChangeColour(LocalPlayerInfomationCache playerID, int oldValue, int newValue)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002ABA")]
		[Cpp2IlInjected.Address(RVA = "0x644690", Offset = "0x643690", VA = "0x180644690")]
		private void LocalChangeCostume(LocalPlayerInfomationCache playerID, int oldValue, int newValue)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002ABB")]
		[Cpp2IlInjected.Address(RVA = "0x6440D0", Offset = "0x6430D0", VA = "0x1806440D0")]
		private void LocalChangeTeam(LocalPlayerInfomationCache playerID, int oldValue, int newValue)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002ABC")]
		[Cpp2IlInjected.Address(RVA = "0x644710", Offset = "0x643710", VA = "0x180644710")]
		public void UpdateTeamColour()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002ABD")]
		[Cpp2IlInjected.Address(RVA = "0x6447C0", Offset = "0x6437C0", VA = "0x1806447C0")]
		private void UpdateBeast()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002ABE")]
		[Cpp2IlInjected.Address(RVA = "0x644800", Offset = "0x643800", VA = "0x180644800")]
		private void SetShowBeast()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002ABF")]
		[Cpp2IlInjected.Address(RVA = "0x644940", Offset = "0x643940", VA = "0x180644940")]
		private void SetHands()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AC0")]
		[Cpp2IlInjected.Address(RVA = "0x644B30", Offset = "0x643B30", VA = "0x180644B30")]
		private void SetColour()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AC1")]
		[Cpp2IlInjected.Address(RVA = "0x644C90", Offset = "0x643C90", VA = "0x180644C90")]
		private void SetCostumeSeq()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AC2")]
		[Cpp2IlInjected.Address(RVA = "0x644F10", Offset = "0x643F10", VA = "0x180644F10")]
		public void ResetCostume()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002AC3")]
		[Cpp2IlInjected.Address(RVA = "0x644FB0", Offset = "0x643FB0", VA = "0x180644FB0", Slot = "1")]
		~PointState()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40023A6")]
	[SerializeField]
	private BeastMenuSpawner _beastSpawnPoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40023A7")]
	[SerializeField]
	private BeastMenuManager _beastManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40023A8")]
	private PointState[] _pointStates;

	[Cpp2IlInjected.Token(Token = "0x6002AA2")]
	[Cpp2IlInjected.Address(RVA = "0x642420", Offset = "0x641420", VA = "0x180642420")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AA3")]
	[Cpp2IlInjected.Address(RVA = "0x642A10", Offset = "0x641A10", VA = "0x180642A10")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AA4")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void AssignCoroutine(PointState point, Coroutine routine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AA5")]
	[Cpp2IlInjected.Address(RVA = "0x642E10", Offset = "0x641E10", VA = "0x180642E10")]
	private void _beastManager_OnShowTeams()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AA6")]
	[Cpp2IlInjected.Address(RVA = "0x643110", Offset = "0x642110", VA = "0x180643110")]
	private void __beastSpawnPoints_OnBeastGenerated(int point, Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AA7")]
	[Cpp2IlInjected.Address(RVA = "0x6432E0", Offset = "0x6422E0", VA = "0x1806432E0")]
	private void _beastManager_OnPositionPlayerChanged(int point, int player)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002AA8")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BeastMenuState()
	{
	}
}
