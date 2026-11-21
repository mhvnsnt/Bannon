using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Platform.Utils;

[Cpp2IlInjected.Token(Token = "0x200055B")]
public class LoginEvent : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001BD9")]
	[SerializeField]
	private UnityEvent OnLogin;

	[Cpp2IlInjected.Token(Token = "0x6001EEC")]
	[Cpp2IlInjected.Address(RVA = "0x56CE60", Offset = "0x56BE60", VA = "0x18056CE60")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EED")]
	[Cpp2IlInjected.Address(RVA = "0x56D0C0", Offset = "0x56C0C0", VA = "0x18056D0C0")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EEE")]
	[Cpp2IlInjected.Address(RVA = "0x56D140", Offset = "0x56C140", VA = "0x18056D140")]
	private void PlatformEvents_OnMainUserStateEvent(bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EEF")]
	[Cpp2IlInjected.Address(RVA = "0x56D2B0", Offset = "0x56C2B0", VA = "0x18056D2B0")]
	public void TryLogin()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EF0")]
	[Cpp2IlInjected.Address(RVA = "0x56D480", Offset = "0x56C480", VA = "0x18056D480")]
	public void LogoutMain()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EF1")]
	[Cpp2IlInjected.Address(RVA = "0x56D520", Offset = "0x56C520", VA = "0x18056D520")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EF2")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LoginEvent()
	{
	}
}
