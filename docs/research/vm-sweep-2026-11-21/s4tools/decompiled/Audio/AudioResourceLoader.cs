using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Core;
using GB.Setup;
using UnityEngine;

namespace Audio;

[Cpp2IlInjected.Token(Token = "0x2000370")]
public class AudioResourceLoader : MonoBehaviour, IAsyncResourceLoader
{
	[Cpp2IlInjected.Token(Token = "0x2000371")]
	[CompilerGenerated]
	private sealed class _003CLoadAudioConfigs_003Ed__19 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001417")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001418")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001419")]
		public AudioResourceLoader _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400141A")]
		private LoadResourceTask<AudioConfig> _003CaudioConfigAsyncLoadRequest_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400141B")]
		private LoadResourceTask<JukeboxConfig> _003CjukeBoxAsyncLoadRequest_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x1700017E")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001253")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700017F")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001255")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001250")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoadAudioConfigs_003Ed__19(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001251")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001252")]
		[Cpp2IlInjected.Address(RVA = "0x47B4F0", Offset = "0x47A4F0", VA = "0x18047B4F0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001254")]
		[Cpp2IlInjected.Address(RVA = "0x47BC00", Offset = "0x47AC00", VA = "0x18047BC00", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x400140B")]
	private const string AUDIO_CONFIG_ADDRESS = "Core/Audio/AudioConfig.asset";

	[Cpp2IlInjected.Token(Token = "0x400140C")]
	private const string AUDIO_JUKEBOX_ADDRESS = "Core/Audio/JukeboxConfig.asset";

	[Cpp2IlInjected.Token(Token = "0x400140D")]
	private const string AUDIO_ADDRESSABLE_LABEL = "Audio";

	[Cpp2IlInjected.Token(Token = "0x400140E")]
	public static Action OnCurrentAudioDataChanged;

	[Cpp2IlInjected.Token(Token = "0x400140F")]
	private static AudioConfig _mapTracker;

	[Cpp2IlInjected.Token(Token = "0x4001410")]
	public static GlobalMusicConfig GlobalMusicData;

	[Cpp2IlInjected.Token(Token = "0x4001411")]
	public static TransitionTimes TransitionTimeData;

	[Cpp2IlInjected.Token(Token = "0x4001412")]
	public static UISoundConfig UISoundData;

	[Cpp2IlInjected.Token(Token = "0x4001413")]
	public static KOSoundConfig KOSoundConfig;

	[Cpp2IlInjected.Token(Token = "0x4001414")]
	public static SceneAudioConfig CurrentSceneAudioConfig;

	[Cpp2IlInjected.Token(Token = "0x4001415")]
	public static JukeboxConfig JukeboxData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001416")]
	private bool _isDone;

	[Cpp2IlInjected.Token(Token = "0x6001244")]
	[Cpp2IlInjected.Address(RVA = "0x47AC30", Offset = "0x479C30", VA = "0x18047AC30")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001245")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0")]
	public bool HasCompletedLoading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001246")]
	[Cpp2IlInjected.Address(RVA = "0x47ACF0", Offset = "0x479CF0", VA = "0x18047ACF0")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001247")]
	[Cpp2IlInjected.Address(RVA = "0x47AD40", Offset = "0x479D40", VA = "0x18047AD40", Slot = "5")]
	public IList<object> GetAssetKeys()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001248")]
	[Cpp2IlInjected.Address(RVA = "0x47ADD0", Offset = "0x479DD0", VA = "0x18047ADD0", Slot = "4")]
	public void BeginAsyncLoading()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001249")]
	[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280", Slot = "6")]
	public bool HasFinishedAsyncLoading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600124A")]
	[Cpp2IlInjected.Address(RVA = "0x47AE30", Offset = "0x479E30", VA = "0x18047AE30", Slot = "7")]
	public bool HasErrors()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600124B")]
	[Cpp2IlInjected.Address(RVA = "0x47B010", Offset = "0x47A010", VA = "0x18047B010")]
	[IteratorStateMachine(typeof(_003CLoadAudioConfigs_003Ed__19))]
	private IEnumerator LoadAudioConfigs()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600124C")]
	[Cpp2IlInjected.Address(RVA = "0x47B060", Offset = "0x47A060", VA = "0x18047B060")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600124D")]
	[Cpp2IlInjected.Address(RVA = "0x47B250", Offset = "0x47A250", VA = "0x18047B250")]
	public static SceneAudioConfig GetLevelData()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600124E")]
	[Cpp2IlInjected.Address(RVA = "0x47B2D0", Offset = "0x47A2D0", VA = "0x18047B2D0")]
	public void LevelChanged()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600124F")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public AudioResourceLoader()
	{
	}
}
