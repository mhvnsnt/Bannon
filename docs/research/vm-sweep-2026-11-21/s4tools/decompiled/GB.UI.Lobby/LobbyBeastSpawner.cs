using CS.CorePlatform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;
using GB.UI.Beasts;
using UnityEngine;

namespace GB.UI.Lobby;

[Cpp2IlInjected.Token(Token = "0x20006F8")]
public class LobbyBeastSpawner : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400236A")]
	[SerializeField]
	private BeastMenuManager _beastManager;

	[Cpp2IlInjected.Token(Token = "0x6002A45")]
	[Cpp2IlInjected.Address(RVA = "0x63C350", Offset = "0x63B350", VA = "0x18063C350")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A46")]
	[Cpp2IlInjected.Address(RVA = "0x63C360", Offset = "0x63B360", VA = "0x18063C360")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A47")]
	[Cpp2IlInjected.Address(RVA = "0x63C3E0", Offset = "0x63B3E0", VA = "0x18063C3E0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A48")]
	[Cpp2IlInjected.Address(RVA = "0x63C470", Offset = "0x63B470", VA = "0x18063C470")]
	public void RefreshSpawns()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A49")]
	[Cpp2IlInjected.Address(RVA = "0x63C750", Offset = "0x63B750", VA = "0x18063C750")]
	private void LobbyPlayerManager_OnAllawanceChange(BaseUserInfo arg1, int arg2, bool arg3, OnlineID id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A4A")]
	[Cpp2IlInjected.Address(RVA = "0x63C8D0", Offset = "0x63B8D0", VA = "0x18063C8D0")]
	public void SpawnBeastFor(int playerID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A4B")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LobbyBeastSpawner()
	{
	}
}
