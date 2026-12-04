using System;
using System.Runtime.InteropServices;
using Audio;
using Cpp2IlInjected;
using GB.Game.Data;
using GB.Networking.Utils.Spawn;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006BC")]
[CreateAssetMenu(fileName = "SceneData", menuName = "Gang Beasts/Data/Scene Data", order = 1)]
public class SceneData : ScriptableObject, ILoadedAsset, ICompleteTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002255")]
	[SerializeField]
	private AssetReference _sceneRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002256")]
	[SerializeField]
	private SpawnList _spawnList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002257")]
	[SerializeField]
	private SpawnPatternCarrier _spawnPattern;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002258")]
	[SerializeField]
	private SceneAudioConfig _audioConfig;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002259")]
	[SerializeField]
	private WavesData _wavesData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400225A")]
	[SerializeField]
	private RumbleData _rumbleData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400225B")]
	[SerializeField]
	private FootballData _footballData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400225C")]
	[SerializeField]
	private CaptureTheFlagData _captureTheFlagData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400225D")]
	[SerializeField]
	private KingOfTheHillData _kingOfTheHillData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400225E")]
	[SerializeField]
	private AssetReference _overridesRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400225F")]
	private IDataCache _overrideData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002260")]
	private bool _loading;

	[Cpp2IlInjected.FieldOffset(Offset = "0x71")]
	[Cpp2IlInjected.Token(Token = "0x4002261")]
	private bool _loaded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4002262")]
	private Action _onCompleted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4002263")]
	private Action _onGameModeCompleted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4002264")]
	private ICompleteTracker _overrideLoad;

	[Cpp2IlInjected.Token(Token = "0x17000423")]
	public SceneAudioConfig AudioConfig
	{
		[Cpp2IlInjected.Token(Token = "0x6002888")]
		[Cpp2IlInjected.Address(RVA = "0x5777F0", Offset = "0x5767F0", VA = "0x1805777F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000424")]
	public WavesData WavesData
	{
		[Cpp2IlInjected.Token(Token = "0x6002889")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AD0", Offset = "0x4B5AD0", VA = "0x1804B6AD0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000425")]
	public RumbleData RumbleData
	{
		[Cpp2IlInjected.Token(Token = "0x600288A")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000426")]
	public FootballData FootballData
	{
		[Cpp2IlInjected.Token(Token = "0x600288B")]
		[Cpp2IlInjected.Address(RVA = "0x4B0040", Offset = "0x4AF040", VA = "0x1804B0040")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000427")]
	public CaptureTheFlagData CaptureTheFlagData
	{
		[Cpp2IlInjected.Token(Token = "0x600288C")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3C0", Offset = "0x4EE3C0", VA = "0x1804EF3C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000428")]
	public KingOfTheHillData KingOfTheHillData
	{
		[Cpp2IlInjected.Token(Token = "0x600288D")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3D0", Offset = "0x4EE3D0", VA = "0x1804EF3D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000429")]
	public AssetReference OverridesRef
	{
		[Cpp2IlInjected.Token(Token = "0x600288E")]
		[Cpp2IlInjected.Address(RVA = "0x5772C0", Offset = "0x5762C0", VA = "0x1805772C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700042A")]
	public IDataCache Overrides
	{
		[Cpp2IlInjected.Token(Token = "0x600288F")]
		[Cpp2IlInjected.Address(RVA = "0x517F00", Offset = "0x516F00", VA = "0x180517F00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700042B")]
	public AssetReference SceneRef
	{
		[Cpp2IlInjected.Token(Token = "0x6002890")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700042C")]
	public SpawnList SpawnList
	{
		[Cpp2IlInjected.Token(Token = "0x6002891")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700042D")]
	public SpawnPatternCarrier SpawnPattern
	{
		[Cpp2IlInjected.Token(Token = "0x6002892")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700042E")]
	public bool IsDone
	{
		[Cpp2IlInjected.Token(Token = "0x6002893")]
		[Cpp2IlInjected.Address(RVA = "0x619950", Offset = "0x618950", VA = "0x180619950", Slot = "8")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700042F")]
	public AsyncOperationStatus Status
	{
		[Cpp2IlInjected.Token(Token = "0x6002894")]
		[Cpp2IlInjected.Address(RVA = "0x619960", Offset = "0x618960", VA = "0x180619960", Slot = "9")]
		get
		{
			return default(AsyncOperationStatus);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002895")]
	[Cpp2IlInjected.Address(RVA = "0x6199D0", Offset = "0x6189D0", VA = "0x1806199D0", Slot = "5")]
	public void LoadData([Optional] Action OnComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002896")]
	[Cpp2IlInjected.Address(RVA = "0x619DC0", Offset = "0x618DC0", VA = "0x180619DC0")]
	private void OnOverrideDataLoaded(AsyncOperationStatus status, AssetReference item, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002897")]
	[Cpp2IlInjected.Address(RVA = "0x619E60", Offset = "0x618E60", VA = "0x180619E60")]
	private void OnInternalLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002898")]
	[Cpp2IlInjected.Address(RVA = "0x61A3D0", Offset = "0x6193D0", VA = "0x18061A3D0", Slot = "7")]
	public float PercentComplete()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6002899")]
	[Cpp2IlInjected.Address(RVA = "0x61A570", Offset = "0x619570", VA = "0x18061A570", Slot = "6")]
	public void Unload()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600289A")]
	[Cpp2IlInjected.Address(RVA = "0x61AAC0", Offset = "0x619AC0", VA = "0x18061AAC0", Slot = "4")]
	public bool Loading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600289B")]
	[Cpp2IlInjected.Address(RVA = "0x3E2700", Offset = "0x3E1700", VA = "0x1803E2700")]
	public SceneData()
	{
	}
}
