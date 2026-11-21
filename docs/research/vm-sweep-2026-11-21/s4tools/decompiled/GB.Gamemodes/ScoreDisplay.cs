using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Networking.Objects;
using TMPro;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.Gamemodes;

[Cpp2IlInjected.Token(Token = "0x20005D0")]
public class ScoreDisplay : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001E21")]
	public GameModeEnum supportedGameModes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001E22")]
	public int gangID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001E23")]
	private TextMeshProUGUI textRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001E24")]
	private bool active;

	[Cpp2IlInjected.FieldOffset(Offset = "0x29")]
	[Cpp2IlInjected.Token(Token = "0x4001E25")]
	private bool visible;

	[Cpp2IlInjected.Token(Token = "0x6002270")]
	[Cpp2IlInjected.Address(RVA = "0x5B0E20", Offset = "0x5AFE20", VA = "0x1805B0E20")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002271")]
	[Cpp2IlInjected.Address(RVA = "0x5B1200", Offset = "0x5B0200", VA = "0x1805B1200")]
	private void RegisterForMessages()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002272")]
	[Cpp2IlInjected.Address(RVA = "0x5B12F0", Offset = "0x5B02F0", VA = "0x1805B12F0")]
	private void RegisterWithModel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002273")]
	[Cpp2IlInjected.Address(RVA = "0x5B1570", Offset = "0x5B0570", VA = "0x1805B1570")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002274")]
	[Cpp2IlInjected.Address(RVA = "0x5B1960", Offset = "0x5B0960", VA = "0x1805B1960")]
	private void OnSceneChange(Scene prev, Scene next)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002275")]
	[Cpp2IlInjected.Address(RVA = "0x5B1BF0", Offset = "0x5B0BF0", VA = "0x1805B1BF0")]
	private void OnModeChange(NetString newMode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002276")]
	[Cpp2IlInjected.Address(RVA = "0x5B1CB0", Offset = "0x5B0CB0", VA = "0x1805B1CB0")]
	private void OnNetGangAdded(NetGang gang)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002277")]
	[Cpp2IlInjected.Address(RVA = "0x5B1CB0", Offset = "0x5B0CB0", VA = "0x1805B1CB0")]
	private void OnNetGangUpdated(NetGang gang)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002278")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnNetGangRemoved(NetGang gang)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002279")]
	[Cpp2IlInjected.Address(RVA = "0x5B1D40", Offset = "0x5B0D40", VA = "0x1805B1D40")]
	public void Deactivate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600227A")]
	[Cpp2IlInjected.Address(RVA = "0x5B1DA0", Offset = "0x5B0DA0", VA = "0x1805B1DA0")]
	private void OnLoadingScreenShown()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600227B")]
	[Cpp2IlInjected.Address(RVA = "0x5B1E60", Offset = "0x5B0E60", VA = "0x1805B1E60")]
	private void OnLoadingScreenHidden()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600227C")]
	[Cpp2IlInjected.Address(RVA = "0x5B1F20", Offset = "0x5B0F20", VA = "0x1805B1F20")]
	private void PauseHandler()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600227D")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ScoreDisplay()
	{
	}
}
