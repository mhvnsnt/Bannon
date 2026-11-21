using Cpp2IlInjected;
using GB.Networking.Router;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Networking.Utils;

[Cpp2IlInjected.Token(Token = "0x2000833")]
public class RoutedEventListener : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002953")]
	[SerializeField]
	private EventRouter _eventRouter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002954")]
	[SerializeField]
	private int _triggerKey;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002955")]
	[SerializeField]
	private UnityEvent OnTrigger;

	[Cpp2IlInjected.Token(Token = "0x6003240")]
	[Cpp2IlInjected.Address(RVA = "0x6F5DB0", Offset = "0x6F4DB0", VA = "0x1806F5DB0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003241")]
	[Cpp2IlInjected.Address(RVA = "0x6F5F60", Offset = "0x6F4F60", VA = "0x1806F5F60")]
	private void Trigger()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003242")]
	[Cpp2IlInjected.Address(RVA = "0x6F5F80", Offset = "0x6F4F80", VA = "0x1806F5F80")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003243")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public RoutedEventListener()
	{
	}
}
