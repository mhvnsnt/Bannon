using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004C4")]
public class CostumeDatabase
{
	[Cpp2IlInjected.Token(Token = "0x20004C5")]
	[CompilerGenerated]
	private sealed class _003CLoad_003Ed__12 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40018E7")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40018E8")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40018E9")]
		public CostumeDatabase _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40018EA")]
		private AsyncOperationHandle<IList<CostumeObject>> _003Cop_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x17000232")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001AD3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000233")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001AD5")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001AD0")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoad_003Ed__12(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001AD1")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001AD2")]
		[Cpp2IlInjected.Address(RVA = "0x4EDF00", Offset = "0x4ECF00", VA = "0x1804EDF00", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001AD4")]
		[Cpp2IlInjected.Address(RVA = "0x4EE490", Offset = "0x4ED490", VA = "0x1804EE490", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x40018E0")]
	public const string COSTUMES_LABEL = "Costume";

	[Cpp2IlInjected.Token(Token = "0x40018E1")]
	public const string COSTUME_ITEMS_LABEL = "CostumeItem";

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40018E2")]
	private List<CostumeObject> CostumeObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40018E3")]
	private SortedList<uint, CostumeObject> searchSpeeder;

	[Cpp2IlInjected.Token(Token = "0x40018E4")]
	private static CostumeDatabase _instance;

	[Cpp2IlInjected.Token(Token = "0x40018E5")]
	private static readonly object _lock;

	[Cpp2IlInjected.Token(Token = "0x17000230")]
	public bool IsLoaded
	{
		[Cpp2IlInjected.Token(Token = "0x6001AC4")]
		[Cpp2IlInjected.Address(RVA = "0x497900", Offset = "0x496900", VA = "0x180497900")]
		[CompilerGenerated]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001AC5")]
		[Cpp2IlInjected.Address(RVA = "0x4ECD40", Offset = "0x4EBD40", VA = "0x1804ECD40")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000231")]
	public static CostumeDatabase Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6001AC6")]
		[Cpp2IlInjected.Address(RVA = "0x4ECD50", Offset = "0x4EBD50", VA = "0x1804ECD50")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001AC7")]
	[Cpp2IlInjected.Address(RVA = "0x4ED0D0", Offset = "0x4EC0D0", VA = "0x1804ED0D0")]
	[IteratorStateMachine(typeof(_003CLoad_003Ed__12))]
	public IEnumerator Load()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AC8")]
	[Cpp2IlInjected.Address(RVA = "0x4ED120", Offset = "0x4EC120", VA = "0x1804ED120")]
	public CostumeObject GetCostumeObjectWithID(ushort id, bool isEnabled = false, bool isUnlocked = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AC9")]
	[Cpp2IlInjected.Address(RVA = "0x4ED2F0", Offset = "0x4EC2F0", VA = "0x1804ED2F0")]
	public List<CostumeObject> GetAllCostumeObjects(bool isEnabled = true, bool isUnlocked = true)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001ACA")]
	[Cpp2IlInjected.Address(RVA = "0x4ED440", Offset = "0x4EC440", VA = "0x1804ED440")]
	private List<CostumeObject> GetEnabled(List<CostumeObject> costumeObjectList)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001ACB")]
	[Cpp2IlInjected.Address(RVA = "0x4ED500", Offset = "0x4EC500", VA = "0x1804ED500")]
	private List<CostumeObject> GetUnlocked(List<CostumeObject> costumeObjectList)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001ACC")]
	[Cpp2IlInjected.Address(RVA = "0x4ED6E0", Offset = "0x4EC6E0", VA = "0x1804ED6E0")]
	private bool IsUnlocked(CostumeObject costumeObject)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001ACD")]
	[Cpp2IlInjected.Address(RVA = "0x4ED770", Offset = "0x4EC770", VA = "0x1804ED770")]
	private void ParseCostumeOperationResult(IList<CostumeObject> result)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001ACE")]
	[Cpp2IlInjected.Address(RVA = "0x4EDD90", Offset = "0x4ECD90", VA = "0x1804EDD90")]
	public CostumeDatabase()
	{
	}
}
