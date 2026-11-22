using System.Collections.Generic;
using System.Runtime.CompilerServices;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Environment.Breakable;

[Cpp2IlInjected.Token(Token = "0x200081F")]
public class ManualBreaker : MonoBehaviour, IBreakable
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002926")]
	[SerializeField]
	private float _breaksPerMinMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002927")]
	[SerializeField]
	private float _breaksPerMinMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002928")]
	private float _breakTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002929")]
	private float _breakSecondsMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400292A")]
	private float _breakSecondsMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400292B")]
	[SerializeField]
	private List<MonoBehaviour> _iBreakablesCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400292C")]
	private List<IBreakable> _iBreakables;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400292D")]
	private bool _gameStarted;

	[Cpp2IlInjected.Token(Token = "0x17000515")]
	public bool TimeBroken
	{
		[Cpp2IlInjected.Token(Token = "0x60031C6")]
		[Cpp2IlInjected.Address(RVA = "0x6ED7A0", Offset = "0x6EC7A0", VA = "0x1806ED7A0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000516")]
	public bool IsBroken
	{
		[Cpp2IlInjected.Token(Token = "0x60031C7")]
		[Cpp2IlInjected.Address(RVA = "0x6ED7B0", Offset = "0x6EC7B0", VA = "0x1806ED7B0", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000517")]
	public IBreakable this[int index]
	{
		[Cpp2IlInjected.Token(Token = "0x60031C8")]
		[Cpp2IlInjected.Address(RVA = "0x6ED800", Offset = "0x6EC800", VA = "0x1806ED800")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400009E")]
	public event IBreakable.BreakableEvent OnBroken
	{
		[Cpp2IlInjected.Token(Token = "0x60031C4")]
		[Cpp2IlInjected.Address(RVA = "0x6ED680", Offset = "0x6EC680", VA = "0x1806ED680", Slot = "6")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60031C5")]
		[Cpp2IlInjected.Address(RVA = "0x6ED710", Offset = "0x6EC710", VA = "0x1806ED710", Slot = "7")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60031C9")]
	[Cpp2IlInjected.Address(RVA = "0x6ED890", Offset = "0x6EC890", VA = "0x1806ED890")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031CA")]
	[Cpp2IlInjected.Address(RVA = "0x6EDB80", Offset = "0x6ECB80", VA = "0x1806EDB80")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031CB")]
	[Cpp2IlInjected.Address(RVA = "0x6EDCC0", Offset = "0x6ECCC0", VA = "0x1806EDCC0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031CC")]
	[Cpp2IlInjected.Address(RVA = "0x6EDE70", Offset = "0x6ECE70", VA = "0x1806EDE70")]
	private void GameStateCheck(NetInt newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031CD")]
	[Cpp2IlInjected.Address(RVA = "0x6EDEA0", Offset = "0x6ECEA0", VA = "0x1806EDEA0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031CE")]
	[Cpp2IlInjected.Address(RVA = "0x6EE100", Offset = "0x6ED100", VA = "0x1806EE100", Slot = "5")]
	public void Break()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031CF")]
	[Cpp2IlInjected.Address(RVA = "0x6EE260", Offset = "0x6ED260", VA = "0x1806EE260")]
	public void BreakPoint(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031D0")]
	[Cpp2IlInjected.Address(RVA = "0x6EE380", Offset = "0x6ED380", VA = "0x1806EE380")]
	private void OnSubBroken(IBreakable brokenObject, object info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031D1")]
	[Cpp2IlInjected.Address(RVA = "0x6EE4E0", Offset = "0x6ED4E0", VA = "0x1806EE4E0")]
	[ContextMenu("Get lower breakables")]
	private void FindChildBreakables()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031D2")]
	[Cpp2IlInjected.Address(RVA = "0x6EE7B0", Offset = "0x6ED7B0", VA = "0x1806EE7B0")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031D3")]
	[Cpp2IlInjected.Address(RVA = "0x6EE930", Offset = "0x6ED930", VA = "0x1806EE930")]
	public ManualBreaker()
	{
	}
}
