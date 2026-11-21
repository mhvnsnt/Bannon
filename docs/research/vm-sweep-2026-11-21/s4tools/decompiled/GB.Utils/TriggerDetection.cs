using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Utils;

[Cpp2IlInjected.Token(Token = "0x20007DA")]
public class TriggerDetection : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40027F2")]
	private Action enterAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40027F3")]
	private Action exitAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40027F4")]
	private BeastAction enterActionBeast;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40027F5")]
	private BeastAction stayActionBeast;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40027F6")]
	private BeastAction exitActionBeast;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40027F7")]
	private bool BeastsOnly;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x40027F8")]
	private bool AlwaysAlert;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40027F9")]
	private BodyEnum[] _listenBodyParts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40027FA")]
	private GameObject[] ListenForObj;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40027FB")]
	private bool _hasAny;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40027FC")]
	private List<ActorPartPresence> PresentActorParts;

	[Cpp2IlInjected.Token(Token = "0x170004E5")]
	private BodyEnum[] ListenBodyParts
	{
		[Cpp2IlInjected.Token(Token = "0x6003041")]
		[Cpp2IlInjected.Address(RVA = "0x4B0040", Offset = "0x4AF040", VA = "0x1804B0040")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6003042")]
		[Cpp2IlInjected.Address(RVA = "0x6D5E60", Offset = "0x6D4E60", VA = "0x1806D5E60")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003043")]
	[Cpp2IlInjected.Address(RVA = "0x6D5EB0", Offset = "0x6D4EB0", VA = "0x1806D5EB0")]
	public void Setup(Action onEnterResponse, Action onExitResponse, params GameObject[] ListenFor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003044")]
	[Cpp2IlInjected.Address(RVA = "0x6D5EC0", Offset = "0x6D4EC0", VA = "0x1806D5EC0")]
	public void Setup(BeastAction onEnterResponse, BeastAction onExitResponse, bool alwaysTrigger = false, params BodyEnum[] listenParts)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003045")]
	[Cpp2IlInjected.Address(RVA = "0x6D5F80", Offset = "0x6D4F80", VA = "0x1806D5F80")]
	public void Setup(BeastAction onEnterResponse, BeastAction onExitResponse, BeastAction onStayResponse, params BodyEnum[] listenParts)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003046")]
	[Cpp2IlInjected.Address(RVA = "0x6D6040", Offset = "0x6D5040", VA = "0x1806D6040")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003047")]
	[Cpp2IlInjected.Address(RVA = "0x6D6110", Offset = "0x6D5110", VA = "0x1806D6110")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003048")]
	[Cpp2IlInjected.Address(RVA = "0x6D69D0", Offset = "0x6D59D0", VA = "0x1806D69D0")]
	private void OnTriggerExit(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003049")]
	[Cpp2IlInjected.Address(RVA = "0x6D70A0", Offset = "0x6D60A0", VA = "0x1806D70A0")]
	private bool CheckTransformAgainstPartList(Actor actor, Transform xform)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600304A")]
	[Cpp2IlInjected.Address(RVA = "0x6D72C0", Offset = "0x6D62C0", VA = "0x1806D72C0")]
	public TriggerDetection()
	{
	}
}
