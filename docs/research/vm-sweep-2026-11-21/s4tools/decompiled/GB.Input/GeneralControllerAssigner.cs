using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine.InputSystem;
using UnityEngine.InputSystem.Utilities;

namespace GB.Input;

[Cpp2IlInjected.Token(Token = "0x20005DE")]
public class GeneralControllerAssigner : IControllerAssigner
{
	[Cpp2IlInjected.Token(Token = "0x20005DF")]
	[CompilerGenerated]
	private sealed class _003CStartupAssignment_003Ed__8 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001E7A")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001E7B")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001E7C")]
		public GeneralControllerAssigner _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001E7D")]
		public UnityInputSystemManager manager;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001E7E")]
		private ReadOnlyArray<InputDevice> _003Cdevices_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001E7F")]
		private int _003Ci_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x17000377")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002346")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000378")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002348")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002343")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CStartupAssignment_003Ed__8(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002344")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002345")]
		[Cpp2IlInjected.Address(RVA = "0x5C1AC0", Offset = "0x5C0AC0", VA = "0x1805C1AC0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002347")]
		[Cpp2IlInjected.Address(RVA = "0x5C1BC0", Offset = "0x5C0BC0", VA = "0x1805C1BC0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4001E77")]
	private static readonly Type[] COMPUTER_CONTROLLERS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001E78")]
	private Type[] _blockList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001E79")]
	private Type[] _pairTypeList;

	[Cpp2IlInjected.Token(Token = "0x600233A")]
	[Cpp2IlInjected.Address(RVA = "0x5C0F50", Offset = "0x5BFF50", VA = "0x1805C0F50")]
	public GeneralControllerAssigner()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600233B")]
	[Cpp2IlInjected.Address(RVA = "0x4FDEC0", Offset = "0x4FCEC0", VA = "0x1804FDEC0")]
	public GeneralControllerAssigner(Type[] blockList, Type[] pairTypeList)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600233C")]
	[Cpp2IlInjected.Address(RVA = "0x5C0FB0", Offset = "0x5BFFB0", VA = "0x1805C0FB0")]
	private bool IsBlocked(Type type)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600233D")]
	[Cpp2IlInjected.Address(RVA = "0x5C10F0", Offset = "0x5C00F0", VA = "0x1805C10F0")]
	private bool IsPair(Type type, [Out] Type other)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600233E")]
	[Cpp2IlInjected.Address(RVA = "0x5C1260", Offset = "0x5C0260", VA = "0x1805C1260", Slot = "5")]
	public bool AssignController(UnityInputSystemManager manager, InputDevice device)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600233F")]
	[Cpp2IlInjected.Address(RVA = "0x5C1550", Offset = "0x5C0550", VA = "0x1805C1550", Slot = "4")]
	[IteratorStateMachine(typeof(_003CStartupAssignment_003Ed__8))]
	public IEnumerator StartupAssignment(UnityInputSystemManager manager)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002340")]
	[Cpp2IlInjected.Address(RVA = "0x5C15B0", Offset = "0x5C05B0", VA = "0x1805C15B0", Slot = "6")]
	public bool SwitchDevices(UnityInputSystemManager manager, int oldIndex, int newIndex)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002341")]
	[Cpp2IlInjected.Address(RVA = "0x5C1620", Offset = "0x5C0620", VA = "0x1805C1620")]
	public static bool DefaultSwitchDevices(UnityInputSystemManager manager, int oldIndex, int newIndex)
	{
		return default(bool);
	}
}
