using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006BD")]
[CreateAssetMenu(fileName = "SpawnList", menuName = "Gang Beasts/Data/Spawn List", order = 1)]
public class SpawnList : ScriptableObject, ILoadedAsset, ICompleteTracker, IDataRegister
{
	[Cpp2IlInjected.Token(Token = "0x20006BE")]
	public enum SpawnType
	{
		[Cpp2IlInjected.Token(Token = "0x4002268")]
		Object,
		[Cpp2IlInjected.Token(Token = "0x4002269")]
		Actor
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20006BF")]
	public struct SpawnInfo
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400226A")]
		public SpawnType Type;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x400226B")]
		public GameObject Item;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400226C")]
		public Vector3 Offset;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
		[Cpp2IlInjected.Token(Token = "0x400226D")]
		public bool RandomRotate;
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002265")]
	[SerializeField]
	private GameObject _winItem;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002266")]
	[SerializeField]
	private SpawnInfo[] _spawnables;

	[Cpp2IlInjected.Token(Token = "0x17000430")]
	public GameObject WinItem
	{
		[Cpp2IlInjected.Token(Token = "0x600289C")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000431")]
	public SpawnInfo[] Spawnables
	{
		[Cpp2IlInjected.Token(Token = "0x600289D")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000432")]
	public bool IsDone
	{
		[Cpp2IlInjected.Token(Token = "0x600289E")]
		[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "8")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000433")]
	public AsyncOperationStatus Status
	{
		[Cpp2IlInjected.Token(Token = "0x600289F")]
		[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "9")]
		get
		{
			return default(AsyncOperationStatus);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60028A0")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public void LoadData([Optional] Action OnComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028A1")]
	[Cpp2IlInjected.Address(RVA = "0x61AAD0", Offset = "0x619AD0", VA = "0x18061AAD0", Slot = "10")]
	public void Register()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028A2")]
	[Cpp2IlInjected.Address(RVA = "0x61AC70", Offset = "0x619C70", VA = "0x18061AC70", Slot = "11")]
	public void Unregister()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028A3")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "4")]
	public bool Loading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60028A4")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	public void Unload()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028A5")]
	[Cpp2IlInjected.Address(RVA = "0x5664A0", Offset = "0x5654A0", VA = "0x1805664A0", Slot = "7")]
	public float PercentComplete()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60028A6")]
	[Cpp2IlInjected.Address(RVA = "0x3E2700", Offset = "0x3E1700", VA = "0x1803E2700")]
	public SpawnList()
	{
	}
}
