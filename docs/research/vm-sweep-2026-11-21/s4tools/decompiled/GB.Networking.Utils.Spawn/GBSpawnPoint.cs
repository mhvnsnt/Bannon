using System;
using CoreNet.Utils;
using Cpp2IlInjected;
using GB.Utils;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Networking.Utils.Spawn;

[Cpp2IlInjected.Token(Token = "0x200083D")]
public class GBSpawnPoint : CoreNetSpawnPosition, ISerializationCallbackReceiver
{
	[Cpp2IlInjected.Token(Token = "0x200083E")]
	[Flags]
	public enum SpawnPointTypes
	{
		[Cpp2IlInjected.Token(Token = "0x4002978")]
		Player = 1,
		[Cpp2IlInjected.Token(Token = "0x4002979")]
		AI = 2,
		[Cpp2IlInjected.Token(Token = "0x400297A")]
		StartPoint = 4,
		[Cpp2IlInjected.Token(Token = "0x400297B")]
		RespawnPoint = 8,
		[Cpp2IlInjected.Token(Token = "0x400297C")]
		FootballPoint = 0x10,
		[Cpp2IlInjected.Token(Token = "0x400297D")]
		CTFFlag = 0x20,
		[Cpp2IlInjected.Token(Token = "0x400297E")]
		HillPoint = 0x40
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002972")]
	[SerializeField]
	[EnumUtils.EnumFlags]
	[Tooltip("Spawn Point Type")]
	private SpawnPointTypes _spawnPointType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002973")]
	[SerializeField]
	[Tooltip("Spawn point will only spawn for the team that is assigned to this group index (-1 = any | -2 = unassigned | -3 = don't care)")]
	private int _groupIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002974")]
	[SerializeField]
	[Tooltip("Spawn point will only spawn for the team that is assigned index (-1 = any | -2 = unassigned | -3 = don't care)")]
	private int _teamIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4002975")]
	[Tooltip("Weight of use over other points")]
	[SerializeField]
	private int _ID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002976")]
	[SerializeField]
	private UnityEvent<int> OnGangSet;

	[Cpp2IlInjected.Token(Token = "0x17000522")]
	public SpawnPointTypes SpawnPointType
	{
		[Cpp2IlInjected.Token(Token = "0x600325D")]
		[Cpp2IlInjected.Address(RVA = "0x3CBD50", Offset = "0x3CAD50", VA = "0x1803CBD50")]
		get
		{
			return default(SpawnPointTypes);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000523")]
	public virtual int GroupIndex
	{
		[Cpp2IlInjected.Token(Token = "0x600325E")]
		[Cpp2IlInjected.Address(RVA = "0x5AE880", Offset = "0x5AD880", VA = "0x1805AE880", Slot = "10")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600325F")]
		[Cpp2IlInjected.Address(RVA = "0x5AE890", Offset = "0x5AD890", VA = "0x1805AE890", Slot = "11")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000524")]
	public virtual int TeamIndex
	{
		[Cpp2IlInjected.Token(Token = "0x6003260")]
		[Cpp2IlInjected.Address(RVA = "0x529950", Offset = "0x528950", VA = "0x180529950", Slot = "12")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6003261")]
		[Cpp2IlInjected.Address(RVA = "0x6F73E0", Offset = "0x6F63E0", VA = "0x1806F73E0", Slot = "13")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000525")]
	public virtual int Size
	{
		[Cpp2IlInjected.Token(Token = "0x6003262")]
		[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "14")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000526")]
	public virtual int Used
	{
		[Cpp2IlInjected.Token(Token = "0x6003263")]
		[Cpp2IlInjected.Address(RVA = "0x6F7440", Offset = "0x6F6440", VA = "0x1806F7440", Slot = "15")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000527")]
	public virtual int ID
	{
		[Cpp2IlInjected.Token(Token = "0x6003264")]
		[Cpp2IlInjected.Address(RVA = "0x594620", Offset = "0x593620", VA = "0x180594620", Slot = "16")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000528")]
	public virtual bool Free
	{
		[Cpp2IlInjected.Token(Token = "0x6003265")]
		[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "17")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003266")]
	[Cpp2IlInjected.Address(RVA = "0x6F7470", Offset = "0x6F6470", VA = "0x1806F7470", Slot = "18")]
	public virtual void Use(SpawnParams param)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003267")]
	[Cpp2IlInjected.Address(RVA = "0x6F7490", Offset = "0x6F6490", VA = "0x1806F7490")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003268")]
	[Cpp2IlInjected.Address(RVA = "0x6F7580", Offset = "0x6F6580", VA = "0x1806F7580")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003269")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	public void OnBeforeSerialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600326A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public void OnAfterDeserialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600326B")]
	[Cpp2IlInjected.Address(RVA = "0x6F6820", Offset = "0x6F5820", VA = "0x1806F6820")]
	public GBSpawnPoint()
	{
	}
}
