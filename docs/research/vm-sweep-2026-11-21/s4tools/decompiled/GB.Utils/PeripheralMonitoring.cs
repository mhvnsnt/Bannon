using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.InputSystem;
using UnityEngine.XR;

namespace GB.Utils;

[Cpp2IlInjected.Token(Token = "0x20007E8")]
public class PeripheralMonitoring : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20007E9")]
	[CompilerGenerated]
	private sealed class _003CDelayedStateUpdate_003Ed__95 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400284E")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400284F")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002850")]
		public PeripheralMonitoring _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170004F9")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60030B2")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004FA")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x60030B4")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60030AF")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDelayedStateUpdate_003Ed__95(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60030B0")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60030B1")]
		[Cpp2IlInjected.Address(RVA = "0x6DF580", Offset = "0x6DE580", VA = "0x1806DF580", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x60030B3")]
		[Cpp2IlInjected.Address(RVA = "0x6DF5D0", Offset = "0x6DE5D0", VA = "0x1806DF5D0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4002829")]
	private static readonly string[] TRACKERLESS_DEVICES;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400282A")]
	public float interval;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400282B")]
	public bool enableInEditor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1D")]
	[Cpp2IlInjected.Token(Token = "0x400282C")]
	public bool useFakeHMDPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1E")]
	[Cpp2IlInjected.Token(Token = "0x400282D")]
	public bool useFakeHMDPresentAtStartup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1F")]
	[Cpp2IlInjected.Token(Token = "0x400282E")]
	public bool useFakeTrackerPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400282F")]
	public bool useFakeContPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
	[Cpp2IlInjected.Token(Token = "0x4002830")]
	public bool useFakeInFocus;

	[Cpp2IlInjected.FieldOffset(Offset = "0x22")]
	[Cpp2IlInjected.Token(Token = "0x4002831")]
	public bool useFakeUserPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x23")]
	[Cpp2IlInjected.Token(Token = "0x4002832")]
	public bool fakeHMDPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002833")]
	public bool fakeHMDPresentAtStartup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x25")]
	[Cpp2IlInjected.Token(Token = "0x4002834")]
	public bool fakeTrackerPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x26")]
	[Cpp2IlInjected.Token(Token = "0x4002835")]
	public bool fakeContPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x27")]
	[Cpp2IlInjected.Token(Token = "0x4002836")]
	public bool fakeInFocus;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002837")]
	public bool fakeUserPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4002844")]
	private bool hmdReallyPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x91")]
	[Cpp2IlInjected.Token(Token = "0x4002845")]
	private bool hmdReallyPresentAtStartup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x92")]
	[Cpp2IlInjected.Token(Token = "0x4002846")]
	private bool trackerReallyPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x93")]
	[Cpp2IlInjected.Token(Token = "0x4002847")]
	private bool controllerReallyPresent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4002848")]
	private bool reallyInFocus;

	[Cpp2IlInjected.FieldOffset(Offset = "0x95")]
	[Cpp2IlInjected.Token(Token = "0x4002849")]
	private bool hmdReallyUserPresent;

	[Cpp2IlInjected.Token(Token = "0x400284A")]
	private static bool checkedHMDPresentAtStartup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x400284B")]
	private List<UnityEngine.XR.InputDevice> _devices;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x400284C")]
	private PeripheralMonitoring _monitor;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x400284D")]
	private List<XRNodeState> _nodeStates;

	[Cpp2IlInjected.Token(Token = "0x170004EB")]
	public PeripheralMonitoring _Monitor
	{
		[Cpp2IlInjected.Token(Token = "0x6003094")]
		[Cpp2IlInjected.Address(RVA = "0x6DD2B0", Offset = "0x6DC2B0", VA = "0x1806DD2B0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004EC")]
	public bool hmdPresent
	{
		[Cpp2IlInjected.Token(Token = "0x6003095")]
		[Cpp2IlInjected.Address(RVA = "0x6DD3E0", Offset = "0x6DC3E0", VA = "0x1806DD3E0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004ED")]
	public bool hmdPresentAtStartup
	{
		[Cpp2IlInjected.Token(Token = "0x6003096")]
		[Cpp2IlInjected.Address(RVA = "0x6DD490", Offset = "0x6DC490", VA = "0x1806DD490")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004EE")]
	public bool trackerPresent
	{
		[Cpp2IlInjected.Token(Token = "0x6003097")]
		[Cpp2IlInjected.Address(RVA = "0x6DD540", Offset = "0x6DC540", VA = "0x1806DD540")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004EF")]
	public bool hmdUserPresent
	{
		[Cpp2IlInjected.Token(Token = "0x6003098")]
		[Cpp2IlInjected.Address(RVA = "0x6DD5F0", Offset = "0x6DC5F0", VA = "0x1806DD5F0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004F0")]
	public bool controllerPresent
	{
		[Cpp2IlInjected.Token(Token = "0x6003099")]
		[Cpp2IlInjected.Address(RVA = "0x6DD6A0", Offset = "0x6DC6A0", VA = "0x1806DD6A0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004F1")]
	public bool inFocus
	{
		[Cpp2IlInjected.Token(Token = "0x600309A")]
		[Cpp2IlInjected.Address(RVA = "0x6DD750", Offset = "0x6DC750", VA = "0x1806DD750")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004F2")]
	public bool allPresent
	{
		[Cpp2IlInjected.Token(Token = "0x600309B")]
		[Cpp2IlInjected.Address(RVA = "0x6DD800", Offset = "0x6DC800", VA = "0x1806DD800")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004F3")]
	private bool effectiveHMDPresent
	{
		[Cpp2IlInjected.Token(Token = "0x600309C")]
		[Cpp2IlInjected.Address(RVA = "0x6DD880", Offset = "0x6DC880", VA = "0x1806DD880")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004F4")]
	private bool effectiveHMDPresentAtStartup
	{
		[Cpp2IlInjected.Token(Token = "0x600309D")]
		[Cpp2IlInjected.Address(RVA = "0x6DD8A0", Offset = "0x6DC8A0", VA = "0x1806DD8A0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004F5")]
	private bool effectiveTrackerPresent
	{
		[Cpp2IlInjected.Token(Token = "0x600309E")]
		[Cpp2IlInjected.Address(RVA = "0x6DD8C0", Offset = "0x6DC8C0", VA = "0x1806DD8C0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004F6")]
	private bool effectiveControllerPresent
	{
		[Cpp2IlInjected.Token(Token = "0x600309F")]
		[Cpp2IlInjected.Address(RVA = "0x6DD8E0", Offset = "0x6DC8E0", VA = "0x1806DD8E0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004F7")]
	private bool effectiveInFocus
	{
		[Cpp2IlInjected.Token(Token = "0x60030A0")]
		[Cpp2IlInjected.Address(RVA = "0x6DD900", Offset = "0x6DC900", VA = "0x1806DD900")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004F8")]
	private bool effectiveHDMUserPresent
	{
		[Cpp2IlInjected.Token(Token = "0x60030A1")]
		[Cpp2IlInjected.Address(RVA = "0x6DD920", Offset = "0x6DC920", VA = "0x1806DD920")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000091")]
	public event Action gotHMD
	{
		[Cpp2IlInjected.Token(Token = "0x600307C")]
		[Cpp2IlInjected.Address(RVA = "0x6DC4F0", Offset = "0x6DB4F0", VA = "0x1806DC4F0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600307D")]
		[Cpp2IlInjected.Address(RVA = "0x6DC580", Offset = "0x6DB580", VA = "0x1806DC580")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000092")]
	public event Action gotTracker
	{
		[Cpp2IlInjected.Token(Token = "0x600307E")]
		[Cpp2IlInjected.Address(RVA = "0x6DC610", Offset = "0x6DB610", VA = "0x1806DC610")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600307F")]
		[Cpp2IlInjected.Address(RVA = "0x6DC6A0", Offset = "0x6DB6A0", VA = "0x1806DC6A0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000093")]
	public event Action gotController
	{
		[Cpp2IlInjected.Token(Token = "0x6003080")]
		[Cpp2IlInjected.Address(RVA = "0x6DC730", Offset = "0x6DB730", VA = "0x1806DC730")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003081")]
		[Cpp2IlInjected.Address(RVA = "0x6DC7C0", Offset = "0x6DB7C0", VA = "0x1806DC7C0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000094")]
	public event Action gotFocus
	{
		[Cpp2IlInjected.Token(Token = "0x6003082")]
		[Cpp2IlInjected.Address(RVA = "0x6DC850", Offset = "0x6DB850", VA = "0x1806DC850")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003083")]
		[Cpp2IlInjected.Address(RVA = "0x6DC8E0", Offset = "0x6DB8E0", VA = "0x1806DC8E0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000095")]
	public event Action gotHMDUserPresent
	{
		[Cpp2IlInjected.Token(Token = "0x6003084")]
		[Cpp2IlInjected.Address(RVA = "0x6DC970", Offset = "0x6DB970", VA = "0x1806DC970")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003085")]
		[Cpp2IlInjected.Address(RVA = "0x6DCA00", Offset = "0x6DBA00", VA = "0x1806DCA00")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000096")]
	public event Action gotAny
	{
		[Cpp2IlInjected.Token(Token = "0x6003086")]
		[Cpp2IlInjected.Address(RVA = "0x6DCA90", Offset = "0x6DBA90", VA = "0x1806DCA90")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003087")]
		[Cpp2IlInjected.Address(RVA = "0x6DCB20", Offset = "0x6DBB20", VA = "0x1806DCB20")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000097")]
	public event Action lostHMD
	{
		[Cpp2IlInjected.Token(Token = "0x6003088")]
		[Cpp2IlInjected.Address(RVA = "0x6DCBB0", Offset = "0x6DBBB0", VA = "0x1806DCBB0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003089")]
		[Cpp2IlInjected.Address(RVA = "0x6DCC40", Offset = "0x6DBC40", VA = "0x1806DCC40")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000098")]
	public event Action lostTracker
	{
		[Cpp2IlInjected.Token(Token = "0x600308A")]
		[Cpp2IlInjected.Address(RVA = "0x6DCCD0", Offset = "0x6DBCD0", VA = "0x1806DCCD0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600308B")]
		[Cpp2IlInjected.Address(RVA = "0x6DCD60", Offset = "0x6DBD60", VA = "0x1806DCD60")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000099")]
	public event Action lostController
	{
		[Cpp2IlInjected.Token(Token = "0x600308C")]
		[Cpp2IlInjected.Address(RVA = "0x6DCDF0", Offset = "0x6DBDF0", VA = "0x1806DCDF0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600308D")]
		[Cpp2IlInjected.Address(RVA = "0x6DCE80", Offset = "0x6DBE80", VA = "0x1806DCE80")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400009A")]
	public event Action lostFocus
	{
		[Cpp2IlInjected.Token(Token = "0x600308E")]
		[Cpp2IlInjected.Address(RVA = "0x6DCF10", Offset = "0x6DBF10", VA = "0x1806DCF10")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600308F")]
		[Cpp2IlInjected.Address(RVA = "0x6DCFA0", Offset = "0x6DBFA0", VA = "0x1806DCFA0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400009B")]
	public event Action lostHMDUserPresent
	{
		[Cpp2IlInjected.Token(Token = "0x6003090")]
		[Cpp2IlInjected.Address(RVA = "0x6DD030", Offset = "0x6DC030", VA = "0x1806DD030")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003091")]
		[Cpp2IlInjected.Address(RVA = "0x6DD0D0", Offset = "0x6DC0D0", VA = "0x1806DD0D0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400009C")]
	public event Action lostAny
	{
		[Cpp2IlInjected.Token(Token = "0x6003092")]
		[Cpp2IlInjected.Address(RVA = "0x6DD170", Offset = "0x6DC170", VA = "0x1806DD170")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003093")]
		[Cpp2IlInjected.Address(RVA = "0x6DD210", Offset = "0x6DC210", VA = "0x1806DD210")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600307B")]
	[Cpp2IlInjected.Address(RVA = "0x6DC3D0", Offset = "0x6DB3D0", VA = "0x1806DC3D0")]
	private static bool TrackerDeviceNeeded(string device)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60030A2")]
	[Cpp2IlInjected.Address(RVA = "0x6DD940", Offset = "0x6DC940", VA = "0x1806DD940")]
	private bool EffectivePresence(bool useFake, bool fake, bool real)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60030A3")]
	[Cpp2IlInjected.Address(RVA = "0x6DD950", Offset = "0x6DC950", VA = "0x1806DD950")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030A4")]
	[Cpp2IlInjected.Address(RVA = "0x6DE040", Offset = "0x6DD040", VA = "0x1806DE040")]
	private void RegisterInputEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030A5")]
	[Cpp2IlInjected.Address(RVA = "0x6DE210", Offset = "0x6DD210", VA = "0x1806DE210")]
	private void OnControllerConnected([In] UnityEngine.InputSystem.InputDevice device, int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030A6")]
	[Cpp2IlInjected.Address(RVA = "0x6DE210", Offset = "0x6DD210", VA = "0x1806DE210")]
	private void OnControllerDisconnected([In] UnityEngine.InputSystem.InputDevice device, int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030A7")]
	[Cpp2IlInjected.Address(RVA = "0x6DE270", Offset = "0x6DD270", VA = "0x1806DE270")]
	[IteratorStateMachine(typeof(_003CDelayedStateUpdate_003Ed__95))]
	private IEnumerator DelayedStateUpdate()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60030A8")]
	[Cpp2IlInjected.Address(RVA = "0x6DE2C0", Offset = "0x6DD2C0", VA = "0x1806DE2C0")]
	private void TriggerStateUpdate(XRNodeState obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030A9")]
	[Cpp2IlInjected.Address(RVA = "0x6DE2D0", Offset = "0x6DD2D0", VA = "0x1806DE2D0")]
	private void UpdateStates()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030AA")]
	[Cpp2IlInjected.Address(RVA = "0x6DEA60", Offset = "0x6DDA60", VA = "0x1806DEA60")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030AB")]
	[Cpp2IlInjected.Address(RVA = "0x6DF150", Offset = "0x6DE150", VA = "0x1806DF150")]
	private void GamePaused(bool paused)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030AC")]
	[Cpp2IlInjected.Address(RVA = "0x6DF160", Offset = "0x6DE160", VA = "0x1806DF160")]
	private void CheckPresence(bool presentNow, bool wasPresent, Action onGotten, Action onLost)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030AD")]
	[Cpp2IlInjected.Address(RVA = "0x6DF1E0", Offset = "0x6DE1E0", VA = "0x1806DF1E0")]
	public PeripheralMonitoring()
	{
	}
}
