using System;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Audio;
using UnityEngine.SceneManagement;

namespace Audio;

[Cpp2IlInjected.Token(Token = "0x2000365")]
public class AudioController : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000366")]
	public class PooledAudioSource
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40013D7")]
		public AudioSource audioSource;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40013D8")]
		public Transform transform;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40013D9")]
		public Transform target;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40013DA")]
		public Action onComplete;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40013DB")]
		public float volume;

		[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
		[Cpp2IlInjected.Token(Token = "0x40013DC")]
		public VolumeLevels.SoundType type;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x40013DD")]
		public float timePlayed;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x40013DE")]
		public MeshRenderer debugMeshRenderer;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x40013DF")]
		public float delay;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x40013E0")]
		public string clipName;

		[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
		[Cpp2IlInjected.Token(Token = "0x40013E1")]
		public float nameDisplayTimer;

		[Cpp2IlInjected.Token(Token = "0x600122E")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public PooledAudioSource()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000367")]
	public class PooledAudioTrack
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40013E2")]
		public AudioSource audioSource;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40013E3")]
		public Transform transform;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40013E4")]
		public float maxVolume;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40013E5")]
		public AnimFloat animVolume;

		[Cpp2IlInjected.Token(Token = "0x600122F")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public PooledAudioTrack()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x40013C8")]
	private static int kPoolSize;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40013C9")]
	private int pooledSourceIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40013CA")]
	private PooledAudioSource[] _pooledSources;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40013CB")]
	private AnimFloat _globalFadeVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40013CC")]
	private AnimFloat _SFXChannelFadeVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40013CD")]
	private AnimFloat _InterfaceChannelFadeVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40013CE")]
	private AnimFloat _VocalChannelFadeVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40013D1")]
	private PooledAudioTrack[] _pooledTracks;

	[Cpp2IlInjected.Token(Token = "0x40013D2")]
	private const AudioRolloffMode defaultRolloffMode = AudioRolloffMode.Logarithmic;

	[Cpp2IlInjected.Token(Token = "0x40013D3")]
	private const float defaultMaxDistance = 150f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40013D4")]
	public Mesh debugMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40013D5")]
	private AudioMixerGroup _ambienceAudioMixerGroup;

	[Cpp2IlInjected.Token(Token = "0x40013D6")]
	private static AudioController _instance;

	[Cpp2IlInjected.Token(Token = "0x17000178")]
	public static int kNumMusicTracks
	{
		[Cpp2IlInjected.Token(Token = "0x60011FC")]
		[Cpp2IlInjected.Address(RVA = "0x473000", Offset = "0x472000", VA = "0x180473000")]
		[CompilerGenerated]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60011FD")]
		[Cpp2IlInjected.Address(RVA = "0x473050", Offset = "0x472050", VA = "0x180473050")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000179")]
	public static int kNumAmbienceTracks
	{
		[Cpp2IlInjected.Token(Token = "0x60011FE")]
		[Cpp2IlInjected.Address(RVA = "0x4730B0", Offset = "0x4720B0", VA = "0x1804730B0")]
		[CompilerGenerated]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60011FF")]
		[Cpp2IlInjected.Address(RVA = "0x473100", Offset = "0x472100", VA = "0x180473100")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700017A")]
	private AudioMixerGroup AmbienceAudioMixerGroup
	{
		[Cpp2IlInjected.Token(Token = "0x6001200")]
		[Cpp2IlInjected.Address(RVA = "0x473160", Offset = "0x472160", VA = "0x180473160")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700017B")]
	public static AudioController Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6001201")]
		[Cpp2IlInjected.Address(RVA = "0x473250", Offset = "0x472250", VA = "0x180473250")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60011FB")]
	[Cpp2IlInjected.Address(RVA = "0x472F90", Offset = "0x471F90", VA = "0x180472F90")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001202")]
	[Cpp2IlInjected.Address(RVA = "0x4733D0", Offset = "0x4723D0", VA = "0x1804733D0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001203")]
	[Cpp2IlInjected.Address(RVA = "0x473FF0", Offset = "0x472FF0", VA = "0x180473FF0")]
	public void EnableDebugRender(bool enable)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001204")]
	[Cpp2IlInjected.Address(RVA = "0x4740D0", Offset = "0x4730D0", VA = "0x1804740D0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001205")]
	[Cpp2IlInjected.Address(RVA = "0x474300", Offset = "0x473300", VA = "0x180474300")]
	private void OnSceneChange(Scene scene, LoadSceneMode mode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001206")]
	[Cpp2IlInjected.Address(RVA = "0x4745B0", Offset = "0x4735B0", VA = "0x1804745B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001207")]
	[Cpp2IlInjected.Address(RVA = "0x4751D0", Offset = "0x4741D0", VA = "0x1804751D0")]
	public void Play2D(AudioClip clip, VolumeLevels.SoundType soundType = VolumeLevels.SoundType.SFX, [Optional] Action onComplete, bool loop = false, float volume = 1f, float pitch = 1f, float delay = 0f, [Optional] AudioMixerGroup mixerGroup, [Optional] PooledAudioSource pooledSource)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001208")]
	[Cpp2IlInjected.Address(RVA = "0x4754E0", Offset = "0x4744E0", VA = "0x1804754E0")]
	public PooledAudioSource Play3DAt(AudioClip clip, Transform target, VolumeLevels.SoundType soundType = VolumeLevels.SoundType.SFX, [Optional] Action onComplete, bool loop = false, float volume = 1f, float pitch = 1f, float delay = 0f, float minDistance = 1f, float maxDistance = 500f, float dopplerLevel = 0f, [Optional] AudioMixerGroup mixerGroup, [Optional] PooledAudioSource pooledSource, float spatialBlendOverride = 1f)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001209")]
	[Cpp2IlInjected.Address(RVA = "0x475780", Offset = "0x474780", VA = "0x180475780")]
	public PooledAudioSource Play3DAt(AudioClip clip, Vector3 location, [Optional] Transform target, VolumeLevels.SoundType soundType = VolumeLevels.SoundType.SFX, [Optional] Action onComplete, bool loop = false, float volume = 1f, float pitch = 1f, float delay = 0f, float minDistance = 1f, float maxDistance = 500f, float dopplerLevel = 0f, [Optional] AudioMixerGroup mixerGroup, [Optional] PooledAudioSource pooledSource, float spatialBlendOverride = 1f)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600120A")]
	[Cpp2IlInjected.Address(RVA = "0x475B50", Offset = "0x474B50", VA = "0x180475B50")]
	public void StopClip(AudioClip clip)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600120B")]
	[Cpp2IlInjected.Address(RVA = "0x475E30", Offset = "0x474E30", VA = "0x180475E30")]
	public void SetAudiosourceVolume(VolumeLevels.SoundType soundType, float volume, AudioSource source)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600120C")]
	[Cpp2IlInjected.Address(RVA = "0x475FC0", Offset = "0x474FC0", VA = "0x180475FC0")]
	public AudioSource PlayMusic(AudioClip clip, float fadeInTime, int trackNumber, bool loop = false, float volume = 1f, [Optional] AudioMixerGroup mixerGroup, [Optional] Action OnTrackSwitch, float fadeOutTime = -1f, float minDistance = 10f, float maxDistance = 500f)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600120D")]
	[Cpp2IlInjected.Address(RVA = "0x476090", Offset = "0x475090", VA = "0x180476090")]
	public AudioSource PlayMusic(AudioClip clip, float fadeInTime, int trackNumber, AudioMixerGroup mixerGroup, bool loop = false, float volume = 1f, [Optional] Action OnTrackSwitch, float fadeOutTime = -1f, float minDistance = 10f, float maxDistance = 500f)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600120E")]
	[Cpp2IlInjected.Address(RVA = "0x476160", Offset = "0x475160", VA = "0x180476160")]
	public void StopMusic(int trackNumber, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600120F")]
	[Cpp2IlInjected.Address(RVA = "0x4761B0", Offset = "0x4751B0", VA = "0x1804761B0")]
	public void ChangeMusicVolume(int trackNumber, float volume, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001210")]
	[Cpp2IlInjected.Address(RVA = "0x476210", Offset = "0x475210", VA = "0x180476210")]
	public void PauseMusic(int trackNumber, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001211")]
	[Cpp2IlInjected.Address(RVA = "0x476260", Offset = "0x475260", VA = "0x180476260")]
	public void ResumeMusic(int trackNumber, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001212")]
	[Cpp2IlInjected.Address(RVA = "0x4762B0", Offset = "0x4752B0", VA = "0x1804762B0")]
	public bool IsMusicPlaying(int trackNumber)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001213")]
	[Cpp2IlInjected.Address(RVA = "0x4762F0", Offset = "0x4752F0", VA = "0x1804762F0")]
	public AudioSource GetTrackAudioSource(int trackNumber)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001214")]
	[Cpp2IlInjected.Address(RVA = "0x476350", Offset = "0x475350", VA = "0x180476350")]
	public void MoveMusicTrackToTransform(int trackNumber, Transform t)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001215")]
	[Cpp2IlInjected.Address(RVA = "0x476480", Offset = "0x475480", VA = "0x180476480")]
	public AudioSource PlayAmbience(AudioClip clip, float fadeInTime, int trackNumber, bool loop = false, float volume = 1f, [Optional] AudioMixerGroup mixerGroup, float fadeOutTime = -1f, float minDistance = 10f, float maxDistance = 500f)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001216")]
	[Cpp2IlInjected.Address(RVA = "0x4765C0", Offset = "0x4755C0", VA = "0x1804765C0")]
	public void PlayAmbience(AudioClip clip, float fadeInTime, int trackNumber, AudioMixerGroup mixerGroup, bool loop = false, float volume = 1f, float fadeOutTime = -1f, float minDistance = 10f, float maxDistance = 500f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001217")]
	[Cpp2IlInjected.Address(RVA = "0x4766F0", Offset = "0x4756F0", VA = "0x1804766F0")]
	public void StopAmbience(int trackNumber, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001218")]
	[Cpp2IlInjected.Address(RVA = "0x4767B0", Offset = "0x4757B0", VA = "0x1804767B0")]
	public void ChangeAmbienceVolume(int trackNumber, float volume, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001219")]
	[Cpp2IlInjected.Address(RVA = "0x476890", Offset = "0x475890", VA = "0x180476890")]
	public void PauseAmbience(int trackNumber, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600121A")]
	[Cpp2IlInjected.Address(RVA = "0x476950", Offset = "0x475950", VA = "0x180476950")]
	public void ResumeAmbience(int trackNumber, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600121B")]
	[Cpp2IlInjected.Address(RVA = "0x476A10", Offset = "0x475A10", VA = "0x180476A10")]
	public bool IsAmbiencePlaying(int trackNumber)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600121C")]
	[Cpp2IlInjected.Address(RVA = "0x476AD0", Offset = "0x475AD0", VA = "0x180476AD0")]
	public void MoveAmbienceTrackToTransform(int trackNumber, Transform t)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600121D")]
	[Cpp2IlInjected.Address(RVA = "0x476C70", Offset = "0x475C70", VA = "0x180476C70")]
	public void FadeOutAllAudio(float fadeOutTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600121E")]
	[Cpp2IlInjected.Address(RVA = "0x476CD0", Offset = "0x475CD0", VA = "0x180476CD0")]
	public void FadeInAllAudio(float fadeInTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600121F")]
	[Cpp2IlInjected.Address(RVA = "0x476D30", Offset = "0x475D30", VA = "0x180476D30")]
	public void FadeOutChannels(float fadeOutTime, params VolumeLevels.SoundType[] channels)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001220")]
	[Cpp2IlInjected.Address(RVA = "0x476DE0", Offset = "0x475DE0", VA = "0x180476DE0")]
	public void FadeInChannels(float fadeOutTime, params VolumeLevels.SoundType[] channels)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001221")]
	[Cpp2IlInjected.Address(RVA = "0x476EA0", Offset = "0x475EA0", VA = "0x180476EA0")]
	private bool ValidateMusicTrackNumber(int trackNumber)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001222")]
	[Cpp2IlInjected.Address(RVA = "0x476FB0", Offset = "0x475FB0", VA = "0x180476FB0")]
	private bool ValidateAmbienceTrackNumber(int trackNumber)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001223")]
	[Cpp2IlInjected.Address(RVA = "0x477160", Offset = "0x476160", VA = "0x180477160")]
	public PooledAudioSource GetSource()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001224")]
	[Cpp2IlInjected.Address(RVA = "0x477370", Offset = "0x476370", VA = "0x180477370")]
	private AudioSource PlayOnTrack(AudioClip clip, float fadeInTime, int trackNumber, bool loop = false, float volume = 1f, float minDistance = 10f, float maxDistance = 500f, [Optional] AudioMixerGroup mixerGroup, [Optional] Action OnTrackSwitch, float fadeOutTime = -1f)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001225")]
	[Cpp2IlInjected.Address(RVA = "0x477760", Offset = "0x476760", VA = "0x180477760")]
	private void StopTrack(int trackNumber, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001226")]
	[Cpp2IlInjected.Address(RVA = "0x477AA0", Offset = "0x476AA0", VA = "0x180477AA0")]
	private void ChangeTrackVolume(int trackNumber, float volume, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001227")]
	[Cpp2IlInjected.Address(RVA = "0x477D00", Offset = "0x476D00", VA = "0x180477D00")]
	private bool IsTrackPlaying(int trackNumber)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001228")]
	[Cpp2IlInjected.Address(RVA = "0x477ED0", Offset = "0x476ED0", VA = "0x180477ED0")]
	private void PauseTrack(int trackNumber, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001229")]
	[Cpp2IlInjected.Address(RVA = "0x478260", Offset = "0x477260", VA = "0x180478260")]
	private void ResumeTrack(int trackNumber, float fadeTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600122A")]
	[Cpp2IlInjected.Address(RVA = "0x4785A0", Offset = "0x4775A0", VA = "0x1804785A0")]
	private void ResetSource(PooledAudioSource pSource)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600122B")]
	[Cpp2IlInjected.Address(RVA = "0x4787E0", Offset = "0x4777E0", VA = "0x1804787E0")]
	private void ResetTrack(PooledAudioTrack pTrack)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600122C")]
	[Cpp2IlInjected.Address(RVA = "0x478AC0", Offset = "0x477AC0", VA = "0x180478AC0")]
	public AudioController()
	{
	}
}
