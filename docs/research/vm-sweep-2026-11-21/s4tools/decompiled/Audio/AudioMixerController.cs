using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Audio;

namespace Audio;

[Cpp2IlInjected.Token(Token = "0x200036B")]
public class AudioMixerController : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200036C")]
	public enum MixerTypes
	{
		[Cpp2IlInjected.Token(Token = "0x40013F7")]
		Game,
		[Cpp2IlInjected.Token(Token = "0x40013F8")]
		Jukebox
	}

	[Cpp2IlInjected.Token(Token = "0x200036D")]
	public enum MixerGroup
	{
		[Cpp2IlInjected.Token(Token = "0x40013FA")]
		None,
		[Cpp2IlInjected.Token(Token = "0x40013FB")]
		ASide,
		[Cpp2IlInjected.Token(Token = "0x40013FC")]
		BSide,
		[Cpp2IlInjected.Token(Token = "0x40013FD")]
		Drums,
		[Cpp2IlInjected.Token(Token = "0x40013FE")]
		Warp,
		[Cpp2IlInjected.Token(Token = "0x40013FF")]
		Pause,
		[Cpp2IlInjected.Token(Token = "0x4001400")]
		Ambience,
		[Cpp2IlInjected.Token(Token = "0x4001401")]
		Voices,
		[Cpp2IlInjected.Token(Token = "0x4001402")]
		Interface,
		[Cpp2IlInjected.Token(Token = "0x4001403")]
		SFX
	}

	[Cpp2IlInjected.Token(Token = "0x200036E")]
	public enum MixerSnapshot
	{
		[Cpp2IlInjected.Token(Token = "0x4001405")]
		None,
		[Cpp2IlInjected.Token(Token = "0x4001406")]
		ASide,
		[Cpp2IlInjected.Token(Token = "0x4001407")]
		BSide,
		[Cpp2IlInjected.Token(Token = "0x4001408")]
		Drums
	}

	[Cpp2IlInjected.Token(Token = "0x200036F")]
	private struct MixerData
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001409")]
		public Dictionary<int, AudioMixerGroup> audioMixerGroups;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x400140A")]
		public Dictionary<int, AudioMixerSnapshot> audioMixerSnapshots;
	}

	[Cpp2IlInjected.Token(Token = "0x40013F3")]
	private static Dictionary<int, MixerData> audioMixerTypeData;

	[Cpp2IlInjected.Token(Token = "0x40013F4")]
	private static MixerSnapshot _activeSnapshot;

	[Cpp2IlInjected.Token(Token = "0x40013F5")]
	private static AudioMixerController _instance;

	[Cpp2IlInjected.Token(Token = "0x1700017C")]
	public static MixerSnapshot ActiveSnapshot
	{
		[Cpp2IlInjected.Token(Token = "0x6001236")]
		[Cpp2IlInjected.Address(RVA = "0x479020", Offset = "0x478020", VA = "0x180479020")]
		get
		{
			return default(MixerSnapshot);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700017D")]
	public static AudioMixerController Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6001237")]
		[Cpp2IlInjected.Address(RVA = "0x479070", Offset = "0x478070", VA = "0x180479070")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001238")]
	[Cpp2IlInjected.Address(RVA = "0x4791F0", Offset = "0x4781F0", VA = "0x1804791F0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001239")]
	[Cpp2IlInjected.Address(RVA = "0x4794A0", Offset = "0x4784A0", VA = "0x1804794A0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600123A")]
	[Cpp2IlInjected.Address(RVA = "0x479750", Offset = "0x478750", VA = "0x180479750")]
	public void OnAudioChanged()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600123B")]
	[Cpp2IlInjected.Address(RVA = "0x479830", Offset = "0x478830", VA = "0x180479830")]
	public void LoadAudioMixerGroups()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600123C")]
	[Cpp2IlInjected.Address(RVA = "0x479BD0", Offset = "0x478BD0", VA = "0x180479BD0")]
	private void LoadGroupsForMixer(AudioMixer mixer, MixerData data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600123D")]
	[Cpp2IlInjected.Address(RVA = "0x479F70", Offset = "0x478F70", VA = "0x180479F70")]
	public AudioMixerGroup GetMixerGroup(MixerGroup group, MixerTypes type = MixerTypes.Game)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600123E")]
	[Cpp2IlInjected.Address(RVA = "0x47A110", Offset = "0x479110", VA = "0x18047A110")]
	private void LoadMixerSnapshots()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600123F")]
	[Cpp2IlInjected.Address(RVA = "0x47A4A0", Offset = "0x4794A0", VA = "0x18047A4A0")]
	private void LoadSnapshotsForMixer(AudioMixer mixer, MixerData data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001240")]
	[Cpp2IlInjected.Address(RVA = "0x47A850", Offset = "0x479850", VA = "0x18047A850")]
	public void TransitionToSnapshot(MixerSnapshot snapshot, float transitionTime = 1f, MixerTypes type = MixerTypes.Game)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001241")]
	[Cpp2IlInjected.Address(RVA = "0x47AAC0", Offset = "0x479AC0", VA = "0x18047AAC0")]
	private void UnloadAllMixerData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001242")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public AudioMixerController()
	{
	}
}
