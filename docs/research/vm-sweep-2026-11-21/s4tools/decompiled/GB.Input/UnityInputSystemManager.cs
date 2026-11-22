using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Setup;
using UnityEngine;
using UnityEngine.InputSystem;
using UnityEngine.InputSystem.LowLevel;
using UnityEngine.InputSystem.Users;

namespace GB.Input;

[Cpp2IlInjected.Token(Token = "0x20005E3")]
public class UnityInputSystemManager : MonoSingleton<UnityInputSystemManager>, IPostAsyncLoadingActivator
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20005E4")]
	public struct Layout
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001E9B")]
		public List<string> LayoutPaths;
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20005E5")]
	public struct LayoutMap
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001E9C")]
		public List<string> ActionsToRemap;
	}

	[Cpp2IlInjected.Token(Token = "0x20005E6")]
	public delegate void OnDevicesUpdated();

	[Cpp2IlInjected.Token(Token = "0x20005E7")]
	public delegate void OnNewUser([In] InputUser newUser);

	[Cpp2IlInjected.Token(Token = "0x20005E8")]
	public delegate void OnControllerDisconnected([In] InputDevice disconnectedDevice, int userIndex);

	[Cpp2IlInjected.Token(Token = "0x20005E9")]
	public delegate void OnControllerReconnected([In] InputDevice reconnectedDevice, int userIndex);

	[Cpp2IlInjected.Token(Token = "0x20005EA")]
	private struct VibrationState
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001E9D")]
		public bool Vibrating;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4001E9E")]
		public float TimeRemaining;
	}

	[Cpp2IlInjected.Token(Token = "0x20005EC")]
	[CompilerGenerated]
	private sealed class _003CPairInitialUsers_003Ed__57 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001EA2")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001EA3")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001EA4")]
		public UnityInputSystemManager _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x1700037C")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002395")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700037D")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002397")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002392")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CPairInitialUsers_003Ed__57(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002393")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002394")]
		[Cpp2IlInjected.Address(RVA = "0x5C62E0", Offset = "0x5C52E0", VA = "0x1805C62E0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002396")]
		[Cpp2IlInjected.Address(RVA = "0x5C64B0", Offset = "0x5C54B0", VA = "0x1805C64B0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001E88")]
	public LayoutMap LayoutMapDefinition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001E89")]
	public List<Layout> Layouts;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001E8A")]
	public OnDevicesUpdated OnDevicesUpdatedDelegate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001E8B")]
	public OnNewUser OnNewUserDelegate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001E8C")]
	public OnControllerDisconnected OnControllerDisconnectedDelegate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001E8D")]
	public OnControllerReconnected OnControllerReconnectedDelegate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001E8E")]
	public IControllerAssigner DeviceAssigner;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001E8F")]
	private List<InputUser> m_UserList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001E90")]
	private List<VibrationState> m_VibrationStatesForUsers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001E91")]
	private bool m_VibrationEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x61")]
	[Cpp2IlInjected.Token(Token = "0x4001E92")]
	private bool m_mainThreadAnyInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x62")]
	[Cpp2IlInjected.Token(Token = "0x4001E93")]
	private bool m_updateThreadAnyInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x63")]
	[Cpp2IlInjected.Token(Token = "0x4001E94")]
	private bool m_mainThreadUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4001E95")]
	private bool m_anyInputJustRead;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001E96")]
	private InputDevice m_LastDetectedInputDevice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001E97")]
	private int m_MapLayoutIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001E98")]
	private bool m_HasPairedInitialUsers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x75")]
	[Cpp2IlInjected.Token(Token = "0x4001E99")]
	private bool m_PairingInitialUsers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x76")]
	[Cpp2IlInjected.Token(Token = "0x4001E9A")]
	private bool _HasLostFocus;

	[Cpp2IlInjected.Token(Token = "0x1700037B")]
	public bool AnyInputDetected
	{
		[Cpp2IlInjected.Token(Token = "0x600235C")]
		[Cpp2IlInjected.Address(RVA = "0x5C2340", Offset = "0x5C1340", VA = "0x1805C2340")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600235B")]
	[Cpp2IlInjected.Address(RVA = "0x5C2300", Offset = "0x5C1300", VA = "0x1805C2300")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600235D")]
	[Cpp2IlInjected.Address(RVA = "0x5C2350", Offset = "0x5C1350", VA = "0x1805C2350")]
	public int GetNumUsers()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600235E")]
	[Cpp2IlInjected.Address(RVA = "0x5C2390", Offset = "0x5C1390", VA = "0x1805C2390")]
	public InputUser GetUser(int userIndex)
	{
		return default(InputUser);
	}

	[Cpp2IlInjected.Token(Token = "0x600235F")]
	[Cpp2IlInjected.Address(RVA = "0x5C24F0", Offset = "0x5C14F0", VA = "0x1805C24F0")]
	public int GetLastDetectedInputUserIndex()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002360")]
	[Cpp2IlInjected.Address(RVA = "0x517F00", Offset = "0x516F00", VA = "0x180517F00")]
	public InputDevice GetLastDetectedInputDevice()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002361")]
	[Cpp2IlInjected.Address(RVA = "0x5C2500", Offset = "0x5C1500", VA = "0x1805C2500")]
	public bool TryGetUser(int userIndex, [Out] InputUser user)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002362")]
	[Cpp2IlInjected.Address(RVA = "0x5C25C0", Offset = "0x5C15C0", VA = "0x1805C25C0")]
	public void ResetUser(int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002363")]
	[Cpp2IlInjected.Address(RVA = "0x5C26C0", Offset = "0x5C16C0", VA = "0x1805C26C0")]
	public int GetUserDeviceTypeIndex([In] InputUser deviceUser, string layout)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002364")]
	[Cpp2IlInjected.Address(RVA = "0x5C2A30", Offset = "0x5C1A30", VA = "0x1805C2A30")]
	public InputUser FindUserWithDeviceTypeIndex(string layout, int deviceTypeIndex)
	{
		return default(InputUser);
	}

	[Cpp2IlInjected.Token(Token = "0x6002365")]
	[Cpp2IlInjected.Address(RVA = "0x5C2DA0", Offset = "0x5C1DA0", VA = "0x1805C2DA0")]
	public void SetVibrationEnabled(bool enabled, bool feedback = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002366")]
	[Cpp2IlInjected.Address(RVA = "0x4EF7D0", Offset = "0x4EE7D0", VA = "0x1804EF7D0")]
	public bool GetVibrationEnabled()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002367")]
	[Cpp2IlInjected.Address(RVA = "0x5C2EC0", Offset = "0x5C1EC0", VA = "0x1805C2EC0")]
	public void SetVibration([In] InputUser user, float lowFrequency, float highFrequency, float duration)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002368")]
	[Cpp2IlInjected.Address(RVA = "0x5C31F0", Offset = "0x5C21F0", VA = "0x1805C31F0")]
	public void StopVibration([In] InputUser user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002369")]
	[Cpp2IlInjected.Address(RVA = "0x5C3220", Offset = "0x5C2220", VA = "0x1805C3220")]
	private void StopVibration(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600236A")]
	[Cpp2IlInjected.Address(RVA = "0x5C3520", Offset = "0x5C2520", VA = "0x1805C3520")]
	private int GetUserIndex([In] InputUser user)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600236B")]
	[Cpp2IlInjected.Address(RVA = "0x5C35D0", Offset = "0x5C25D0", VA = "0x1805C35D0")]
	private int GetUserIndexWithSpecificDevice([In] InputDevice device)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600236C")]
	[Cpp2IlInjected.Address(RVA = "0x5C3850", Offset = "0x5C2850", VA = "0x1805C3850")]
	public bool AnyInputDetectedFromUser(InputUser user)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600236D")]
	[Cpp2IlInjected.Address(RVA = "0x5C3C70", Offset = "0x5C2C70", VA = "0x1805C3C70")]
	private void OnDeviceChange(InputDevice device, InputDeviceChange change)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600236E")]
	[Cpp2IlInjected.Address(RVA = "0x5C3DC0", Offset = "0x5C2DC0", VA = "0x1805C3DC0")]
	private void OnEvent(InputEventPtr eventPtr, InputDevice device)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600236F")]
	[Cpp2IlInjected.Address(RVA = "0x5C4420", Offset = "0x5C3420", VA = "0x1805C4420")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002370")]
	[Cpp2IlInjected.Address(RVA = "0x5C4540", Offset = "0x5C3540", VA = "0x1805C4540")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002371")]
	[Cpp2IlInjected.Address(RVA = "0x5C4630", Offset = "0x5C3630", VA = "0x1805C4630")]
	public int FindUserWithDevice()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002372")]
	[Cpp2IlInjected.Address(RVA = "0x5C4790", Offset = "0x5C3790", VA = "0x1805C4790")]
	public int FindUserWithDevice(InputDevice device)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002373")]
	[Cpp2IlInjected.Address(RVA = "0x5C4A20", Offset = "0x5C3A20", VA = "0x1805C4A20")]
	public int FindUserWithDevice(Type type)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002374")]
	[Cpp2IlInjected.Address(RVA = "0x5C4D40", Offset = "0x5C3D40", VA = "0x1805C4D40")]
	public int FirstInputlessUser(bool allowDisconnected)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002375")]
	[Cpp2IlInjected.Address(RVA = "0x5C4F70", Offset = "0x5C3F70", VA = "0x1805C4F70")]
	public void AddDevice(InputDevice device, int index, bool clearOld)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002376")]
	[Cpp2IlInjected.Address(RVA = "0x5C5330", Offset = "0x5C4330", VA = "0x1805C5330")]
	public void RemoveDevice(InputDevice device)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002377")]
	[Cpp2IlInjected.Address(RVA = "0x5C54F0", Offset = "0x5C44F0", VA = "0x1805C54F0", Slot = "4")]
	public void BeginPostAsyncLoadingActivation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002378")]
	[Cpp2IlInjected.Address(RVA = "0x5C5550", Offset = "0x5C4550", VA = "0x1805C5550", Slot = "5")]
	public bool HasFinishedPostAsyncLoadingActivation()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002379")]
	[Cpp2IlInjected.Address(RVA = "0x5C5560", Offset = "0x5C4560", VA = "0x1805C5560")]
	[IteratorStateMachine(typeof(_003CPairInitialUsers_003Ed__57))]
	private IEnumerator PairInitialUsers()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600237A")]
	[Cpp2IlInjected.Address(RVA = "0x5C55B0", Offset = "0x5C45B0", VA = "0x1805C55B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600237B")]
	[Cpp2IlInjected.Address(RVA = "0x5C5700", Offset = "0x5C4700", VA = "0x1805C5700")]
	public void SetMapLayout(int layout)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600237C")]
	[Cpp2IlInjected.Address(RVA = "0x59C480", Offset = "0x59B480", VA = "0x18059C480")]
	public int GetMapLayout()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600237D")]
	[Cpp2IlInjected.Address(RVA = "0x5C5B70", Offset = "0x5C4B70", VA = "0x1805C5B70")]
	public bool MoveDevices(int from, int target)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600237E")]
	[Cpp2IlInjected.Address(RVA = "0x5C5C60", Offset = "0x5C4C60", VA = "0x1805C5C60")]
	public UnityInputSystemManager()
	{
	}
}
