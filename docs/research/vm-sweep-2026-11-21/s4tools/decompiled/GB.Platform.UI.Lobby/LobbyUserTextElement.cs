using System.Collections.Generic;
using CS.CorePlatform;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Platform.UI.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000550")]
public class LobbyUserTextElement : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001B98")]
	public BaseUserInfo userInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001B99")]
	private bool _isHost;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001B9A")]
	[SerializeField]
	public Selectable selectable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001B9B")]
	[SerializeField]
	private GameObject hostImage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001B9C")]
	[SerializeField]
	private RawImage avatarImage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001B9D")]
	[SerializeField]
	private Text userName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001B9E")]
	private Texture2D avatarTexture;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001B9F")]
	[SerializeField]
	private MicActiveIconHandler micIcon;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001BA0")]
	[SerializeField]
	private GameObject guestBase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001BA1")]
	[SerializeField]
	private GameObject guestParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001BA2")]
	private List<GameObject> guestList;

	[Cpp2IlInjected.Token(Token = "0x170002A1")]
	public int TotalGuests
	{
		[Cpp2IlInjected.Token(Token = "0x6001EAA")]
		[Cpp2IlInjected.Address(RVA = "0x569620", Offset = "0x568620", VA = "0x180569620")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001EAB")]
		[Cpp2IlInjected.Address(RVA = "0x569660", Offset = "0x568660", VA = "0x180569660")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001EAC")]
	[Cpp2IlInjected.Address(RVA = "0x569B30", Offset = "0x568B30", VA = "0x180569B30")]
	public void SetUpElement()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EAD")]
	[Cpp2IlInjected.Address(RVA = "0x569CD0", Offset = "0x568CD0", VA = "0x180569CD0")]
	public void SetHostIcon(BaseUserInfo hostInfo)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EAE")]
	[Cpp2IlInjected.Address(RVA = "0x569E40", Offset = "0x568E40", VA = "0x180569E40")]
	public void SetHostIcon(bool toThis)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EAF")]
	[Cpp2IlInjected.Address(RVA = "0x569EB0", Offset = "0x568EB0", VA = "0x180569EB0")]
	public void KickMe()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EB0")]
	[Cpp2IlInjected.Address(RVA = "0x56A080", Offset = "0x569080", VA = "0x18056A080")]
	public LobbyUserTextElement()
	{
	}
}
