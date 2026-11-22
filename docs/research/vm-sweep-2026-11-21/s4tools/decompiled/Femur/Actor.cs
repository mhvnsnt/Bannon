using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Costumes;
using Cpp2IlInjected;
using GB.NetworkedInput;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.InputSystem.Users;
using UnityEngine.Networking;
using UnityEngine.SceneManagement;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x2000329")]
[NetworkSettings(channel = 0, sendInterval = 0f)]
public class Actor : NetworkBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200032A")]
	public static class PushVolumeCacher
	{
		[Cpp2IlInjected.Token(Token = "0x400119A")]
		private static List<PushVolume> _volumeCache;

		[Cpp2IlInjected.Token(Token = "0x17000160")]
		public static List<PushVolume> Volumes
		{
			[Cpp2IlInjected.Token(Token = "0x6001082")]
			[Cpp2IlInjected.Address(RVA = "0x425FF0", Offset = "0x424FF0", VA = "0x180425FF0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001083")]
		[Cpp2IlInjected.Address(RVA = "0x426040", Offset = "0x425040", VA = "0x180426040")]
		public static void RegisterPushVolume(PushVolume volume)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001084")]
		[Cpp2IlInjected.Address(RVA = "0x426100", Offset = "0x425100", VA = "0x180426100")]
		public static void DeregisterPushVolume(PushVolume volume)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200032B")]
	public enum DeathType
	{
		[Cpp2IlInjected.Token(Token = "0x400119C")]
		Default,
		[Cpp2IlInjected.Token(Token = "0x400119D")]
		Falling
	}

	[Cpp2IlInjected.Token(Token = "0x200032C")]
	public enum Voice
	{
		[Cpp2IlInjected.Token(Token = "0x400119F")]
		TUM,
		[Cpp2IlInjected.Token(Token = "0x40011A0")]
		DOF,
		[Cpp2IlInjected.Token(Token = "0x40011A1")]
		GOO,
		[Cpp2IlInjected.Token(Token = "0x40011A2")]
		BOO,
		[Cpp2IlInjected.Token(Token = "0x40011A3")]
		DEE,
		[Cpp2IlInjected.Token(Token = "0x40011A4")]
		OOK,
		[Cpp2IlInjected.Token(Token = "0x40011A5")]
		OLO,
		[Cpp2IlInjected.Token(Token = "0x40011A6")]
		YEE,
		[Cpp2IlInjected.Token(Token = "0x40011A7")]
		HUG,
		[Cpp2IlInjected.Token(Token = "0x40011A8")]
		UYU,
		[Cpp2IlInjected.Token(Token = "0x40011A9")]
		WUB,
		[Cpp2IlInjected.Token(Token = "0x40011AA")]
		YUP,
		[Cpp2IlInjected.Token(Token = "0x40011AB")]
		NPC_01,
		[Cpp2IlInjected.Token(Token = "0x40011AC")]
		NPC_02,
		[Cpp2IlInjected.Token(Token = "0x40011AD")]
		NPC_03,
		[Cpp2IlInjected.Token(Token = "0x40011AE")]
		NPC_04
	}

	[Cpp2IlInjected.Token(Token = "0x200032D")]
	public enum ControlledTypes
	{
		[Cpp2IlInjected.Token(Token = "0x40011B0")]
		Animation,
		[Cpp2IlInjected.Token(Token = "0x40011B1")]
		AI,
		[Cpp2IlInjected.Token(Token = "0x40011B2")]
		Human
	}

	[Cpp2IlInjected.Token(Token = "0x200032E")]
	public enum ActorState
	{
		[Cpp2IlInjected.Token(Token = "0x40011B4")]
		Dead = 1,
		[Cpp2IlInjected.Token(Token = "0x40011B5")]
		Unconscious = 2,
		[Cpp2IlInjected.Token(Token = "0x40011B6")]
		Stand = 4,
		[Cpp2IlInjected.Token(Token = "0x40011B7")]
		Run = 8,
		[Cpp2IlInjected.Token(Token = "0x40011B8")]
		Jump = 0x10,
		[Cpp2IlInjected.Token(Token = "0x40011B9")]
		Fall = 0x20,
		[Cpp2IlInjected.Token(Token = "0x40011BA")]
		Climb = 0x40,
		[Cpp2IlInjected.Token(Token = "0x40011BB")]
		Swim = 0x80,
		[Cpp2IlInjected.Token(Token = "0x40011BC")]
		Drive = 0x100,
		[Cpp2IlInjected.Token(Token = "0x40011BD")]
		Idle = 0x200
	}

	[Cpp2IlInjected.Token(Token = "0x200032F")]
	public delegate void ActorStateHandler(Actor actor, int connectionID, ActorState state);

	[Cpp2IlInjected.Token(Token = "0x2000330")]
	public delegate void GangIDChanged(int newID);

	[Cpp2IlInjected.Token(Token = "0x2000331")]
	public delegate void ActorSetup(Actor actor);

	[Cpp2IlInjected.Token(Token = "0x2000332")]
	public delegate void SetPrimaryColor(Color value);

	[Cpp2IlInjected.Token(Token = "0x2000333")]
	[CompilerGenerated]
	private sealed class _003CDressBeast_003Ed__150 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40011BE")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40011BF")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40011C0")]
		public Actor _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40011C1")]
		private NetBeast _003Cbeast_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x17000161")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001099")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000162")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600109B")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001096")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDressBeast_003Ed__150(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001097")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001098")]
		[Cpp2IlInjected.Address(RVA = "0x426750", Offset = "0x425750", VA = "0x180426750", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600109A")]
		[Cpp2IlInjected.Address(RVA = "0x426E70", Offset = "0x425E70", VA = "0x180426E70", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000334")]
	[CompilerGenerated]
	private sealed class _003CFallbackDress_003Ed__151 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40011C2")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40011C3")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40011C4")]
		public Actor _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000163")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600109F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000164")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60010A1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600109C")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CFallbackDress_003Ed__151(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600109D")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600109E")]
		[Cpp2IlInjected.Address(RVA = "0x426EC0", Offset = "0x425EC0", VA = "0x180426EC0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60010A0")]
		[Cpp2IlInjected.Address(RVA = "0x4270B0", Offset = "0x4260B0", VA = "0x1804270B0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000335")]
	[CompilerGenerated]
	private sealed class _003CStart_003Ed__152 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40011C5")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40011C6")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40011C7")]
		public Actor _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x17000165")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60010A5")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000166")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60010A7")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60010A2")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CStart_003Ed__152(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60010A3")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60010A4")]
		[Cpp2IlInjected.Address(RVA = "0x427100", Offset = "0x426100", VA = "0x180427100", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60010A6")]
		[Cpp2IlInjected.Address(RVA = "0x427640", Offset = "0x426640", VA = "0x180427640", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000336")]
	[CompilerGenerated]
	private sealed class _003CUpdateNetBeatInternal_003Ed__157 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40011C8")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40011C9")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40011CA")]
		public Actor _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40011CB")]
		public NetBeast beast;

		[Cpp2IlInjected.Token(Token = "0x17000167")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60010AB")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000168")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60010AD")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60010A8")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CUpdateNetBeatInternal_003Ed__157(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60010A9")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60010AA")]
		[Cpp2IlInjected.Address(RVA = "0x427690", Offset = "0x426690", VA = "0x180427690", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60010AC")]
		[Cpp2IlInjected.Address(RVA = "0x427A30", Offset = "0x426A30", VA = "0x180427A30", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000337")]
	[CompilerGenerated]
	private sealed class _003CUpdateCostume_003Ed__159 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40011CC")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40011CD")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40011CE")]
		public Actor _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40011CF")]
		public NetBeast beast;

		[Cpp2IlInjected.Token(Token = "0x17000169")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60010B1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700016A")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60010B3")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60010AE")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CUpdateCostume_003Ed__159(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60010AF")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60010B0")]
		[Cpp2IlInjected.Address(RVA = "0x427A80", Offset = "0x426A80", VA = "0x180427A80", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60010B2")]
		[Cpp2IlInjected.Address(RVA = "0x427C80", Offset = "0x426C80", VA = "0x180427C80", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x400115C")]
	private const float TARGET_UPDATE_FREQ = 0.5f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400115D")]
	public bool isTrackedByCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x400115E")]
	private bool hasTriggeredBudBud;

	[Cpp2IlInjected.FieldOffset(Offset = "0x32")]
	[Cpp2IlInjected.Token(Token = "0x400115F")]
	[SerializeField]
	public bool _overrideNetworkAuthority;

	[Cpp2IlInjected.FieldOffset(Offset = "0x33")]
	[Cpp2IlInjected.Token(Token = "0x4001160")]
	[SerializeField]
	private bool _overrideDummyActor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001161")]
	[SerializeField]
	private int _playerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001162")]
	[SerializeField]
	[SyncVar(hook = "OnGangIDChanged")]
	private int _gangID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001163")]
	[SerializeField]
	private CostumeSaveEntryStruct _fallbackCostume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001164")]
	[SyncVar]
	private bool _aiMember;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4001165")]
	[SyncVar(hook = "ControllerIDChanged")]
	private int _controllerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001166")]
	[SerializeField]
	private Color _primaryColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001167")]
	[SerializeField]
	private Color _costumeColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001168")]
	[Tooltip("This color feild will only work during runtime.")]
	[SerializeField]
	private Color _userSelectableColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001169")]
	private ControlledTypes _controlledBy;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x400116A")]
	public InputUser InputPlayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x400116B")]
	public Voice voice;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC4")]
	[Cpp2IlInjected.Token(Token = "0x400116C")]
	[HideInInspector]
	public bool RandomVoice;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x400116D")]
	public GameObject TrackerObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x400116E")]
	public GameObject TrackingCanvas;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x400116F")]
	private ActorCostume _CostumeCompRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4001170")]
	public float groundSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x4001171")]
	public float liftStrength;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4001172")]
	public float applyedForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0xEC")]
	[Cpp2IlInjected.Token(Token = "0x4001173")]
	public float inputSpamForceModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4001174")]
	public bool initialized;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF1")]
	[Cpp2IlInjected.Token(Token = "0x4001175")]
	public bool showForces;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF4")]
	[Cpp2IlInjected.Token(Token = "0x4001176")]
	public DeathType deathType;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4001177")]
	public VoicePack[] voicePack;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x400117C")]
	private List<Collider> _costumeColliderCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x400117D")]
	private bool _bodySetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x400117F")]
	private float lastActorStateChange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x11C")]
	[Cpp2IlInjected.Token(Token = "0x4001180")]
	[SyncVar(hook = "OnClientStateChange")]
	private ActorState _actorState;

	[Cpp2IlInjected.Token(Token = "0x4001182")]
	private static List<Actor> _LocalActors;

	[Cpp2IlInjected.Token(Token = "0x4001183")]
	private static List<Actor> _RemoteActors;

	[Cpp2IlInjected.Token(Token = "0x4001184")]
	private static List<Actor> _ActorCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x4001185")]
	public float _punchDamageModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x124")]
	[Cpp2IlInjected.Token(Token = "0x4001186")]
	public float _punchForceModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x4001187")]
	public ControlHandeler controlHandeler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x4001188")]
	[HideInInspector]
	public TargetingHandeler targetingHandeler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x4001189")]
	[HideInInspector]
	public BodyHandeler bodyHandeler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x400118A")]
	[HideInInspector]
	public MovementHandeler movementHandeler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x400118B")]
	[HideInInspector]
	public StatusHandeler statusHandeler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x400118C")]
	[HideInInspector]
	public EffectsHandeler effectsHandeler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x400118D")]
	[HideInInspector]
	public GameModeHandeler gameModeHandeler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x400118E")]
	[HideInInspector]
	public InputState inputHandler;

	[Cpp2IlInjected.Token(Token = "0x400118F")]
	private const string NAMEBAR_PATH = "NameBar";

	[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
	[Cpp2IlInjected.Token(Token = "0x4001190")]
	private NameBarHandler _nameBarHandler;

	[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
	[Cpp2IlInjected.Token(Token = "0x4001191")]
	private bool _setupActorComplete;

	[Cpp2IlInjected.FieldOffset(Offset = "0x178")]
	[Cpp2IlInjected.Token(Token = "0x4001192")]
	private Coroutine _coroutineUpdateNetBeast;

	[Cpp2IlInjected.FieldOffset(Offset = "0x180")]
	[Cpp2IlInjected.Token(Token = "0x4001193")]
	public AIProfile _aiProfile;

	[Cpp2IlInjected.FieldOffset(Offset = "0x188")]
	[Cpp2IlInjected.Token(Token = "0x4001194")]
	public bool initializeOnStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x189")]
	[Cpp2IlInjected.Token(Token = "0x4001195")]
	public bool IgnoreNetworkSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A0")]
	[Cpp2IlInjected.Token(Token = "0x4001198")]
	private float timeSinceTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A4")]
	[Cpp2IlInjected.Token(Token = "0x4001199")]
	public ActorState lastActorState;

	[Cpp2IlInjected.Token(Token = "0x1700014B")]
	public bool IsAI
	{
		[Cpp2IlInjected.Token(Token = "0x6001019")]
		[Cpp2IlInjected.Address(RVA = "0x41D630", Offset = "0x41C630", VA = "0x18041D630")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001018")]
		[Cpp2IlInjected.Address(RVA = "0x41D5D0", Offset = "0x41C5D0", VA = "0x18041D5D0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700014C")]
	public bool IsLocal
	{
		[Cpp2IlInjected.Token(Token = "0x600101A")]
		[Cpp2IlInjected.Address(RVA = "0x41D640", Offset = "0x41C640", VA = "0x18041D640")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700014D")]
	public ActorCostume CostumeCompRef
	{
		[Cpp2IlInjected.Token(Token = "0x600101B")]
		[Cpp2IlInjected.Address(RVA = "0x41D680", Offset = "0x41C680", VA = "0x18041D680")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700014E")]
	public bool DrawBeast
	{
		[Cpp2IlInjected.Token(Token = "0x600101C")]
		[Cpp2IlInjected.Address(RVA = "0x41D7A0", Offset = "0x41C7A0", VA = "0x18041D7A0")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x600101D")]
		[Cpp2IlInjected.Address(RVA = "0x41D7D0", Offset = "0x41C7D0", VA = "0x18041D7D0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700014F")]
	public ActorState actorState
	{
		[Cpp2IlInjected.Token(Token = "0x600102A")]
		[Cpp2IlInjected.Address(RVA = "0x41E460", Offset = "0x41D460", VA = "0x18041E460")]
		get
		{
			return default(ActorState);
		}
		[Cpp2IlInjected.Token(Token = "0x600102B")]
		[Cpp2IlInjected.Address(RVA = "0x41E470", Offset = "0x41D470", VA = "0x18041E470")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000150")]
	public static List<Actor> LocalPlayers
	{
		[Cpp2IlInjected.Token(Token = "0x600102E")]
		[Cpp2IlInjected.Address(RVA = "0x41E7E0", Offset = "0x41D7E0", VA = "0x18041E7E0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000151")]
	public static List<Actor> RemoteActors
	{
		[Cpp2IlInjected.Token(Token = "0x600102F")]
		[Cpp2IlInjected.Address(RVA = "0x41E830", Offset = "0x41D830", VA = "0x18041E830")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000152")]
	public static List<Actor> CachedActors
	{
		[Cpp2IlInjected.Token(Token = "0x6001030")]
		[Cpp2IlInjected.Address(RVA = "0x41E880", Offset = "0x41D880", VA = "0x18041E880")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000153")]
	public NameBarHandler NameBar
	{
		[Cpp2IlInjected.Token(Token = "0x6001031")]
		[Cpp2IlInjected.Address(RVA = "0x41E8D0", Offset = "0x41D8D0", VA = "0x18041E8D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000154")]
	public int playerID
	{
		[Cpp2IlInjected.Token(Token = "0x6001033")]
		[Cpp2IlInjected.Address(RVA = "0x41EC50", Offset = "0x41DC50", VA = "0x18041EC50")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001034")]
		[Cpp2IlInjected.Address(RVA = "0x41EC60", Offset = "0x41DC60", VA = "0x18041EC60")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000155")]
	public int gangID
	{
		[Cpp2IlInjected.Token(Token = "0x6001035")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001036")]
		[Cpp2IlInjected.Address(RVA = "0x41EC70", Offset = "0x41DC70", VA = "0x18041EC70")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000156")]
	public int controllerID
	{
		[Cpp2IlInjected.Token(Token = "0x6001037")]
		[Cpp2IlInjected.Address(RVA = "0x41ED60", Offset = "0x41DD60", VA = "0x18041ED60")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001038")]
		[Cpp2IlInjected.Address(RVA = "0x41ED70", Offset = "0x41DD70", VA = "0x18041ED70")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000157")]
	public ControlledTypes ControlledBy
	{
		[Cpp2IlInjected.Token(Token = "0x600103B")]
		[Cpp2IlInjected.Address(RVA = "0x41F110", Offset = "0x41E110", VA = "0x18041F110")]
		get
		{
			return default(ControlledTypes);
		}
		[Cpp2IlInjected.Token(Token = "0x600103C")]
		[Cpp2IlInjected.Address(RVA = "0x41F120", Offset = "0x41E120", VA = "0x18041F120")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000158")]
	public Color primaryColor
	{
		[Cpp2IlInjected.Token(Token = "0x600103D")]
		[Cpp2IlInjected.Address(RVA = "0x41F190", Offset = "0x41E190", VA = "0x18041F190")]
		get
		{
			return default(Color);
		}
		[Cpp2IlInjected.Token(Token = "0x600103E")]
		[Cpp2IlInjected.Address(RVA = "0x41F1A0", Offset = "0x41E1A0", VA = "0x18041F1A0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000159")]
	public Color CostumeColor
	{
		[Cpp2IlInjected.Token(Token = "0x6001040")]
		[Cpp2IlInjected.Address(RVA = "0x41F510", Offset = "0x41E510", VA = "0x18041F510")]
		get
		{
			return default(Color);
		}
		[Cpp2IlInjected.Token(Token = "0x6001041")]
		[Cpp2IlInjected.Address(RVA = "0x41F520", Offset = "0x41E520", VA = "0x18041F520")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700015A")]
	public Color UserSelectableColor
	{
		[Cpp2IlInjected.Token(Token = "0x6001043")]
		[Cpp2IlInjected.Address(RVA = "0x41F5A0", Offset = "0x41E5A0", VA = "0x18041F5A0")]
		get
		{
			return default(Color);
		}
		[Cpp2IlInjected.Token(Token = "0x6001044")]
		[Cpp2IlInjected.Address(RVA = "0x41F5B0", Offset = "0x41E5B0", VA = "0x18041F5B0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700015B")]
	public CostumeSaveEntry Costume
	{
		[Cpp2IlInjected.Token(Token = "0x6001045")]
		[Cpp2IlInjected.Address(RVA = "0x41F660", Offset = "0x41E660", VA = "0x18041F660")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700015C")]
	public int Network_gangID
	{
		[Cpp2IlInjected.Token(Token = "0x6001076")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001077")]
		[Cpp2IlInjected.Address(RVA = "0x41EC70", Offset = "0x41DC70", VA = "0x18041EC70")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700015D")]
	public bool Network_aiMember
	{
		[Cpp2IlInjected.Token(Token = "0x6001078")]
		[Cpp2IlInjected.Address(RVA = "0x41D630", Offset = "0x41C630", VA = "0x18041D630")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001079")]
		[Cpp2IlInjected.Address(RVA = "0x41D5D0", Offset = "0x41C5D0", VA = "0x18041D5D0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700015E")]
	public int Network_controllerID
	{
		[Cpp2IlInjected.Token(Token = "0x600107A")]
		[Cpp2IlInjected.Address(RVA = "0x41ED60", Offset = "0x41DD60", VA = "0x18041ED60")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600107B")]
		[Cpp2IlInjected.Address(RVA = "0x425AE0", Offset = "0x424AE0", VA = "0x180425AE0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700015F")]
	public ActorState Network_actorState
	{
		[Cpp2IlInjected.Token(Token = "0x600107C")]
		[Cpp2IlInjected.Address(RVA = "0x41E460", Offset = "0x41D460", VA = "0x18041E460")]
		get
		{
			return default(ActorState);
		}
		[Cpp2IlInjected.Token(Token = "0x600107D")]
		[Cpp2IlInjected.Address(RVA = "0x425BD0", Offset = "0x424BD0", VA = "0x180425BD0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000016")]
	public static event ActorStateHandler OnActorStateChangedServer
	{
		[Cpp2IlInjected.Token(Token = "0x600101E")]
		[Cpp2IlInjected.Address(RVA = "0x41D810", Offset = "0x41C810", VA = "0x18041D810")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600101F")]
		[Cpp2IlInjected.Address(RVA = "0x41D900", Offset = "0x41C900", VA = "0x18041D900")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000017")]
	public static event ActorStateHandler OnActorStateChangedClient
	{
		[Cpp2IlInjected.Token(Token = "0x6001020")]
		[Cpp2IlInjected.Address(RVA = "0x41D9F0", Offset = "0x41C9F0", VA = "0x18041D9F0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001021")]
		[Cpp2IlInjected.Address(RVA = "0x41DAE0", Offset = "0x41CAE0", VA = "0x18041DAE0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000018")]
	public static event Action<Actor> OnActorSetup
	{
		[Cpp2IlInjected.Token(Token = "0x6001022")]
		[Cpp2IlInjected.Address(RVA = "0x41DBD0", Offset = "0x41CBD0", VA = "0x18041DBD0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001023")]
		[Cpp2IlInjected.Address(RVA = "0x41DD30", Offset = "0x41CD30", VA = "0x18041DD30")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000019")]
	public static event Action<Actor> OnActorDestroyed
	{
		[Cpp2IlInjected.Token(Token = "0x6001024")]
		[Cpp2IlInjected.Address(RVA = "0x41DE90", Offset = "0x41CE90", VA = "0x18041DE90")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001025")]
		[Cpp2IlInjected.Address(RVA = "0x41DFF0", Offset = "0x41CFF0", VA = "0x18041DFF0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400001A")]
	public event GangIDChanged OnGangIDUpdated
	{
		[Cpp2IlInjected.Token(Token = "0x6001027")]
		[Cpp2IlInjected.Address(RVA = "0x41E2B0", Offset = "0x41D2B0", VA = "0x18041E2B0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001028")]
		[Cpp2IlInjected.Address(RVA = "0x41E350", Offset = "0x41D350", VA = "0x18041E350")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400001B")]
	public static event ActorSetup OnNewActorSetup
	{
		[Cpp2IlInjected.Token(Token = "0x600102C")]
		[Cpp2IlInjected.Address(RVA = "0x41E600", Offset = "0x41D600", VA = "0x18041E600")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600102D")]
		[Cpp2IlInjected.Address(RVA = "0x41E6F0", Offset = "0x41D6F0", VA = "0x18041E6F0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400001C")]
	public event SetPrimaryColor OnPrimaryColorSet
	{
		[Cpp2IlInjected.Token(Token = "0x6001046")]
		[Cpp2IlInjected.Address(RVA = "0x41F880", Offset = "0x41E880", VA = "0x18041F880")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001047")]
		[Cpp2IlInjected.Address(RVA = "0x41F920", Offset = "0x41E920", VA = "0x18041F920")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400001D")]
	public event SetPrimaryColor OnCostumeColorChanged
	{
		[Cpp2IlInjected.Token(Token = "0x6001048")]
		[Cpp2IlInjected.Address(RVA = "0x41F9C0", Offset = "0x41E9C0", VA = "0x18041F9C0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001049")]
		[Cpp2IlInjected.Address(RVA = "0x41FA60", Offset = "0x41EA60", VA = "0x18041FA60")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001015")]
	[Cpp2IlInjected.Address(RVA = "0x41D1E0", Offset = "0x41C1E0", VA = "0x18041D1E0")]
	public static Voice GetRandomVoice(bool player = true, bool ai = false)
	{
		return default(Voice);
	}

	[Cpp2IlInjected.Token(Token = "0x6001016")]
	[Cpp2IlInjected.Address(RVA = "0x41D2A0", Offset = "0x41C2A0", VA = "0x18041D2A0")]
	public static Voice GetVoiceFromString(string value)
	{
		return default(Voice);
	}

	[Cpp2IlInjected.Token(Token = "0x6001017")]
	[Cpp2IlInjected.Address(RVA = "0x41D480", Offset = "0x41C480", VA = "0x18041D480")]
	public static string GetVoiceString(Voice value)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001026")]
	[Cpp2IlInjected.Address(RVA = "0x41E150", Offset = "0x41D150", VA = "0x18041E150")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001029")]
	[Cpp2IlInjected.Address(RVA = "0x41E3F0", Offset = "0x41D3F0", VA = "0x18041E3F0")]
	public static void FlushEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001032")]
	[Cpp2IlInjected.Address(RVA = "0x41EB60", Offset = "0x41DB60", VA = "0x18041EB60")]
	public void OnClientStateChange(ActorState value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001039")]
	[Cpp2IlInjected.Address(RVA = "0x41EDA0", Offset = "0x41DDA0", VA = "0x18041EDA0")]
	public void ControllerIDChanged(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600103A")]
	[Cpp2IlInjected.Address(RVA = "0x41F050", Offset = "0x41E050", VA = "0x18041F050")]
	private void OnGangIDChanged(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600103F")]
	[Cpp2IlInjected.Address(RVA = "0x41F370", Offset = "0x41E370", VA = "0x18041F370")]
	private void PrimaryColorChanged(Color value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001042")]
	[Cpp2IlInjected.Address(RVA = "0x41F560", Offset = "0x41E560", VA = "0x18041F560")]
	public void ForceResetCostumeColour()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600104A")]
	[Cpp2IlInjected.Address(RVA = "0x41FB00", Offset = "0x41EB00", VA = "0x18041FB00")]
	public void TweakAllRBs()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600104B")]
	[Cpp2IlInjected.Address(RVA = "0x41FEE0", Offset = "0x41EEE0", VA = "0x18041FEE0")]
	private void TweakRB(Rigidbody body)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600104C")]
	[Cpp2IlInjected.Address(RVA = "0x420090", Offset = "0x41F090", VA = "0x180420090")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600104D")]
	[Cpp2IlInjected.Address(RVA = "0x4203C0", Offset = "0x41F3C0", VA = "0x1804203C0")]
	private void OnSceneChanged(Scene prevScene, Scene newScene)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600104E")]
	[Cpp2IlInjected.Address(RVA = "0x4204C0", Offset = "0x41F4C0", VA = "0x1804204C0")]
	private void DisableColliders()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600104F")]
	[Cpp2IlInjected.Address(RVA = "0x420780", Offset = "0x41F780", VA = "0x180420780")]
	private void LocalKinematicSetter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001050")]
	[Cpp2IlInjected.Address(RVA = "0x420950", Offset = "0x41F950", VA = "0x180420950")]
	private void CollectCostumeColliders()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001051")]
	[Cpp2IlInjected.Address(RVA = "0x420B10", Offset = "0x41FB10", VA = "0x180420B10")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001052")]
	[Cpp2IlInjected.Address(RVA = "0x420EA0", Offset = "0x41FEA0", VA = "0x180420EA0")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001053")]
	[Cpp2IlInjected.Address(RVA = "0x4211E0", Offset = "0x4201E0", VA = "0x1804211E0")]
	public NetBeast GetAssociatedNetBeast()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001054")]
	[Cpp2IlInjected.Address(RVA = "0x4215B0", Offset = "0x4205B0", VA = "0x1804215B0")]
	public uint GetNetIdentityValue()
	{
		return default(uint);
	}

	[Cpp2IlInjected.Token(Token = "0x6001055")]
	[Cpp2IlInjected.Address(RVA = "0x4216A0", Offset = "0x4206A0", VA = "0x1804216A0")]
	[IteratorStateMachine(typeof(_003CDressBeast_003Ed__150))]
	public IEnumerator DressBeast()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001056")]
	[Cpp2IlInjected.Address(RVA = "0x4216F0", Offset = "0x4206F0", VA = "0x1804216F0")]
	[IteratorStateMachine(typeof(_003CFallbackDress_003Ed__151))]
	private IEnumerator FallbackDress()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001057")]
	[Cpp2IlInjected.Address(RVA = "0x421740", Offset = "0x420740", VA = "0x180421740")]
	[IteratorStateMachine(typeof(_003CStart_003Ed__152))]
	public IEnumerator Start()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001058")]
	[Cpp2IlInjected.Address(RVA = "0x421790", Offset = "0x420790", VA = "0x180421790")]
	private void OnHeldBeastAdded(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001059")]
	[Cpp2IlInjected.Address(RVA = "0x421790", Offset = "0x420790", VA = "0x180421790")]
	private void OnHeldBeastUpdated(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600105A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnHeldBeastRemoved(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600105B")]
	[Cpp2IlInjected.Address(RVA = "0x4217A0", Offset = "0x4207A0", VA = "0x1804217A0")]
	private void UpdateNetBeast(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600105C")]
	[Cpp2IlInjected.Address(RVA = "0x4219F0", Offset = "0x4209F0", VA = "0x1804219F0")]
	[IteratorStateMachine(typeof(_003CUpdateNetBeatInternal_003Ed__157))]
	private IEnumerator UpdateNetBeatInternal(NetBeast beast)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600105D")]
	[Cpp2IlInjected.Address(RVA = "0x421A50", Offset = "0x420A50", VA = "0x180421A50")]
	private void UpdateStatusHandlerPlatform(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600105E")]
	[Cpp2IlInjected.Address(RVA = "0x421A80", Offset = "0x420A80", VA = "0x180421A80")]
	[IteratorStateMachine(typeof(_003CUpdateCostume_003Ed__159))]
	private IEnumerator UpdateCostume(NetBeast beast)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600105F")]
	[Cpp2IlInjected.Address(RVA = "0x421AE0", Offset = "0x420AE0", VA = "0x180421AE0")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001060")]
	[Cpp2IlInjected.Address(RVA = "0x422560", Offset = "0x421560", VA = "0x180422560", Slot = "14")]
	public override void OnStartLocalPlayer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001061")]
	[Cpp2IlInjected.Address(RVA = "0x422630", Offset = "0x421630", VA = "0x180422630", Slot = "12")]
	public override void OnStartServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001062")]
	[Cpp2IlInjected.Address(RVA = "0x4226D0", Offset = "0x4216D0", VA = "0x1804226D0")]
	public void Setup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001063")]
	[Cpp2IlInjected.Address(RVA = "0x422730", Offset = "0x421730", VA = "0x180422730")]
	public void GetRefrences()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001064")]
	[Cpp2IlInjected.Address(RVA = "0x422AE0", Offset = "0x421AE0", VA = "0x180422AE0")]
	public void SetupBodyHandeler()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001065")]
	[Cpp2IlInjected.Address(RVA = "0x422B30", Offset = "0x421B30", VA = "0x180422B30")]
	public void SetupReceivedCostumeColour()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001066")]
	[Cpp2IlInjected.Address(RVA = "0x422B90", Offset = "0x421B90", VA = "0x180422B90")]
	public void SetupActor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001067")]
	[Cpp2IlInjected.Address(RVA = "0x4232A0", Offset = "0x4222A0", VA = "0x1804232A0")]
	public void SetDebugMode(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001068")]
	[Cpp2IlInjected.Address(RVA = "0x423A80", Offset = "0x422A80", VA = "0x180423A80")]
	public Transform GetTrackingTransform()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001069")]
	[Cpp2IlInjected.Address(RVA = "0x423AB0", Offset = "0x422AB0", VA = "0x180423AB0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600106A")]
	[Cpp2IlInjected.Address(RVA = "0x4244F0", Offset = "0x4234F0", VA = "0x1804244F0")]
	public void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600106B")]
	[Cpp2IlInjected.Address(RVA = "0x424610", Offset = "0x423610", VA = "0x180424610")]
	public void Laugh()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600106C")]
	[Cpp2IlInjected.Address(RVA = "0x424720", Offset = "0x423720", VA = "0x180424720")]
	public void BudBud()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600106D")]
	[Cpp2IlInjected.Address(RVA = "0x424830", Offset = "0x423830", VA = "0x180424830")]
	private void UpdateState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600106E")]
	[Cpp2IlInjected.Address(RVA = "0x424BB0", Offset = "0x423BB0", VA = "0x180424BB0")]
	private void Targeting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600106F")]
	[Cpp2IlInjected.Address(RVA = "0x424BF0", Offset = "0x423BF0", VA = "0x180424BF0")]
	public void SetupTargetingSphere(Transform upperTargeter, Transform lowerTargeter, Transform parent, float size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001070")]
	[Cpp2IlInjected.Address(RVA = "0x424F40", Offset = "0x423F40", VA = "0x180424F40")]
	public void ForceSetColors()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001071")]
	[Cpp2IlInjected.Address(RVA = "0x424F90", Offset = "0x423F90", VA = "0x180424F90")]
	public void SetColor(string meterialID, Color color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001072")]
	[Cpp2IlInjected.Address(RVA = "0x4254F0", Offset = "0x4244F0", VA = "0x1804254F0")]
	private void AssignControlHandler()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001073")]
	[Cpp2IlInjected.Address(RVA = "0x4258A0", Offset = "0x4248A0", VA = "0x1804258A0")]
	public Actor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001075")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600107E")]
	[Cpp2IlInjected.Address(RVA = "0x425CC0", Offset = "0x424CC0", VA = "0x180425CC0", Slot = "21")]
	public override float GetNetworkSendInterval()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x600107F")]
	[Cpp2IlInjected.Address(RVA = "0x425CD0", Offset = "0x424CD0", VA = "0x180425CD0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001080")]
	[Cpp2IlInjected.Address(RVA = "0x425ED0", Offset = "0x424ED0", VA = "0x180425ED0", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001081")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
