using Cpp2IlInjected;
using GB.Networking.Objects;
using GB.Platform.UI;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x20007A5")]
public class ScoreboardEntry : BoardEntry
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40026E9")]
	[SerializeField]
	private RawImage IconPanel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40026EA")]
	[SerializeField]
	private Text NamePanel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40026EB")]
	[SerializeField]
	private Text PingPanel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40026EC")]
	private Texture2D _playerIcon;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40026ED")]
	[SerializeField]
	private MicActiveIconHandler MicHandle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40026EE")]
	[HideInInspector]
	private bool _imageLoaded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40026EF")]
	[SerializeField]
	private Texture2D _fallbackIcon;

	[Cpp2IlInjected.Token(Token = "0x6002EBC")]
	[Cpp2IlInjected.Address(RVA = "0x695DF0", Offset = "0x694DF0", VA = "0x180695DF0", Slot = "4")]
	public override void Initialise(int connID, int controllerID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EBD")]
	[Cpp2IlInjected.Address(RVA = "0x695E00", Offset = "0x694E00", VA = "0x180695E00", Slot = "5")]
	public override void UpdateUI(NetBeast beast, NetPlatform platform, bool forceImageReload = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EBE")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ScoreboardEntry()
	{
	}
}
