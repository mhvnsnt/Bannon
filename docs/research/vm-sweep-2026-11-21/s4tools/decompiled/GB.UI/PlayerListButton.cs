using CS.CorePlatform;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006E8")]
public class PlayerListButton : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400230A")]
	private BaseUserInfo _userTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400230B")]
	private int _userController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x400230C")]
	private int _userCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400230D")]
	private int _connectionID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x400230E")]
	private bool _voiceActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400230F")]
	[SerializeField]
	private TextMeshProUGUI _text;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002310")]
	[SerializeField]
	private GameObject _talking;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002311")]
	[SerializeField]
	private GameObject _muted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002312")]
	[SerializeField]
	private Selectable _uiNavigation;

	[Cpp2IlInjected.Token(Token = "0x17000441")]
	public BaseUserInfo UserTarget
	{
		[Cpp2IlInjected.Token(Token = "0x6002981")]
		[Cpp2IlInjected.Address(RVA = "0x5764E0", Offset = "0x5754E0", VA = "0x1805764E0")]
		get
		{
			return default(BaseUserInfo);
		}
		[Cpp2IlInjected.Token(Token = "0x6002982")]
		[Cpp2IlInjected.Address(RVA = "0x62A120", Offset = "0x629120", VA = "0x18062A120")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000442")]
	public int UserController
	{
		[Cpp2IlInjected.Token(Token = "0x6002983")]
		[Cpp2IlInjected.Address(RVA = "0x574F70", Offset = "0x573F70", VA = "0x180574F70")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002984")]
		[Cpp2IlInjected.Address(RVA = "0x5447C0", Offset = "0x5437C0", VA = "0x1805447C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000443")]
	public int UserCounter
	{
		[Cpp2IlInjected.Token(Token = "0x6002985")]
		[Cpp2IlInjected.Address(RVA = "0x590A20", Offset = "0x58FA20", VA = "0x180590A20")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002986")]
		[Cpp2IlInjected.Address(RVA = "0x62A140", Offset = "0x629140", VA = "0x18062A140")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000444")]
	public int ConnectionID
	{
		[Cpp2IlInjected.Token(Token = "0x6002987")]
		[Cpp2IlInjected.Address(RVA = "0x566F50", Offset = "0x565F50", VA = "0x180566F50")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002988")]
		[Cpp2IlInjected.Address(RVA = "0x62A150", Offset = "0x629150", VA = "0x18062A150")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000445")]
	public Selectable UINav
	{
		[Cpp2IlInjected.Token(Token = "0x6002989")]
		[Cpp2IlInjected.Address(RVA = "0x517F10", Offset = "0x516F10", VA = "0x180517F10")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600298A")]
	[Cpp2IlInjected.Address(RVA = "0x62A160", Offset = "0x629160", VA = "0x18062A160")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600298B")]
	[Cpp2IlInjected.Address(RVA = "0x62A1E0", Offset = "0x6291E0", VA = "0x18062A1E0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600298C")]
	[Cpp2IlInjected.Address(RVA = "0x62A260", Offset = "0x629260", VA = "0x18062A260")]
	public void SetColour(Color colour)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600298D")]
	[Cpp2IlInjected.Address(RVA = "0x62A380", Offset = "0x629380", VA = "0x18062A380")]
	public void SetText(string text)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600298E")]
	[Cpp2IlInjected.Address(RVA = "0x62A4D0", Offset = "0x6294D0", VA = "0x18062A4D0")]
	public void ToggleMute()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600298F")]
	[Cpp2IlInjected.Address(RVA = "0x62A650", Offset = "0x629650", VA = "0x18062A650")]
	public void ShowInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002990")]
	[Cpp2IlInjected.Address(RVA = "0x62A710", Offset = "0x629710", VA = "0x18062A710")]
	private void PlatformEvents_OnVoiceMuteStateChangedEvent(BaseUserInfo info, bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002991")]
	[Cpp2IlInjected.Address(RVA = "0x62A720", Offset = "0x629720", VA = "0x18062A720")]
	public void UpdateVoiceChat(bool active)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002992")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PlayerListButton()
	{
	}
}
