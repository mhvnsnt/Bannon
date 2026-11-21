using Cpp2IlInjected;
using GB.Networking.Messages;
using TMPro;
using UnityEngine;
using UnityEngine.Networking;
using UnityEngine.SceneManagement;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006F6")]
public class SimpleTimeDisplay : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400235F")]
	[SerializeField]
	private TextMeshProUGUI textRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002360")]
	private int timer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002361")]
	private bool active;

	[Cpp2IlInjected.FieldOffset(Offset = "0x25")]
	[Cpp2IlInjected.Token(Token = "0x4002362")]
	private bool visible;

	[Cpp2IlInjected.Token(Token = "0x6002A20")]
	[Cpp2IlInjected.Address(RVA = "0x6390E0", Offset = "0x6380E0", VA = "0x1806390E0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A21")]
	[Cpp2IlInjected.Address(RVA = "0x639450", Offset = "0x638450", VA = "0x180639450")]
	private void RegisterForMessages()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A22")]
	[Cpp2IlInjected.Address(RVA = "0x639500", Offset = "0x638500", VA = "0x180639500")]
	private void RegisterWithModel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A23")]
	[Cpp2IlInjected.Address(RVA = "0x6395B0", Offset = "0x6385B0", VA = "0x1806395B0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A24")]
	[Cpp2IlInjected.Address(RVA = "0x639850", Offset = "0x638850", VA = "0x180639850")]
	private void OnSceneChange(Scene prev, Scene next)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A25")]
	[Cpp2IlInjected.Address(RVA = "0x6398B0", Offset = "0x6388B0", VA = "0x1806398B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A26")]
	[Cpp2IlInjected.Address(RVA = "0x639A90", Offset = "0x638A90", VA = "0x180639A90")]
	private void PauseHandler()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A27")]
	[Cpp2IlInjected.Address(RVA = "0x639BD0", Offset = "0x638BD0", VA = "0x180639BD0")]
	private void OnLoadingScreenShown()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A28")]
	[Cpp2IlInjected.Address(RVA = "0x639C90", Offset = "0x638C90", VA = "0x180639C90")]
	private void OnLoadingScreenHidden()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A29")]
	[Cpp2IlInjected.Address(RVA = "0x639850", Offset = "0x638850", VA = "0x180639850")]
	public void Deactivate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A2A")]
	[Cpp2IlInjected.Address(RVA = "0x639D50", Offset = "0x638D50", VA = "0x180639D50")]
	public void SetTimestamp(NetTimerMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A2B")]
	[Cpp2IlInjected.Address(RVA = "0x639EE0", Offset = "0x638EE0", VA = "0x180639EE0")]
	public SimpleTimeDisplay()
	{
	}
}
