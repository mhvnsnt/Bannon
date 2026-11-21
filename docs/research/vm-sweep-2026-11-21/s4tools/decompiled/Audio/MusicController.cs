using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace Audio;

[Cpp2IlInjected.Token(Token = "0x2000372")]
public class MusicController : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000373")]
	public delegate void OnMusicChange(AudioSource aSideSource, AudioSource bSideSource, AudioSource drumSource);

	[Cpp2IlInjected.Token(Token = "0x2000374")]
	private enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4001424")]
		Menu,
		[Cpp2IlInjected.Token(Token = "0x4001425")]
		InGame,
		[Cpp2IlInjected.Token(Token = "0x4001426")]
		Loading,
		[Cpp2IlInjected.Token(Token = "0x4001427")]
		Paused
	}

	[Cpp2IlInjected.Token(Token = "0x2000375")]
	[CompilerGenerated]
	private sealed class _003CTransitionToPaused_003Ed__16 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001428")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001429")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400142A")]
		private float _003Cvolume_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
		[Cpp2IlInjected.Token(Token = "0x400142B")]
		private float _003Ctime_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x17000180")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001271")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000181")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001273")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600126E")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CTransitionToPaused_003Ed__16(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600126F")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001270")]
		[Cpp2IlInjected.Address(RVA = "0x47DB20", Offset = "0x47CB20", VA = "0x18047DB20", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001272")]
		[Cpp2IlInjected.Address(RVA = "0x47DF40", Offset = "0x47CF40", VA = "0x18047DF40", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000376")]
	[CompilerGenerated]
	private sealed class _003CTransitionToInGame_003Ed__17 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400142C")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400142D")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400142E")]
		private float _003Ctime_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x17000182")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001277")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000183")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001279")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001274")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CTransitionToInGame_003Ed__17(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001275")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001276")]
		[Cpp2IlInjected.Address(RVA = "0x47DF90", Offset = "0x47CF90", VA = "0x18047DF90", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001278")]
		[Cpp2IlInjected.Address(RVA = "0x47E2E0", Offset = "0x47D2E0", VA = "0x18047E2E0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000377")]
	[CompilerGenerated]
	private sealed class _003CTransitionToLoading_003Ed__25 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400142F")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001430")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001431")]
		public MusicController _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000184")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600127D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000185")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600127F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600127A")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CTransitionToLoading_003Ed__25(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600127B")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600127C")]
		[Cpp2IlInjected.Address(RVA = "0x47E330", Offset = "0x47D330", VA = "0x18047E330", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600127E")]
		[Cpp2IlInjected.Address(RVA = "0x47E3D0", Offset = "0x47D3D0", VA = "0x18047E3D0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x400141D")]
	public static AudioSource _aSideSource;

	[Cpp2IlInjected.Token(Token = "0x400141E")]
	public static AudioSource _bSideSource;

	[Cpp2IlInjected.Token(Token = "0x400141F")]
	public static AudioSource _drumsSource;

	[Cpp2IlInjected.Token(Token = "0x4001420")]
	public static SceneAudioConfig _sceneConfig;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001421")]
	private string _currentActiveScene;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001422")]
	private State state;

	[Cpp2IlInjected.Token(Token = "0x1400001F")]
	public static event OnMusicChange OnLevelMusicLoad
	{
		[Cpp2IlInjected.Token(Token = "0x6001257")]
		[Cpp2IlInjected.Address(RVA = "0x47BCD0", Offset = "0x47ACD0", VA = "0x18047BCD0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001258")]
		[Cpp2IlInjected.Address(RVA = "0x47BD80", Offset = "0x47AD80", VA = "0x18047BD80")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001256")]
	[Cpp2IlInjected.Address(RVA = "0x47BC50", Offset = "0x47AC50", VA = "0x18047BC50")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001259")]
	[Cpp2IlInjected.Address(RVA = "0x47BE30", Offset = "0x47AE30", VA = "0x18047BE30")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600125A")]
	[Cpp2IlInjected.Address(RVA = "0x47C0B0", Offset = "0x47B0B0", VA = "0x18047C0B0")]
	private void OnClientStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600125B")]
	[Cpp2IlInjected.Address(RVA = "0x47C210", Offset = "0x47B210", VA = "0x18047C210")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600125C")]
	[Cpp2IlInjected.Address(RVA = "0x47C400", Offset = "0x47B400", VA = "0x18047C400")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600125D")]
	[Cpp2IlInjected.Address(RVA = "0x47C620", Offset = "0x47B620", VA = "0x18047C620")]
	[IteratorStateMachine(typeof(_003CTransitionToPaused_003Ed__16))]
	private IEnumerator TransitionToPaused()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600125E")]
	[Cpp2IlInjected.Address(RVA = "0x47C670", Offset = "0x47B670", VA = "0x18047C670")]
	[IteratorStateMachine(typeof(_003CTransitionToInGame_003Ed__17))]
	private IEnumerator TransitionToInGame()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600125F")]
	[Cpp2IlInjected.Address(RVA = "0x47C6C0", Offset = "0x47B6C0", VA = "0x18047C6C0")]
	private void TransitionToASide()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001260")]
	[Cpp2IlInjected.Address(RVA = "0x47C730", Offset = "0x47B730", VA = "0x18047C730")]
	private void TransitionToBSide()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001261")]
	[Cpp2IlInjected.Address(RVA = "0x47C7A0", Offset = "0x47B7A0", VA = "0x18047C7A0")]
	private void OnNewLevelSelected(NetString message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001262")]
	[Cpp2IlInjected.Address(RVA = "0x47C7C0", Offset = "0x47B7C0", VA = "0x18047C7C0")]
	private void OnNewLevelSelected(string sceneName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001263")]
	[Cpp2IlInjected.Address(RVA = "0x47C9F0", Offset = "0x47B9F0", VA = "0x18047C9F0")]
	private void OnAudioDataChanged()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001264")]
	[Cpp2IlInjected.Address(RVA = "0x47CA00", Offset = "0x47BA00", VA = "0x18047CA00")]
	private void HandleNewLevelLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001265")]
	[Cpp2IlInjected.Address(RVA = "0x47CCE0", Offset = "0x47BCE0", VA = "0x18047CCE0")]
	private void LoadNewTracks(SceneAudioConfig audioConfig)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001266")]
	[Cpp2IlInjected.Address(RVA = "0x47D4C0", Offset = "0x47C4C0", VA = "0x18047D4C0")]
	[IteratorStateMachine(typeof(_003CTransitionToLoading_003Ed__25))]
	private IEnumerator TransitionToLoading()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001267")]
	[Cpp2IlInjected.Address(RVA = "0x47D510", Offset = "0x47C510", VA = "0x18047D510")]
	private void OnLoadingScreenDismissed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001268")]
	[Cpp2IlInjected.Address(RVA = "0x47D820", Offset = "0x47C820", VA = "0x18047D820")]
	private void HandleSceneTransition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001269")]
	[Cpp2IlInjected.Address(RVA = "0x47D980", Offset = "0x47C980", VA = "0x18047D980")]
	public MusicController()
	{
	}
}
