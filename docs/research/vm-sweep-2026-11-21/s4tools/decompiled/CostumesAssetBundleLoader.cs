using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Costumes;
using Cpp2IlInjected;
using GB.Core;
using UnityEngine.AddressableAssets;

[Cpp2IlInjected.Token(Token = "0x2000017")]
public class CostumesAssetBundleLoader
{
	[Cpp2IlInjected.Token(Token = "0x2000018")]
	[CompilerGenerated]
	private sealed class _003CLoadCostumeDatabases_003Ed__17 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000069")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400006A")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400006B")]
		public CostumesAssetBundleLoader _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400006C")]
		private AssetReference _003CassetRequestPres_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400006D")]
		private LoadResourceTask<CostumePresetDatabase> _003CdataPres_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x17000006")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600007C")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000007")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600007E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000079")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoadCostumeDatabases_003Ed__17(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600007A")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600007B")]
		[Cpp2IlInjected.Address(RVA = "0x3C72D0", Offset = "0x3C62D0", VA = "0x1803C72D0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600007D")]
		[Cpp2IlInjected.Address(RVA = "0x3C7570", Offset = "0x3C6570", VA = "0x1803C7570", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4000060")]
	public const string k_CostumeDatabasesBundleName = "costume-databases";

	[Cpp2IlInjected.Token(Token = "0x4000061")]
	public const string k_CostumeSharedMaterialsBundleName = "costume-shared-materials";

	[Cpp2IlInjected.Token(Token = "0x4000062")]
	public static readonly string k_AssetBundleDirectory;

	[Cpp2IlInjected.Token(Token = "0x4000063")]
	public const string k_CostumeScriptableObjectsDirectory = "Assets/Costumes/BundleAssets/ScriptableObjects";

	[Cpp2IlInjected.Token(Token = "0x4000064")]
	public const string k_CostumeSharedMaterialsDirectory = "Assets/Costumes/BundleAssets/Materials";

	[Cpp2IlInjected.Token(Token = "0x4000065")]
	public const string k_CostumePresetDatabasePath = "Assets/Costumes/BundleAssets/ScriptableObjects/CostumePresetDatabase.asset";

	[Cpp2IlInjected.Token(Token = "0x4000066")]
	private static readonly string k_CostumePresetDatabaseAssetName;

	[Cpp2IlInjected.Token(Token = "0x17000003")]
	public static AssetReference CostumePresetDatabaseRef
	{
		[Cpp2IlInjected.Token(Token = "0x6000070")]
		[Cpp2IlInjected.Address(RVA = "0x3C7090", Offset = "0x3C6090", VA = "0x1803C7090")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000004")]
	public CostumeDatabase CostumeDatabase
	{
		[Cpp2IlInjected.Token(Token = "0x6000071")]
		[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000072")]
		[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000005")]
	public CostumePresetDatabase CostumePresetDatabase
	{
		[Cpp2IlInjected.Token(Token = "0x6000073")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000074")]
		[Cpp2IlInjected.Address(RVA = "0x3C7170", Offset = "0x3C6170", VA = "0x1803C7170")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000075")]
	[Cpp2IlInjected.Address(RVA = "0x3C7180", Offset = "0x3C6180", VA = "0x1803C7180")]
	[IteratorStateMachine(typeof(_003CLoadCostumeDatabases_003Ed__17))]
	public IEnumerator LoadCostumeDatabases()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000076")]
	[Cpp2IlInjected.Address(RVA = "0x3C71D0", Offset = "0x3C61D0", VA = "0x1803C71D0")]
	public void ReleaseAssets()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000077")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public CostumesAssetBundleLoader()
	{
	}
}
