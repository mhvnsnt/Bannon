using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Femur;
using GB.Data.Loading;
using GB.Networking.Objects;
using GB.Setup;
using UnityEngine;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004CD")]
public class CostumePool : MonoBehaviour, IAsyncResourceLoader
{
	[Cpp2IlInjected.Token(Token = "0x20004CE")]
	[CompilerGenerated]
	private sealed class _003CLoadCostumeAssets_003Ed__32 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001918")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001919")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400191A")]
		public CostumePool _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700023B")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001B17")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700023C")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001B19")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001B14")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoadCostumeAssets_003Ed__32(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B15")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B16")]
		[Cpp2IlInjected.Address(RVA = "0x4F1290", Offset = "0x4F0290", VA = "0x1804F1290", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001B18")]
		[Cpp2IlInjected.Address(RVA = "0x4F1670", Offset = "0x4F0670", VA = "0x1804F1670", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20004CF")]
	[CompilerGenerated]
	private sealed class _003CLoadPlayerDataStepped_003Ed__36 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400191B")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400191C")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400191D")]
		public CostumePool _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400191E")]
		private List<CostumeSaveEntry> _003CsaveData_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400191F")]
		private int _003Ci_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x1700023D")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001B1D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700023E")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001B1F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001B1A")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoadPlayerDataStepped_003Ed__36(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B1B")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B1C")]
		[Cpp2IlInjected.Address(RVA = "0x4F16C0", Offset = "0x4F06C0", VA = "0x1804F16C0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001B1E")]
		[Cpp2IlInjected.Address(RVA = "0x4F18B0", Offset = "0x4F08B0", VA = "0x1804F18B0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x400190C")]
	public static CostumePool I;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400190E")]
	public ColorDatabase PlayerColorDatabase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400190F")]
	public ColorDatabase UserColorDatabase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001910")]
	public List<CostumeSaveEntry> _presetCostumes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001911")]
	public List<CostumeSaveEntry> _userCostumes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001912")]
	[SerializeField]
	private ResourceCache _beastLoader;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001913")]
	private Coroutine _playerLoading;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001914")]
	private CostumesAssetBundleLoader m_CostumesAssetBundleLoader;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001915")]
	public CostumeDatabase m_CostumeDatabase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001916")]
	public CostumePresetDatabase m_CostumePresetDatabase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001917")]
	private bool _isDone;

	[Cpp2IlInjected.Token(Token = "0x17000235")]
	public CostumeDatabase CostumeDatabase
	{
		[Cpp2IlInjected.Token(Token = "0x6001AF3")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3C0", Offset = "0x4EE3C0", VA = "0x1804EF3C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000236")]
	public CostumePresetDatabase CostumePresetDatabase
	{
		[Cpp2IlInjected.Token(Token = "0x6001AF4")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3D0", Offset = "0x4EE3D0", VA = "0x1804EF3D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000237")]
	public IDataCache BeastResources
	{
		[Cpp2IlInjected.Token(Token = "0x6001AF5")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3E0", Offset = "0x4EE3E0", VA = "0x1804EF3E0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000238")]
	public int CostumeCount
	{
		[Cpp2IlInjected.Token(Token = "0x6001AF6")]
		[Cpp2IlInjected.Address(RVA = "0x4EF430", Offset = "0x4EE430", VA = "0x1804EF430")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000239")]
	public int CustomCostumeCount
	{
		[Cpp2IlInjected.Token(Token = "0x6001AF7")]
		[Cpp2IlInjected.Address(RVA = "0x4EF480", Offset = "0x4EE480", VA = "0x1804EF480")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700023A")]
	public bool IsLoading
	{
		[Cpp2IlInjected.Token(Token = "0x6001AF8")]
		[Cpp2IlInjected.Address(RVA = "0x4EF4C0", Offset = "0x4EE4C0", VA = "0x1804EF4C0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000047")]
	public static event Action OnPoolLoaded
	{
		[Cpp2IlInjected.Token(Token = "0x6001AF0")]
		[Cpp2IlInjected.Address(RVA = "0x4EF210", Offset = "0x4EE210", VA = "0x1804EF210")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001AF1")]
		[Cpp2IlInjected.Address(RVA = "0x4EF2C0", Offset = "0x4EE2C0", VA = "0x1804EF2C0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001AF2")]
	[Cpp2IlInjected.Address(RVA = "0x4EF370", Offset = "0x4EE370", VA = "0x1804EF370")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AF9")]
	[Cpp2IlInjected.Address(RVA = "0x4EF4D0", Offset = "0x4EE4D0", VA = "0x1804EF4D0")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AFA")]
	[Cpp2IlInjected.Address(RVA = "0x4EF690", Offset = "0x4EE690", VA = "0x1804EF690", Slot = "4")]
	public void BeginAsyncLoading()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001AFB")]
	[Cpp2IlInjected.Address(RVA = "0x4EF6F0", Offset = "0x4EE6F0", VA = "0x1804EF6F0", Slot = "5")]
	public IList<object> GetAssetKeys()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AFC")]
	[Cpp2IlInjected.Address(RVA = "0x4EF7D0", Offset = "0x4EE7D0", VA = "0x1804EF7D0", Slot = "6")]
	public bool HasFinishedAsyncLoading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AFD")]
	[Cpp2IlInjected.Address(RVA = "0x4EF7E0", Offset = "0x4EE7E0", VA = "0x1804EF7E0", Slot = "7")]
	public bool HasErrors()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001AFE")]
	[Cpp2IlInjected.Address(RVA = "0x4EF8E0", Offset = "0x4EE8E0", VA = "0x1804EF8E0")]
	[IteratorStateMachine(typeof(_003CLoadCostumeAssets_003Ed__32))]
	private IEnumerator LoadCostumeAssets()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001AFF")]
	[Cpp2IlInjected.Address(RVA = "0x4EF930", Offset = "0x4EE930", VA = "0x1804EF930")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B00")]
	[Cpp2IlInjected.Address(RVA = "0x4EFB20", Offset = "0x4EEB20", VA = "0x1804EFB20")]
	private void LoadPresetCostumes()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B01")]
	[Cpp2IlInjected.Address(RVA = "0x4EFBF0", Offset = "0x4EEBF0", VA = "0x1804EFBF0")]
	private void LoadPlayerData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B02")]
	[Cpp2IlInjected.Address(RVA = "0x4EFC50", Offset = "0x4EEC50", VA = "0x1804EFC50")]
	[IteratorStateMachine(typeof(_003CLoadPlayerDataStepped_003Ed__36))]
	private IEnumerator LoadPlayerDataStepped()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B03")]
	[Cpp2IlInjected.Address(RVA = "0x4EFCA0", Offset = "0x4EECA0", VA = "0x1804EFCA0")]
	public int AddUserCostume(CostumeSaveEntry costumeSaveEntry, bool allowlocked = false)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001B04")]
	[Cpp2IlInjected.Address(RVA = "0x4EFE30", Offset = "0x4EEE30", VA = "0x1804EFE30")]
	public void AddUserCostumes(List<CostumeSaveEntry> costumeSaveObjects, bool allowlocked = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B05")]
	[Cpp2IlInjected.Address(RVA = "0x4EFF50", Offset = "0x4EEF50", VA = "0x1804EFF50")]
	private void AddUserCostumeSave(CostumeSaveEntry save, [Optional] string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B06")]
	[Cpp2IlInjected.Address(RVA = "0x4EFFF0", Offset = "0x4EEFF0", VA = "0x1804EFFF0")]
	public void AddUserCostumeSaveAt(int index, CostumeSaveEntry save, [Optional] string name)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B07")]
	[Cpp2IlInjected.Address(RVA = "0x4F00E0", Offset = "0x4EF0E0", VA = "0x1804F00E0")]
	private void AddUserCostumeInstance(string name, Actor costumeInstance)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B08")]
	[Cpp2IlInjected.Address(RVA = "0x4F0190", Offset = "0x4EF190", VA = "0x1804F0190")]
	private void AddUserCostumeInstanceAt(int index, string name, Actor costumeInstance)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B09")]
	[Cpp2IlInjected.Address(RVA = "0x4F0250", Offset = "0x4EF250", VA = "0x1804F0250")]
	public void UpdateUserCostumeAt(int index, CostumeSaveEntry costumeSaveEntry)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B0A")]
	[Cpp2IlInjected.Address(RVA = "0x4F02D0", Offset = "0x4EF2D0", VA = "0x1804F02D0")]
	public void DeleteUserCostumeAt(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B0B")]
	[Cpp2IlInjected.Address(RVA = "0x4F0330", Offset = "0x4EF330", VA = "0x1804F0330")]
	public CostumeSaveEntry GetRandomCostume()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B0C")]
	[Cpp2IlInjected.Address(RVA = "0x4F0460", Offset = "0x4EF460", VA = "0x1804F0460")]
	public CostumeSaveEntry GetCostumeEntry(int costumeIndex)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B0D")]
	[Cpp2IlInjected.Address(RVA = "0x4F0690", Offset = "0x4EF690", VA = "0x1804F0690")]
	public int GetCostumeEntryIndex(ushort[] costumeArticals)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001B0E")]
	[Cpp2IlInjected.Address(RVA = "0x4F07C0", Offset = "0x4EF7C0", VA = "0x1804F07C0")]
	public int GetCostumeEntryIndex(NetCostumeArticle[] costumeArticals)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001B0F")]
	[Cpp2IlInjected.Address(RVA = "0x4F08F0", Offset = "0x4EF8F0", VA = "0x1804F08F0")]
	public List<CostumeSaveEntry> VettCostumeSaveEntryList(List<CostumeSaveEntry> costumeSaveEntries, bool removeDubbleSloted = true, bool isUnlocked = true, bool isEnabled = true)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B10")]
	[Cpp2IlInjected.Address(RVA = "0x4F0A90", Offset = "0x4EFA90", VA = "0x1804F0A90")]
	public CostumeSaveEntry VettCostumeSaveEntry(CostumeSaveEntry costumeSaveEntry, bool removeDubbleSloted = true, bool isUnlocked = true, bool isEnabled = true)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B11")]
	[Cpp2IlInjected.Address(RVA = "0x4F0B60", Offset = "0x4EFB60", VA = "0x1804F0B60")]
	public List<CostumeSaveEntry.CostumeSaveItem> UnlockedCostumeSaveItems(List<CostumeSaveEntry.CostumeSaveItem> costumeSaveItems, bool isUnlocked = false, bool isEnabled = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B12")]
	[Cpp2IlInjected.Address(RVA = "0x4F0D60", Offset = "0x4EFD60", VA = "0x1804F0D60")]
	public List<CostumeSaveEntry.CostumeSaveItem> RemoveDubbleSlotedCostumeSaveItems(List<CostumeSaveEntry.CostumeSaveItem> costumeSaveItems)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B13")]
	[Cpp2IlInjected.Address(RVA = "0x4F11A0", Offset = "0x4F01A0", VA = "0x1804F11A0")]
	public CostumePool()
	{
	}
}
