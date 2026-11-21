using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Data.Audio;

[Cpp2IlInjected.Token(Token = "0x20006C4")]
public static class AudioLoader
{
	[Cpp2IlInjected.Token(Token = "0x4002278")]
	private static AudioDatabase _cachedAudioDatabaseBase;

	[Cpp2IlInjected.Token(Token = "0x4002279")]
	private static AsyncOperationHandle<AudioDatabase> _loader;

	[Cpp2IlInjected.Token(Token = "0x400227A")]
	private static AsyncOperationHandle<AudioDatabase> _lastLoader;

	[Cpp2IlInjected.Token(Token = "0x14000078")]
	public static event Action OnAudioLoaded
	{
		[Cpp2IlInjected.Token(Token = "0x60028AD")]
		[Cpp2IlInjected.Address(RVA = "0x61B270", Offset = "0x61A270", VA = "0x18061B270")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60028AE")]
		[Cpp2IlInjected.Address(RVA = "0x61B320", Offset = "0x61A320", VA = "0x18061B320")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60028AF")]
	[Cpp2IlInjected.Address(RVA = "0x61B3D0", Offset = "0x61A3D0", VA = "0x18061B3D0")]
	public static void Initialise()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028B0")]
	[Cpp2IlInjected.Address(RVA = "0x61B5F0", Offset = "0x61A5F0", VA = "0x18061B5F0")]
	private static void OnDatabaseLoaded(AsyncOperationHandle<AudioDatabase> obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028B1")]
	[Cpp2IlInjected.Address(RVA = "0x61B7C0", Offset = "0x61A7C0", VA = "0x18061B7C0")]
	public static AudioDatabaseItem LoadAudio(string key)
	{
		return null;
	}
}
