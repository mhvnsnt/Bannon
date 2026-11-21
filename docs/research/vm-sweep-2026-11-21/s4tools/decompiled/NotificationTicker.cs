using CS.CorePlatform;
using Cpp2IlInjected;
using GB.Platform.Lobby.Messages;
using TMPro;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001F1")]
public class NotificationTicker : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4000860")]
	private static NotificationTicker instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000861")]
	public TextMeshProUGUI tickerText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000862")]
	[SerializeField]
	private Color normalTextColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000863")]
	[SerializeField]
	private Color errorTextColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000864")]
	private bool durationActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000865")]
	private float timer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000866")]
	private AnimFloat alpha;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000867")]
	private NotificationMessage _messageData;

	[Cpp2IlInjected.Token(Token = "0x170000ED")]
	public static NotificationTicker Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6000A0E")]
		[Cpp2IlInjected.Address(RVA = "0x758CB0", Offset = "0x757CB0", VA = "0x180758CB0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000A0D")]
	[Cpp2IlInjected.Address(RVA = "0x758C70", Offset = "0x757C70", VA = "0x180758C70")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A0F")]
	[Cpp2IlInjected.Address(RVA = "0x758CF0", Offset = "0x757CF0", VA = "0x180758CF0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A10")]
	[Cpp2IlInjected.Address(RVA = "0x758E00", Offset = "0x757E00", VA = "0x180758E00")]
	private void RecievedNotification(BaseUserInfo arg1, NotificationMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A11")]
	[Cpp2IlInjected.Address(RVA = "0x758F60", Offset = "0x757F60", VA = "0x180758F60")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A12")]
	[Cpp2IlInjected.Address(RVA = "0x759010", Offset = "0x758010", VA = "0x180759010")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A13")]
	[Cpp2IlInjected.Address(RVA = "0x7590D0", Offset = "0x7580D0", VA = "0x1807590D0")]
	public void Hide(bool hideImmediate = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A14")]
	[Cpp2IlInjected.Address(RVA = "0x759130", Offset = "0x758130", VA = "0x180759130")]
	public void ShowMessage(string message, bool isError, float hideAfter = -1f, bool broadcastToLobby = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A15")]
	[Cpp2IlInjected.Address(RVA = "0x759460", Offset = "0x758460", VA = "0x180759460")]
	public NotificationTicker()
	{
	}
}
