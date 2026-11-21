using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x2000627")]
[RequireComponent(typeof(Collider))]
public class FootballPopper : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001FDE")]
	[SerializeField]
	private UnityEvent AdditionalTriggerEvents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001FDF")]
	private Action<Football> cachedResponse;

	[Cpp2IlInjected.Token(Token = "0x600258D")]
	[Cpp2IlInjected.Address(RVA = "0x5EAED0", Offset = "0x5E9ED0", VA = "0x1805EAED0")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600258E")]
	[Cpp2IlInjected.Address(RVA = "0x3D5DD0", Offset = "0x3D4DD0", VA = "0x1803D5DD0")]
	public void SetupPopperLogic(Action<Football> response)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600258F")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public FootballPopper()
	{
	}
}
