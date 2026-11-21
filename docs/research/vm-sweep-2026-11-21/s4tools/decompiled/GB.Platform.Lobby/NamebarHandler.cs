using System;
using CS.CorePlatform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;
using GB.Platform.UI;
using GB.UI.Beasts;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x200057D")]
public class NamebarHandler : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200057E")]
	private struct PingSetter
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001CA9")]
		public int number;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001CAA")]
		public GameObject images;

		[Cpp2IlInjected.Token(Token = "0x600209A")]
		[Cpp2IlInjected.Address(RVA = "0x596EA0", Offset = "0x595EA0", VA = "0x180596EA0")]
		public PingSetter(int _number, GameObject _images)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001C9B")]
	[SerializeField]
	private PingSetter[] _pingLevels;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001C9C")]
	[SerializeField]
	private GameObject _hostImage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001C9D")]
	[SerializeField]
	private TextMeshProUGUI _nameBar;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001C9E")]
	[SerializeField]
	private Text _nameBarFallback;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001C9F")]
	[SerializeField]
	private GameObject _joinSign;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001CA0")]
	[SerializeField]
	private GameObject _uiController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001CA1")]
	[SerializeField]
	private Collider _collider;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001CA2")]
	[SerializeField]
	private BeastMenuManager _beastManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001CA3")]
	[SerializeField]
	private int _pointID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4001CA4")]
	private int _controllerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001CA5")]
	private int _playerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001CA6")]
	private BaseUserInfo _currentUser;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001CA7")]
	private int _controllerCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001CA8")]
	[SerializeField]
	public MicActiveIconHandler CachedMicIcon;

	[Cpp2IlInjected.Token(Token = "0x170002E2")]
	public Collider Area
	{
		[Cpp2IlInjected.Token(Token = "0x6002088")]
		[Cpp2IlInjected.Address(RVA = "0x4B0040", Offset = "0x4AF040", VA = "0x1804B0040")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002E3")]
	public int PlayerID
	{
		[Cpp2IlInjected.Token(Token = "0x6002089")]
		[Cpp2IlInjected.Address(RVA = "0x596EB0", Offset = "0x595EB0", VA = "0x180596EB0")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600208A")]
		[Cpp2IlInjected.Address(RVA = "0x596EC0", Offset = "0x595EC0", VA = "0x180596EC0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002E4")]
	public Graphic NameGraphic
	{
		[Cpp2IlInjected.Token(Token = "0x600208B")]
		[Cpp2IlInjected.Address(RVA = "0x597000", Offset = "0x596000", VA = "0x180597000")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600208C")]
	[Cpp2IlInjected.Address(RVA = "0x597100", Offset = "0x596100", VA = "0x180597100")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600208D")]
	[Cpp2IlInjected.Address(RVA = "0x597680", Offset = "0x596680", VA = "0x180597680")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600208E")]
	[Cpp2IlInjected.Address(RVA = "0x597A40", Offset = "0x596A40", VA = "0x180597A40")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600208F")]
	[Cpp2IlInjected.Address(RVA = "0x597A50", Offset = "0x596A50", VA = "0x180597A50")]
	private void UIControllerChange()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002090")]
	[Cpp2IlInjected.Address(RVA = "0x597C00", Offset = "0x596C00", VA = "0x180597C00")]
	private void OnAllawanceChange(BaseUserInfo arg1, int arg2, bool arg3, OnlineID id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002091")]
	[Cpp2IlInjected.Address(RVA = "0x597CA0", Offset = "0x596CA0", VA = "0x180597CA0")]
	private void PlayerPositionChange(int point, int playerID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002092")]
	[Cpp2IlInjected.Address(RVA = "0x597E00", Offset = "0x596E00", VA = "0x180597E00")]
	private void UpdateLobbyVoip(BaseUserInfo arg1, int controllerID, bool arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002093")]
	[Cpp2IlInjected.Address(RVA = "0x597FE0", Offset = "0x596FE0", VA = "0x180597FE0")]
	private void UpdatePing(BaseUserInfo arg1, int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002094")]
	[Cpp2IlInjected.Address(RVA = "0x5981D0", Offset = "0x5971D0", VA = "0x1805981D0")]
	private void NewHost(BaseUserInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002095")]
	[Cpp2IlInjected.Address(RVA = "0x598460", Offset = "0x597460", VA = "0x180598460")]
	private void UpdateNamebar()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002096")]
	[Cpp2IlInjected.Address(RVA = "0x598590", Offset = "0x597590", VA = "0x180598590")]
	private void ShowPlayerInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002097")]
	[Cpp2IlInjected.Address(RVA = "0x5990C0", Offset = "0x5980C0", VA = "0x1805990C0")]
	private void ShowJoinInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002098")]
	[Cpp2IlInjected.Address(RVA = "0x599640", Offset = "0x598640", VA = "0x180599640")]
	private void DisableAllOnlineInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002099")]
	[Cpp2IlInjected.Address(RVA = "0x5999E0", Offset = "0x5989E0", VA = "0x1805999E0")]
	public NamebarHandler()
	{
	}
}
