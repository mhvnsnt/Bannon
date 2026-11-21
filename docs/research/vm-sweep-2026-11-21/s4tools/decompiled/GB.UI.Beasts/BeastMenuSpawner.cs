using System;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.UI.Beasts;

[Cpp2IlInjected.Token(Token = "0x2000704")]
public class BeastMenuSpawner : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000705")]
	private class ActorHolder
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40023A4")]
		public Actor beast;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40023A5")]
		public bool locked;

		[Cpp2IlInjected.Token(Token = "0x6002AA1")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public ActorHolder()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400239F")]
	public Action<int, Actor> OnBeastGenerated;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40023A0")]
	[SerializeField]
	private Transform[] _spawnPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40023A1")]
	[SerializeField]
	private Transform _beastParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40023A2")]
	private bool _isReady;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40023A3")]
	private ActorHolder[] _actorHolders;

	[Cpp2IlInjected.Token(Token = "0x17000458")]
	public int TotalPoints
	{
		[Cpp2IlInjected.Token(Token = "0x6002A97")]
		[Cpp2IlInjected.Address(RVA = "0x58DA30", Offset = "0x58CA30", VA = "0x18058DA30")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002A98")]
	[Cpp2IlInjected.Address(RVA = "0x641610", Offset = "0x640610", VA = "0x180641610")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A99")]
	[Cpp2IlInjected.Address(RVA = "0x641620", Offset = "0x640620", VA = "0x180641620")]
	private void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A9A")]
	[Cpp2IlInjected.Address(RVA = "0x6417A0", Offset = "0x6407A0", VA = "0x1806417A0")]
	private Actor GenBeastFor(int point)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002A9B")]
	[Cpp2IlInjected.Address(RVA = "0x641CD0", Offset = "0x640CD0", VA = "0x180641CD0")]
	public Actor GetActor(int point)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002A9C")]
	[Cpp2IlInjected.Address(RVA = "0x641FE0", Offset = "0x640FE0", VA = "0x180641FE0")]
	public bool GetLock(int point)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A9D")]
	[Cpp2IlInjected.Address(RVA = "0x642140", Offset = "0x641140", VA = "0x180642140")]
	public void SetLock(int point, bool locked)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A9E")]
	[Cpp2IlInjected.Address(RVA = "0x6421A0", Offset = "0x6411A0", VA = "0x1806421A0")]
	public int SetPointFor(Actor point)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A9F")]
	[Cpp2IlInjected.Address(RVA = "0x6423D0", Offset = "0x6413D0", VA = "0x1806423D0")]
	public int GetFirstFreePoint()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002AA0")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BeastMenuSpawner()
	{
	}
}
