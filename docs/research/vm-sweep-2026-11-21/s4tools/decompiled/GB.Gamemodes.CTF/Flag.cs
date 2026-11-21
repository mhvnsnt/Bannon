using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Game;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Gamemodes.CTF;

[Cpp2IlInjected.Token(Token = "0x20005D2")]
public class Flag : NetworkBehaviour, IKillTriggered
{
	[Cpp2IlInjected.Token(Token = "0x20005D3")]
	[CompilerGenerated]
	private sealed class _003CDestroySelf_003Ed__15 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001E2E")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001E2F")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001E30")]
		public Flag _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001E31")]
		private float _003Ctimer_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x17000337")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002293")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000338")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002295")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002290")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDestroySelf_003Ed__15(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002291")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002292")]
		[Cpp2IlInjected.Address(RVA = "0x5B2C00", Offset = "0x5B1C00", VA = "0x1805B2C00", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002294")]
		[Cpp2IlInjected.Address(RVA = "0x5B2D90", Offset = "0x5B1D90", VA = "0x1805B2D90", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001E28")]
	[HideInInspector]
	public bool Captured;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001E29")]
	public Action<Flag> OnKilled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001E2A")]
	[SyncVar(hook = "GangIDChanged")]
	private int _gangID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001E2B")]
	[SerializeField]
	private Renderer _targetRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001E2C")]
	[SerializeField]
	private int _materialIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001E2D")]
	private Material _targetMaterial;

	[Cpp2IlInjected.Token(Token = "0x17000334")]
	public int GangID
	{
		[Cpp2IlInjected.Token(Token = "0x6002281")]
		[Cpp2IlInjected.Address(RVA = "0x4BC950", Offset = "0x4BB950", VA = "0x1804BC950")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002282")]
		[Cpp2IlInjected.Address(RVA = "0x5B22F0", Offset = "0x5B12F0", VA = "0x1805B22F0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000335")]
	private Material TargetMaterial
	{
		[Cpp2IlInjected.Token(Token = "0x6002284")]
		[Cpp2IlInjected.Address(RVA = "0x5B24B0", Offset = "0x5B14B0", VA = "0x1805B24B0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000336")]
	public int Network_gangID
	{
		[Cpp2IlInjected.Token(Token = "0x600228B")]
		[Cpp2IlInjected.Address(RVA = "0x4BC950", Offset = "0x4BB950", VA = "0x1804BC950")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600228C")]
		[Cpp2IlInjected.Address(RVA = "0x5B2A00", Offset = "0x5B1A00", VA = "0x1805B2A00")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002283")]
	[Cpp2IlInjected.Address(RVA = "0x5B2300", Offset = "0x5B1300", VA = "0x1805B2300")]
	public void GangIDChanged(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002285")]
	[Cpp2IlInjected.Address(RVA = "0x485750", Offset = "0x484750", VA = "0x180485750")]
	public void Capture()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002286")]
	[Cpp2IlInjected.Address(RVA = "0x5B26E0", Offset = "0x5B16E0", VA = "0x1805B26E0")]
	private void UpdateColour()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002287")]
	[Cpp2IlInjected.Address(RVA = "0x5B27C0", Offset = "0x5B17C0", VA = "0x1805B27C0", Slot = "22")]
	public void Kill(KillVolumeEvent trigger)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002288")]
	[Cpp2IlInjected.Address(RVA = "0x5B2930", Offset = "0x5B1930", VA = "0x1805B2930")]
	[IteratorStateMachine(typeof(_003CDestroySelf_003Ed__15))]
	private IEnumerator DestroySelf()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002289")]
	[Cpp2IlInjected.Address(RVA = "0x5B2980", Offset = "0x5B1980", VA = "0x1805B2980")]
	public Flag()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600228A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600228D")]
	[Cpp2IlInjected.Address(RVA = "0x5B2B00", Offset = "0x5B1B00", VA = "0x1805B2B00", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600228E")]
	[Cpp2IlInjected.Address(RVA = "0x5B2B90", Offset = "0x5B1B90", VA = "0x1805B2B90", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600228F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
